package com.servicehub.common.go_api;

import com.servicehub.common.exception.DownstreamServiceException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.SocketTimeoutException;

import static com.servicehub.common.util.ThrowableUtils.hasCause;

@Component
@RequiredArgsConstructor
public class PdfServiceClient {

    private final RestClient.Builder restClientBuilder;
    private final PdfServiceProperties properties;

    private RestClient restClient;

    @PostConstruct
    public void init() {
        this.restClient = restClientBuilder
                .baseUrl(properties.baseUrl())
                .build();
    }


    public PdfGenerateResponse pdfGenerate(PdfGenerateRequest request){
        final PdfGenerateResponse response;
        try{
            response = restClient
                    .post()
                    .uri(properties.createPdfPath())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(PdfGenerateResponse.class);
        } catch (RestClientResponseException ex) {
            throw DownstreamServiceException.forStatus(
                    ex.getStatusCode(),ex
            );
        }catch (ResourceAccessException ex) {
            if(hasCause(ex, SocketTimeoutException.class)){
                throw DownstreamServiceException.timeout(ex);
            }
            throw DownstreamServiceException.badGateway(ex);
        }catch (RestClientException ex) {
            throw DownstreamServiceException.badGateway(ex);
        }


        if(response == null || response.id() == null){
          throw DownstreamServiceException.invalidResponse();
        }

        return response;
    }

}
