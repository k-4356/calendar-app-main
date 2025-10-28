package com.example.calendar.model;

import java.time.LocalDateTime;

public class Chat {
    private int messageId;
    private int eventId;
    private String userId;
    private String messageText;
    private LocalDateTime sentAt;

    // デフォルトコンストラクタを追加
    public Chat() {
    }

    public Chat(int eventId, String userId, String messageText, LocalDateTime sentAt) {
        this.eventId = eventId;
        this.userId = userId;
        this.messageText = messageText;
        this.sentAt = sentAt;
    }

    public Chat(int messageId, int eventId, String userId, String messageText, LocalDateTime sentAt) {
        this.messageId = messageId;
        this.eventId = eventId;
        this.userId = userId;
        this.messageText = messageText;
        this.sentAt = sentAt;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getMessageText() {
        return messageText;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public int getMessageId() {
        return messageId;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

}
