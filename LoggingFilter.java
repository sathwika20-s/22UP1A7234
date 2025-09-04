package com.affordmed.urlshortener.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class LoggingFilter implements Filter {
    
    private static final Logger logger = LoggerFactory.getLogger(LoggingFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // Generate unique request ID
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put("requestId", requestId);
        
        long startTime = System.currentTimeMillis();
        
        // Log incoming request
        logger.info("INCOMING REQUEST - Method: {}, URL: {}, IP: {}, User-Agent: {}, Request-ID: {}",
                httpRequest.getMethod(),
                httpRequest.getRequestURL().toString(),
                getClientIpAddress(httpRequest),
                httpRequest.getHeader("User-Agent"),
                requestId);

        try {
            chain.doFilter(request, response);
        } finally {
            long responseTime = System.currentTimeMillis() - startTime;
            
            // Log outgoing response
            logger.info("OUTGOING RESPONSE - Method: {}, URL: {}, Status: {}, Response-Time: {}ms, Request-ID: {}",
                    httpRequest.getMethod(),
                    httpRequest.getRequestURL().toString(),
                    httpResponse.getStatus(),
                    responseTime,
                    requestId);
            
            MDC.clear();
        }
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}
