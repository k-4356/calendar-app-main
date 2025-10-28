package com.example.calendar.service;

import com.example.calendar.dao.GroupsDAO;
import com.example.calendar.dao.GroupMembersDAO;
import com.example.calendar.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.SQLException;

/** グループ作成 */
public class GroupCreateService {
    private final GroupsDAO groupsDAO = new GroupsDAO();
    private final GroupMembersDAO groupMembersDAO = new GroupMembersDAO();

    public void createGroup(String groupName, String userId) {
        if (groupName == null || groupName.isBlank() || groupName.length() > 30) {
            throw new IllegalArgumentException("グループ名を1〜30文字で入力してください。");
        }

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);
            // グループを作成
            int groupId = groupsDAO.insertGroup(conn, groupName);

            // グループメンバーを登録（作成者）
            groupMembersDAO.insertGroupMember(conn, userId, groupId);

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackE) {
                    DatabaseUtil.logSQLError("GroupCreateService : ロールバック", rollbackE);
                    throw new RuntimeException("ロールバック処理でDBエラーが発生しました。", e);
                }
            }
            throw new RuntimeException("DBエラーが発生しました。", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    DatabaseUtil.logSQLError("GroupCreateService : AutoCommitリセット失敗", e);
                }
                try {
                    conn.close();
                } catch (SQLException closeE) {
                    DatabaseUtil.logSQLError("GroupCreateService : 接続クローズ失敗", closeE);
                }
            }
        }
    }
}
