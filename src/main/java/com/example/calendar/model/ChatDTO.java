package com.example.calendar.model;

import java.time.format.DateTimeFormatter;

public class ChatDTO {
    private int messageId;
    private int eventId;
    private String userId;
    private String messageText;
    private String formattedSentAt; // フォーマット済みのタイムスタンプ

    // コンストラクタ (Chatオブジェクトから変換)
    public ChatDTO(Chat chat) {
        this.messageId = chat.getMessageId();
        this.eventId = chat.getEventId();
        this.userId = chat.getUserId();
        this.messageText = chat.getMessageText();
        if (chat.getSentAt() != null) {
            // LocalDateTimeを"YYYY/MM/DD HH:mm:ss"形式の文字列にフォーマット
            this.formattedSentAt = chat.getSentAt().format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"));
        } else {
            this.formattedSentAt = "";
        }
    }

    // Getterメソッド
    public int getMessageId() {
        return messageId;
    }

    public int getEventId() {
        return eventId;
    }

    public String getUserId() {
        return userId;
    }

    public String getMessageText() {
        return messageText;
    }

    public String getFormattedSentAt() {
        return formattedSentAt;
    }

    // Setterメソッド (必要であれば追加)
    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public void setFormattedSentAt(String formattedSentAt) {
        this.formattedSentAt = formattedSentAt;
    }
}
