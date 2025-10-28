package com.example.calendar.model;

public class GroupMember {
    private int groupMemberId;
    private String userId;
    private int groupId;

    // groups テーブル
    private String groupName;
    
    // GroupMembersDAO で使用するコンストラクタ
    public GroupMember(int groupId, String groupName) {
        this.groupId = groupId;
        this.groupName = groupName;
    }

    public GroupMember() {
    }

    public GroupMember(int groupMemberId, String userId, int groupId) {
        this.groupMemberId = groupMemberId;
        this.userId = userId;
        this.groupId = groupId;
    }

    public int getGroupMemberId() {
        return groupMemberId;
    }

    public void setGroupMemberId(int groupMemberId) {
        this.groupMemberId = groupMemberId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    // groups テーブル
    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    @Override
    public String toString() {
        return "GroupMember{" +
               "groupMemberId=" + groupMemberId +
               ", userId='" + userId + '\'' +
               ", groupId=" + groupId +
               '}';
    }
}
