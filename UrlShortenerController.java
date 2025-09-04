package com.affordmed.urlshortener.controller;

import com.affordmed.urlshortener.dto.*;
import com.affordmed.urlshortener.model.ShortenedUrl;
import com.affordmed.urlshortener.service.UrlShortenerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;

@RestController
public class UrlShortenerController {
    
    private static final Logger logger = LoggerFactory.getLogger(UrlShortenerController.class);
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    
    @Autowired
    private UrlShortenerService urlShortenerService;
    
    @Value("${server.port:8080}")
    private String serverPort;

    @PostMapping("/shorturls")
    public ResponseEntity<?> createShortUrl(@Valid @RequestBody CreateShortUrlRequest request) {
        logger.info("POST /shorturls - Creating short URL for: {}", request.getUrl());
        
        try {
            ShortenedUrl shortenedUrl = urlShortenerService.createShortenedUrl(
                request.getUrl(), 
                request.getValidity(), 
                request.getShortcode()
            );
            
            String shortLink = String.format("http://hostname:port/%s", shortenedUrl.getShortcode());
            String expiry = shortenedUrl.getExpiryTime().format(ISO_FORMATTER) + "Z";
            
            CreateShortUrlResponse response = new CreateShortUrlResponse(shortLink, expiry);
            
            logger.info("Short URL created successfully - Shortcode: {}", shortenedUrl.getShortcode());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (IllegalArgumentException e) {
            logger.error("Bad request while creating short URL: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new ErrorResponse("Invalid request", e.getMessage()));
            
        } catch (IllegalStateException e) {
            logger.error("Shortcode collision: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse("Shortcode collision", e.getMessage()));
            
        } catch (Exception e) {
            logger.error("Unexpected error while creating short URL", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal server error", "An unexpected error occurred"));
        }
    }

    @GetMapping("/shorturls/{shortcode}")
    public ResponseEntity<?> getUrlStatistics(@PathVariable String shortcode) {
        logger.info("GET /shorturls/{} - Retrieving URL statistics", shortcode);
        
        try {
            ShortenedUrl shortenedUrl = urlShortenerService.getShortenedUrl(shortcode);
            
            if (shortenedUrl == null) {
                logger.warn("Shortcode not found or expired: {}", shortcode);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ErrorResponse("Not found", "The specified shortcode does not exist"));
            }
            
            if (shortenedUrl.isExpired()) {
                logger.warn("Attempting to access expired shortcode statistics: {}", shortcode);
                return ResponseEntity.status(HttpStatus.GONE)
                        .body(new ErrorResponse("Expired", "The specified short link has expired"));
            }
            
            UrlStatisticsResponse response = new UrlStatisticsResponse();
            response.setShortcode(shortenedUrl.getShortcode());
            response.setOriginalUrl(shortenedUrl.getOriginalUrl());
            response.setCreatedAt(shortenedUrl.getCreatedAt().format(ISO_FORMATTER) + "Z");
            response.setExpiryDate(shortenedUrl.getExpiryTime().format(ISO_FORMATTER) + "Z");
            response.setTotalClicks(shortenedUrl.getTotalClicks());
            response.setClickDetails(shortenedUrl.getClicks());
            
            logger.info("URL statistics retrieved successfully - Total clicks: {}", shortenedUrl.getTotalClicks());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Unexpected error while retrieving URL statistics", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal server error", "An unexpected error occurred"));
        }
    }

    @GetMapping("/{shortcode}")
    public ResponseEntity<?> redirectToOriginalUrl(@PathVariable String shortcode, HttpServletRequest request) {
        logger.info("GET /{} - Redirecting to original URL", shortcode);
        
        try {
            ShortenedUrl shortenedUrl = urlShortenerService.getShortenedUrl(shortcode);
            
            if (shortenedUrl == null) {
                logger.warn("Shortcode not found for redirect: {}", shortcode);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ErrorResponse("Not found", "The specified shortcode does not exist"));
            }
            
            if (shortenedUrl.isExpired()) {
                logger.warn("Attempting to access expired shortcode: {}", shortcode);
                return ResponseEntity.status(HttpStatus.GONE)
                        .body(new ErrorResponse("Expired", "The specified short link has expired"));
            }
            
            // Record click analytics
            String referrer = request.getHeader("Referer");
            String userAgent = request.getHeader("User-Agent");
            String ipAddress = getClientIpAddress(request);
            
            urlShortenerService.recordClick(shortcode, referrer, userAgent, ipAddress);
            
            logger.info("Redirecting to original URL: {}", shortenedUrl.getOriginalUrl());
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header("Location", shortenedUrl.getOriginalUrl())
                    .build();
            
        } catch (Exception e) {
            logger.error("Unexpected error during redirect", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal server error", "An unexpected error occurred"));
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