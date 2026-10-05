package com.servicehub.common.filter;

import com.servicehub.common.security.encryption.AesGcmEncryptor;
import com.servicehub.common.security.encryption.DecryptedRequestWrapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.util.StreamUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class EncryptionFilter extends OncePerRequestFilter {
    private final AesGcmEncryptor encryptor;

    public EncryptionFilter(AesGcmEncryptor encryptor) {
        this.encryptor = encryptor;
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        HttpServletRequest requestToUse = request;
        boolean hasBody = request.getContentLengthLong() > 0
                || request.getHeader("Transfer-Encoding") != null;

        if (hasBody) {
            try {
                String rawBody = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8).trim();
                String decryptedJson = encryptor.decrypt(rawBody);
                requestToUse = new DecryptedRequestWrapper(request, decryptedJson);
            } catch (IllegalStateException | IllegalArgumentException ex) {
                response.setStatus(400);
                response.setContentType("application/json");
                response.getWriter().write(
                        "{\"success\":false,\"error\":{\"code\":\"COMMON-400-005\",\"message\":\"Invalid encrypted payload\"}}");
                return;
            }
        }

        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);
        filterChain.doFilter(requestToUse,responseWrapper);

        byte[] responseBody = responseWrapper.getContentAsByteArray();
        if(responseBody.length > 0){
            String plainJson = new String(responseBody, StandardCharsets.UTF_8);
            String encytpedJson = encryptor.encrypt(plainJson);
            responseWrapper.resetBuffer();
            responseWrapper.getWriter().write(encytpedJson);
        }
        responseWrapper.copyBodyToResponse();

    }
}
