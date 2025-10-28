package com.example.calendar.model;

public class NotificationDTO {
    private int id;
    private String userId;
    private String message;
    private String createdAtStr;
    private String url;

    public NotificationDTO() {
    }

    public NotificationDTO(int id, String userId, String message, String createdAtStr, String url) {
        this.id = id;
        this.userId = userId;
        this.message = message;
        this.createdAtStr = createdAtStr;
        this.url = url;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCreatedAtStr() {
        return createdAtStr;
    }

    public void setCreatedAtStr(String createdAtStr) {
        this.createdAtStr = createdAtStr;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
