package com.affordmed.urlshortener.service;

import com.affordmed.urlshortener.model.ClickData;
import com.affordmed.urlshortener.model.ShortenedUrl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.net.URL;
import java.net.MalformedURLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

@Service
public class UrlShortenerService {
    
    private static final Logger logger = LoggerFactory.getLogger(UrlShortenerService.class);
    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int SHORTCODE_LENGTH = 6;
    private static final Pattern SHORTCODE_PATTERN = Pattern.compile("^[a-zA-Z0-9]{4,10}$");
    
    private final Map<String, ShortenedUrl> urlDatabase = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public ShortenedUrl createShortenedUrl(String url, Integer validity, String customShortcode) {
        logger.info("Creating shortened URL - URL: {}, Validity: {} minutes, Custom shortcode: {}", 
                   url, validity, customShortcode);

        // Validate URL format
        if (!isValidUrl(url)) {
            logger.error("Invalid URL format: {}", url);
            throw new IllegalArgumentException("The provided URL is not in a valid format");
        }

        // Determine shortcode
        String shortcode;
        if (customShortcode != null && !customShortcode.trim().isEmpty()) {
            if (!isValidShortcode(customShortcode)) {
                logger.error("Invalid shortcode format: {}", customShortcode);
                throw new IllegalArgumentException("Shortcode must be alphanumeric and 4-10 characters long");
            }
            if (!isShortcodeUnique(customShortcode)) {
                logger.error("Shortcode collision: {}", customShortcode);
                throw new IllegalStateException("The provided shortcode is already in use");
            }
            shortcode = customShortcode;
        } else {
            shortcode = generateUniqueShortcode();
        }

        // Create and store shortened URL
        ShortenedUrl shortenedUrl = new ShortenedUrl(shortcode, url, validity);
        urlDatabase.put(shortcode, shortenedUrl);

        logger.info("Successfully created shortened URL - Shortcode: {}, Expiry: {}", 
                   shortcode, shortenedUrl.getExpiryTime());

        return shortenedUrl;
    }

    public ShortenedUrl getShortenedUrl(String shortcode) {
        logger.info("Retrieving shortened URL for shortcode: {}", shortcode);
        
        ShortenedUrl shortenedUrl = urlDatabase.get(shortcode);
        if (shortenedUrl == null) {
            logger.error("Shortcode not found: {}", shortcode);
            return null;
        }

        if (shortenedUrl.isExpired()) {
            logger.warn("Attempted to access expired shortcode: {}", shortcode);
            return null;
        }

        return shortenedUrl;
    }

    public void recordClick(String shortcode, String referrer, String userAgent, String ipAddress) {
        logger.info("Recording click for shortcode: {} from IP: {}", shortcode, ipAddress);
        
        ShortenedUrl shortenedUrl = urlDatabase.get(shortcode);
        if (shortenedUrl != null && !shortenedUrl.isExpired()) {
            ClickData clickData = new ClickData(
                referrer != null ? referrer : "direct",
                userAgent != null ? userAgent : "unknown",
                ipAddress,
                "unknown" // Simplified location for demo
            );
            
            shortenedUrl.addClick(clickData);
            logger.info("Click recorded successfully. Total clicks: {}", shortenedUrl.getTotalClicks());
        }
    }

    private boolean isValidUrl(String url) {
        try {
            new URL(url);
            return true;
        } catch (MalformedURLException e) {
            return false;
        }
    }

    private boolean isValidShortcode(String shortcode) {
        return SHORTCODE_PATTERN.matcher(shortcode).matches();
    }

    private boolean isShortcodeUnique(String shortcode) {
        return !urlDatabase.containsKey(shortcode);
    }

    private String generateUniqueShortcode() {
        String shortcode;
        do {
            shortcode = generateRandomShortcode();
        } while (!isShortcodeUnique(shortcode));
        return shortcode;
    }

    private String generateRandomShortcode() {
        StringBuilder sb = new StringBuilder(SHORTCODE_LENGTH);
        for (int i = 0; i < SHORTCODE_LENGTH; i++) {
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }
}

