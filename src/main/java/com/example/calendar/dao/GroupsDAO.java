package com.example.calendar.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.example.calendar.util.DatabaseUtil;

/** groups への単純INSERT/更新/削除系 */
public class GroupsDAO {

    /** groups に1件追加し、生成された group_id を返す */
    public int insertGroup(Connection conn, String groupName) throws SQLException {
        final String sql = "INSERT INTO groups (group_name) VALUES (?) RETURNING group_id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, groupName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt("group_id");
            }
        }
        throw new SQLException("group_id の取得に失敗しました。");
    }

    // ---------- ここから削除系 ----------

    /** groups に対象のグループIDが存在するかどうかを確認 */
    public boolean exists(Connection conn, int groupId) throws SQLException {
        final String sql = "SELECT 1 FROM groups WHERE group_id = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // 結果があれば true
            }
        }
    }

    /**
     * 依存レコードを削除してから groups を削除（FK に ON DELETE CASCADE が無い前提）
     * 呼び出し側でトランザクション（autoCommit=false / commit or rollback）。
     */
    public void deleteGroupCascade(Connection conn, int groupId) throws SQLException {

        // 1. グループに紐づく予定に関連するチャットログを削除
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM chats WHERE event_id IN (SELECT event_id FROM events WHERE group_id = ?)")) {
            ps.setInt(1, groupId);
            ps.executeUpdate();
        }

        // 2. グループに紐づく予定に関連するリマインダーを削除
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM reminders WHERE event_id IN (SELECT event_id FROM events WHERE group_id = ?)")) {
            ps.setInt(1, groupId);
            ps.executeUpdate();
        }

        // 3. グループに紐づく予定を削除
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM events WHERE group_id = ?")) {
            ps.setInt(1, groupId);
            ps.executeUpdate();
        }

        // 4. グループに紐づくTODOに関連するリマインダーを削除
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM reminders WHERE todo_id IN (SELECT todo_id FROM todos WHERE group_id = ?)")) {
            ps.setInt(1, groupId);
            ps.executeUpdate();
        }

        // 5. グループに紐づくTODOを削除
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM todos WHERE group_id = ?")) {
            ps.setInt(1, groupId);
            ps.executeUpdate();
        }

        // 6. グループへの招待情報を削除
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM group_invitations WHERE group_id = ?")) {
            ps.setInt(1, groupId);
            ps.executeUpdate();
        }

        // 7. グループのメンバー情報を削除
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM group_members WHERE group_id = ?")) {
            ps.setInt(1, groupId);
            ps.executeUpdate();
        }

        // 8. 最後に親テーブルである groups 自体を削除
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM groups WHERE group_id = ?")) {
            ps.setInt(1, groupId);
            int rows = ps.executeUpdate();
            if (rows != 1) {
                // 削除行数が1でない場合はDB整合性エラーとして例外をスロー
                throw new SQLException("groups の削除に失敗しました（削除行数=" + rows + "）");
            }
        }
    }

    // ---------- ここから更新系 ----------
    /** メンバーであれば更新（認可チェック＋更新を1本のSQLで） */
    public boolean updateGroupNameIfMember(Connection conn, String userId, int groupId, String newName)
            throws SQLException {
        final String sql = """
                UPDATE groups g
                   SET group_name = ?
                 WHERE g.group_id = ?
                   AND EXISTS (
                         SELECT 1
                           FROM group_members gm
                          WHERE gm.group_id = g.group_id
                            AND gm.user_id  = ?
                   )
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newName);
            ps.setInt(2, groupId);
            ps.setString(3, userId);
            int rows = ps.executeUpdate();
            return rows == 1; // 1行更新できた＝「グループ存在」かつ「userはメンバー」
        }
    }

    /**
     * グループIDからグループ名を取得するメソッド
     * 
     * @param groupId グループID
     * @return グループ名 (見つからない場合はnull)
     * @throws SQLException データベースアクセスエラーが発生した場合
     */
    public String findGroupNameByGroupId(int groupId) throws SQLException {
        final String sql = "SELECT group_name FROM groups WHERE group_id = ?";
        try (Connection conn = com.example.calendar.util.DatabaseUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("group_name");
                }
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("GroupsDAO: グループ名取得失敗, groupId:" + groupId, e);
            throw e;
        }
        return null;
    }
}
