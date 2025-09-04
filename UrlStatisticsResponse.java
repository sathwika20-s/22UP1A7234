package com.affordmed.urlshortener.dto;

import com.affordmed.urlshortener.model.ClickData;
import java.time.LocalDateTime;
import java.util.List;

public class UrlStatisticsResponse {
    private String shortcode;
    private String originalUrl;
    private String createdAt;
    private String expiryDate;
    private int totalClicks;
    private List<ClickData> clickDetails;

    // Constructors
    public UrlStatisticsResponse() {}

    // Getters and Setters
    public String getShortcode() { return shortcode; }
    public void setShortcode(String shortcode) { this.shortcode = shortcode; }

    public String getOriginalUrl() { return originalUrl; }
    public void setOriginalUrl(String originalUrl) { this.originalUrl = originalUrl; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public int getTotalClicks() { return totalClicks; }
    public void setTotalClicks(int totalClicks) { this.totalClicks = totalClicks; }

    public List<ClickData> getClickDetails() { return clickDetails; }
    public void setClickDetails(List<ClickData> clickDetails) { this.clickDetails = clickDetails; }
}
