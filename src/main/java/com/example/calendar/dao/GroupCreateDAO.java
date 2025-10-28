package com.example.calendar.dao;

import com.example.calendar.util.DatabaseUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class GroupCreateDAO {

    /* グループ作成機能のトランザクション管理を行うメソッド */
    public void registerGroup(String groupName, String userId) throws SQLException {

        GroupsDAO groupsDAO = new GroupsDAO();
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            // グループを作成
            int groupId = groupsDAO.insertGroup(conn, groupName);
            // グループメンバーを登録（作成者）
            insertGroupMember(conn, userId, groupId);

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackE) {
                    DatabaseUtil.logSQLError("GroupCreateDAO : ロールバック", rollbackE);
                    throw rollbackE;
                }
            }
            throw e;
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

    /**
     * グループ作成が行われたとき、グループ作成者がメンバーとして登録されます。
     * 
     * @param userId     グループを作成したユーザーのID
     * @param groupId    作成されたグループのID
     * @param Connection conn ロールバックをサービスで行うため、引数になっている。
     */
    public int insertGroupMember(Connection conn, String userId, int groupId) throws SQLException {
        String sql = "INSERT INTO group_members (user_id, group_id) VALUES (?, ?)";

        int rowsAffected = 0;
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            pstmt.setInt(2, groupId);

            rowsAffected = pstmt.executeUpdate();
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("GroupMembersDAO: グループ作成者のグループメンバー登録処理", e);
            throw e;
        }
        return rowsAffected;
    }
}
