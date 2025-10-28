package com.example.calendar.model;

import java.time.LocalDateTime;

public class Event {
    // events テーブルの値
    private int eventId; // イベントID(PK)
    private Integer groupId; // グループID(FK)
    private String userId; // ユーザーID(FK)
    private Integer priorityId; // 予定の優先順位ID(FK)
    private int colorId; // 予定の色(分類分け)に使用するID(FK)
    private String title; // 予定名
    private String description; // 予定の詳細メモ
    private String location; // 予定の詳細メモ
    private LocalDateTime startTime; // 予定の開始時間
    private LocalDateTime endTime; // 予定の終了時間

    // 外部キー関連情報
    private String priorityName; // (priorities) 予定の優先順位名
    private Integer priorityLevel; // (priorities) 予定の優先順位
    private String hexCode; // (colors) 実際のカラーコード
    private String groupName;

    // デフォルトコンストラクタ
    public Event() {
    }

    // 個人の予定(カレンダー情報)を保持するコンストラクタ
    public Event(int eventId, String userId, String priorityName, Integer priorityLevel, String hexCode, String title,
            String description, String location, LocalDateTime startTime, LocalDateTime endTime, Integer groupId,
            String groupName) {
        this.eventId = eventId;
        this.userId = userId;
        this.priorityName = priorityName;
        this.priorityLevel = priorityLevel;
        this.hexCode = hexCode;
        this.title = title;
        this.description = description;
        this.location = location;
        this.startTime = startTime;
        this.endTime = endTime;
        this.groupId = groupId;
        this.groupName = groupName;
    }

    // グループの予定(カレンダー情報)を保持するコンストラクタ
    public Event(int eventId, Integer groupId, String userId, String priorityName, Integer priorityLevel, String hexCode,
            String title, String description, String location, LocalDateTime startTime, LocalDateTime endTime, String groupName) {
        this.eventId = eventId;
        this.groupId = groupId;
        this.userId = userId;
        this.priorityName = priorityName;
        this.priorityLevel = priorityLevel;
        this.hexCode = hexCode;
        this.title = title;
        this.description = description;
        this.location = location;
        this.startTime = startTime;
        this.endTime = endTime;
        this.groupName = groupName;
    }

    // 新規予定登録用のコンストラクタ（DAOでINSERT時に使用）
    public Event(int eventId, String userId, Integer priorityId, int colorId, String title, String description,
            String location, LocalDateTime startTime, LocalDateTime endTime) {
        this.eventId = eventId; // 通常は0または無視（自動採番）
        this.userId = userId;
        this.priorityId = priorityId;
        this.colorId = colorId;
        this.title = title;
        this.description = description;
        this.location = location;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // ゲッターとセッター
    // events テーブル
    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Integer getPriorityId() {
        return priorityId;
    }

    public void setPriorityId(Integer priorityId) {
        this.priorityId = priorityId;
    }

    public int getColorId() {
        return colorId;
    }

    public void setColorId(int colorId) {
        this.colorId = colorId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    // events 以外のテーブル
    public String getPriorityName() {
        return priorityName;
    }

    public void setPriorityName(String priorityName) {
        this.priorityName = priorityName;
    }

    public Integer getPriorityLevel() {
        return priorityLevel;
    }

    public void setPriorityLevel(Integer priorityLevel) {
        this.priorityLevel = priorityLevel;
    }

    public String getHexCode() {
        return hexCode;
    }

    public void setHexCode(String hexCode) {
        this.hexCode = hexCode;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Event event = (Event) o;
        return eventId == event.eventId;
    }

    @Override
    public int hashCode() {
        return Integer.valueOf(eventId).hashCode();
    }
}
