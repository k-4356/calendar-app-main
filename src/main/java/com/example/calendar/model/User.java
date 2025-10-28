package com.example.calendar.model;

import java.time.LocalDateTime;

public class User {
    // users テーブルの値
    private String userId; // ユーザーID(PK)
    private String hashedPassword; // ハッシュ化されたパスワード
    private String email; // email
    private LocalDateTime activeAt; // アカウント作成日時
    private LocalDateTime updatedAt; // アカウント更新日時

    // users テーブル以外の値
    private String plainPassword;

    // デフォルトコンストラクタ
    public User() {
    }

    // アカウント作成機能で使用するコンストラクタ
    public User(String userId, String plainPassword, String email) {
        this.userId = userId;
        this.plainPassword = plainPassword;
        this.email = email;
    }

    // ログイン機能で使用するコンストラクタ
    // サービス層に渡すため
    public User(String userId, String plainPassword) {
        this.userId = userId;
        this.plainPassword = plainPassword;
    }

    // サービス層に返すため
    public User(String userId, String hashedPassword, boolean isHashed) {
        this.userId = userId;
        this.hashedPassword = hashedPassword;
    }

    // ゲッターとセッター
    public String getUserId() {
        return userId;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }
    public String getHashedPassword() {
        return hashedPassword;
    }
    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public LocalDateTime getActiveAt() {
        return activeAt;
    }
    public void setActiveAt(LocalDateTime activeAt) {
        this.activeAt = activeAt;
    }
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // users テーブル以外の値
    public String getPlainPassword() {
        return plainPassword;
    }

    public void setPlainPassword(String plainPassword) {
        this.plainPassword = plainPassword;
    }
}
