package com.proiect.camin_backend.filter;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class RequestIdFilter implements Filter {

    public static final String REQUEST_ID_HEADER = "X-Request-ID";
    public static final String REQUEST_ID_MDC_KEY = "requestId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Generate or extract request ID
        String requestId = httpRequest.getHeader(REQUEST_ID_HEADER);
        if (requestId == null || requestId.trim().isEmpty()) {
            requestId = UUID.randomUUID().toString();
        }

        // Add request ID to MDC for logging
        MDC.put(REQUEST_ID_MDC_KEY, requestId);
        
        // Add request ID to response headers
        httpResponse.setHeader(REQUEST_ID_HEADER, requestId);

        long startTime = System.currentTimeMillis();
        
        try {
            log.debug("Incoming request: {} {} - Request ID: {}", 
                     httpRequest.getMethod(), httpRequest.getRequestURI(), requestId);
            
            chain.doFilter(request, response);
            
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            
            log.debug("Completed request: {} {} - Request ID: {} - Status: {} - Duration: {}ms",
                     httpRequest.getMethod(), httpRequest.getRequestURI(), requestId, 
                     httpResponse.getStatus(), duration);
            
            // Clean up MDC
            MDC.remove(REQUEST_ID_MDC_KEY);
        }
    }
}
