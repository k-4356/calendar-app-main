package com.example.calendar.dao;

import com.example.calendar.model.GroupInvitation;
import com.example.calendar.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * グループ用：招待DAO（統合版）
 * 役割：
 * - 招待作成/承認/辞退および作成前チェック（認可・未所属・重複招待）を一箇所に集約
 * - 承認時は招待行を FOR UPDATE でロックし、group_members 追加を冪等に実行
 * - SQLException は Service 側でハンドリングさせるため、そのままスロー
 *
 * 注意：
 * - 検索は user_id 完全一致
 * - 期限チェックは DB 現在時刻（NOW()）基準
 */
public class GroupInviteDAO {

    /** 招待者が該当グループのメンバーか */
    public boolean isMember(String userId, int groupId) throws SQLException {
        final String sql = "SELECT 1 FROM group_members WHERE group_id = ? AND user_id = ? LIMIT 1";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            ps.setString(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("GroupInviteDAO: メンバー確認", e);
            throw e;
        }
    }

    /** 対象ユーザーが該当グループに未所属か */
    public boolean isNotMember(String targetUserId, int groupId) throws SQLException {
        final String sql = "SELECT 1 FROM group_members WHERE group_id = ? AND user_id = ? LIMIT 1";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            ps.setString(2, targetUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return !rs.next();
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("GroupInviteDAO: 未所属確認", e);
            throw e;
        }
    }

    /** 有効（受諾待ち かつ期限内）の重複招待が存在するか */
    public boolean hasActivePendingInvite(int groupId, String invitedUserId) throws SQLException {
        final String sql = "SELECT 1 FROM group_invitations " +
                " WHERE group_id = ? AND invited_user_id = ? " +
                "   AND status = 'PENDING' AND expires_at > NOW() " +
                " LIMIT 1";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            ps.setString(2, invitedUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("GroupInviteDAO: 重複招待確認", e);
            throw e;
        }
    }

