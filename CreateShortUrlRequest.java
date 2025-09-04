package com.affordmed.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;

public class CreateShortUrlRequest {
    @NotBlank(message = "URL is required")
    private String url;
    
    @Min(value = 1, message = "Validity must be a positive integer")
    private Integer validity = 30; // Default 30 minutes
    
    private String shortcode;

    // Constructors
    public CreateShortUrlRequest() {}

    public CreateShortUrlRequest(String url, Integer validity, String shortcode) {
        this.url = url;
        this.validity = validity != null ? validity : 30;
        this.shortcode = shortcode;
    }

    // Getters and Setters
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public Integer getValidity() { return validity; }
    public void setValidity(Integer validity) { this.validity = validity != null ? validity : 30; }

    public String getShortcode() { return shortcode; }
    public void setShortcode(String shortcode) { this.shortcode = shortcode; }
}