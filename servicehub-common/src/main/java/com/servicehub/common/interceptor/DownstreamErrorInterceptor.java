package com.servicehub.common.interceptor;

import com.servicehub.common.exception.DownstreamServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.UnknownHostException;

public class DownstreamErrorInterceptor implements ClientHttpRequestInterceptor {

    private static final Logger log = LoggerFactory.getLogger("com.servicehub.downstream");

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body,
                                        ClientHttpRequestExecution execution) throws IOException {
        try {
            return execution.execute(request, body);
        } catch (InterruptedIOException ex) {              // read, connect or pool-acquire timeout
            logFailure(request, ex);
            throw DownstreamServiceException.timeout();
        } catch (ConnectException | UnknownHostException | NoRouteToHostException ex) {
            logFailure(request, ex);
            throw DownstreamServiceException.unavailable();
        } catch (IOException ex) {
            logFailure(request, ex);
            throw DownstreamServiceException.badGateway();
        }
    }

    private void logFailure(HttpRequest request, IOException ex) {
        log.warn("Downstream call failed method={} host={} path={} cause={}",
                request.getMethod(), request.getURI().getHost(), request.getURI().getPath(), ex.toString());
    }
}