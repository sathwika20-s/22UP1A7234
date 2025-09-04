package com.affordmed.urlshortener.dto;

import java.time.LocalDateTime;

public class CreateShortUrlResponse {
    private String shortLink;
    private String expiry;

    public CreateShortUrlResponse() {}

    public CreateShortUrlResponse(String shortLink, String expiry) {
        this.shortLink = shortLink;
        this.expiry = expiry;
    }

    // Getters and Setters
    public String getShortLink() { return shortLink; }
    public void setShortLink(String shortLink) { this.shortLink = shortLink; }

    public String getExpiry() { return expiry; }
    public void setExpiry(String expiry) { this.expiry = expiry; }
}