package com.example.calendar.service;

import java.sql.Connection;
import java.sql.SQLException;

import com.example.calendar.dao.GroupsDAO;
import com.example.calendar.util.DatabaseUtil;

public class GroupUpdateService {

    private final GroupsDAO groupsDAO = new GroupsDAO();

    /**
     * グループ名の更新（グループ所属メンバーなら誰でも可）
     * 認可チェックは DAO 側の UPDATE ... AND EXISTS(...) に集約
     */
    public boolean updateGroupName(String userId, int groupId, String newName) {
        if (userId == null || userId.isBlank()) throw new IllegalArgumentException("ユーザーIDが不正です。");
        if (groupId <= 0) throw new IllegalArgumentException("グループIDが不正です。");
        if (newName == null || newName.isBlank()) throw new IllegalArgumentException("グループ名は必須です。");
        if (newName.length() > 30) throw new IllegalArgumentException("グループ名は30文字以内で入力してください。");

        try (Connection conn = DatabaseUtil.getConnection()) {
            // 1本のUPDATEで「メンバーかつ存在するグループ」に限定して更新
            return groupsDAO.updateGroupNameIfMember(conn, userId, groupId, newName);
        } catch (SQLException e) {
            throw new RuntimeException("グループ名更新中にDBエラーが発生しました。", e);
        }
    }
}
