package com.example.calendar.model;

import java.time.LocalDateTime;

public class GroupInvitation {
    private int invitationId;
    private int groupId;
    private String inviterUserId;
    private String invitedUserId;
    private LocalDateTime createdAt;
    private String status;
    private LocalDateTime expiresAt;
    // 外部キー
    private String groupName;

    public GroupInvitation() {
    }

    public int getInvitationId() {
        return invitationId;
    }

    public void setInvitationId(int invitationId) {
        this.invitationId = invitationId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public String getInviterUserId() {
        return inviterUserId;
    }

    public void setInviterUserId(String inviterUserId) {
        this.inviterUserId = inviterUserId;
    }

    public String getInvitedUserId() {
        return invitedUserId;
    }

    public void setInvitedUserId(String invitedUserId) {
        this.invitedUserId = invitedUserId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    @Override
    public String toString() {
        return "GroupInvitation{" +
               "invitationId=" + invitationId +
               ", groupId=" + groupId +
               ", inviterUserId='" + inviterUserId + '\'' +
               ", invitedUserId='" + invitedUserId + '\'' +
               ", createdAt=" + createdAt +
               ", status='" + status + '\'' +
               ", expiresAt=" + expiresAt +
               ", groupName='" + groupName + '\'' +
               '}';
    }
}