    /** user_id 完全一致 ＋ 未所属のみ1件返す（見つからなければ null） */
    public String findUserIdNotInGroupByExactId(int groupId, String userIdExact) throws SQLException {
        final String sql = "SELECT u.user_id " +
                "  FROM users u " +
                " WHERE u.user_id = ? " +
                "   AND NOT EXISTS ( " +
                "         SELECT 1 FROM group_members gm " +
                "          WHERE gm.group_id = ? AND gm.user_id = u.user_id " +
                "   )";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userIdExact);
            ps.setInt(2, groupId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("user_id") : null;
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("GroupInviteDAO: ユーザー検索(完全一致・未所属のみ)", e);
            throw e;
        }
    }

    /**
     * * DB操作: 招待の新規レコード挿入
     * group_invitations テーブルに新しい招待を1件挿入するDB操作
     * ステータスは**PENDING**、期限は**NOW()+7 days**に設定
     */
    public int createInvitation(int groupId, String inviterUserId, String invitedUserId) throws SQLException {
        final String sql = "INSERT INTO group_invitations (group_id, inviter_user_id, invited_user_id, status, expires_at) "
                +
                "VALUES (?, ?, ?, 'PENDING', NOW() + INTERVAL '7 days')";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, groupId);
            ps.setString(2, inviterUserId);
            ps.setString(3, invitedUserId);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                } else {
                    throw new SQLException("招待IDの取得に失敗しました。");
                }
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("GroupInviteDAO: 招待作成(INSERT)", e);
            throw e;
        }
    }

    /** 招待承認：招待ロック→メンバー追加→招待をACCEPTEDへ */
    public boolean acceptInvitation(long invitationId, String invitedUserId) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            Integer groupId = null;

            // SELECT ... FOR UPDATE
            final String sel = "SELECT group_id FROM group_invitations " +
                    " WHERE group_invitation_id = ? AND invited_user_id = ? " +
                    "   AND status = 'PENDING' AND expires_at > NOW() " +
                    " FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(sel)) {
                ps.setLong(1, invitationId);
                ps.setString(2, invitedUserId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next())
                        groupId = rs.getInt("group_id");
                }
            }

            if (groupId == null) { // 有効な招待がない
                conn.rollback();
                return false;
            }

            // メンバー追加（冪等）
            final String insMember = "INSERT INTO group_members (user_id, group_id) VALUES (?, ?) " +
                    "ON CONFLICT (user_id, group_id) DO NOTHING";
            try (PreparedStatement ps = conn.prepareStatement(insMember)) {
                ps.setString(1, invitedUserId);
                ps.setInt(2, groupId);
                ps.executeUpdate();
            }

            // ステータスを ACCEPTED に
            final String upd = "UPDATE group_invitations SET status='ACCEPTED' " +
                    " WHERE group_invitation_id = ? AND status = 'PENDING'";
            int updated;
            try (PreparedStatement ps = conn.prepareStatement(upd)) {
                ps.setLong(1, invitationId);
                updated = ps.executeUpdate();
            }

            if (updated == 1) {
                conn.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("GroupInviteDAO: 承認(招待をACCEPTEDへ UPDATE)", e);
            throw e;
        }
    }

    /** 招待辞退：**有効かつ自分への招待**のみを REJECTED へ更新 */
    public boolean rejectInvitation(long invitationId, String invitedUserId) throws SQLException {
        final String sql = "UPDATE group_invitations " +
                "   SET status = 'REJECTED' " +
                " WHERE group_invitation_id = ? AND invited_user_id = ? " +
                "   AND status = 'PENDING' AND expires_at > NOW()";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, invitationId);
            ps.setString(2, invitedUserId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("GroupInviteDAO: 辞退(招待をREJECTEDへ UPDATE)", e);
            throw e;
        }
    }

    /**
     * * トランザクション制御: 招待作成
     * 招待に必要な権限チェック、重複チェック、そして**createInvitation**の実行を**アトミックに**行う。
     * Service層から呼び出されることを想定。
     */
    public int inviteTransactional(String inviterUserId, int groupId, String invitedUserId) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            int invitationId;
            try {
                // 1. 招待者がメンバーであるかチェック（認可）
                if (!isMember(inviterUserId, groupId))
                    throw new IllegalStateException("このグループを招待する権限がありません");
                // 2. 招待対象が既にメンバーでないかチェック（未所属）
                if (!isNotMember(invitedUserId, groupId))
                    throw new IllegalStateException("対象ユーザーは既にメンバーです");
                // 3. 有効な重複招待が存在しないかチェック
                if (hasActivePendingInvite(groupId, invitedUserId))
                    throw new IllegalStateException("既に有効な招待が存在します");

                // 4. 招待レコードをDBに挿入し、IDを取得
                invitationId = createInvitation(groupId, inviterUserId, invitedUserId);
                conn.commit();
                return invitationId;
            } catch (SQLException e) {
                conn.rollback();
                DatabaseUtil.logSQLError("GroupInviteDAO: 招待作成", e);
                throw e;
            } catch (RuntimeException re) {
                conn.rollback();
                throw re;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /** 招待承認 */
    public boolean acceptTransactional(String invitedUserId, long invitationId) throws SQLException {
        // 実質 acceptInvitation と同義（命名互換のためキープ）
        return acceptInvitation(invitationId, invitedUserId);
    }

    /** 招待辞退 */
    public boolean rejectTransactional(String invitedUserId, long invitationId) throws SQLException {
        // 実質 rejectInvitation と同義（命名互換のためキープ）
        return rejectInvitation(invitationId, invitedUserId);
    }

    /**
     * 指定された招待IDに基づいてグループ招待情報を検索します。
     *
     * @param invitationId 検索するグループ招待のID
     * @return 招待IDに一致するGroupInvitationオブジェクトをOptionalで返します。見つからない場合はOptional.empty()を返します。
     * @throws SQLException データベースアクセスエラーが発生した場合
     */
    public Optional<GroupInvitation> findInvitationByInvitationId(int invitationId) throws SQLException {
        String sql = """
                SELECT
                        i.group_invitation_id,
                        i.group_id,
                        g.group_name,
                        i.inviter_user_id,
                        i.invited_user_id,
                        i.created_at,
                        i.status,
                        i.expires_at
                    FROM
                        group_invitations i
                        LEFT JOIN groups g
                            ON i.group_id = g.group_id
                    WHERE
                        i.group_invitation_id = ?;
                """;
        GroupInvitation groupInvitation = new GroupInvitation();

        try (Connection connection = DatabaseUtil.getConnection();
                PreparedStatement pstm = connection.prepareStatement(sql)) {
            pstm.setInt(1, invitationId);

            try (ResultSet rs = pstm.executeQuery()) {
                if (rs.next()) {
                    groupInvitation.setInvitationId(rs.getInt("group_invitation_id"));
                    groupInvitation.setGroupId(rs.getInt("group_id"));
                    groupInvitation.setGroupName(rs.getString("group_name"));
                    groupInvitation.setInviterUserId(rs.getString("inviter_user_id"));
                    groupInvitation.setInvitedUserId(rs.getString("invited_user_id"));
                    groupInvitation.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    groupInvitation.setStatus(rs.getString("status"));
                    groupInvitation.setExpiresAt(rs.getTimestamp("expires_at").toLocalDateTime());
                    return Optional.of(groupInvitation); // 招待が見つかった場合
                }
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("GroupInviteDAO: グループ招待データ取得エラー", e);
            throw e;
        }
        return Optional.empty(); // 招待が見つからなかった場合
    }
}
