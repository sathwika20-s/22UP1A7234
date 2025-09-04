package com.affordmed.urlshortener.model;

import java.time.LocalDateTime;

public class ClickData {
    private LocalDateTime timestamp;
    private String referrer;
    private String userAgent;
    private String ipAddress;
    private String location;

    public ClickData() {
        this.timestamp = LocalDateTime.now();
    }

    public ClickData(String referrer, String userAgent, String ipAddress, String location) {
        this();
        this.referrer = referrer;
        this.userAgent = userAgent;
        this.ipAddress = ipAddress;
        this.location = location;
    }

    // Getters and Setters
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getReferrer() { return referrer; }
    public void setReferrer(String referrer) { this.referrer = referrer; }

    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
