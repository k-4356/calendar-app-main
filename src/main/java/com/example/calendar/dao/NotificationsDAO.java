package com.example.calendar.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.example.calendar.model.Notification;
import com.example.calendar.util.DatabaseUtil;

/**
 * 通知データへのアクセスを提供するDAOクラスです。
 * データベースとのやり取りを行い、通知の保存などの操作を処理します。
 */
public class NotificationsDAO {
    /**
     * 新しい通知をデータベースに保存します。
     * 通知オブジェクトのIDは、保存後にデータベースによって生成されたIDで更新されます。
     *
     * @param notification 保存するNotificationオブジェクト
     * @return IDが更新されたNotificationオブジェクト
     * @throws SQLException データベースアクセスエラーが発生した場合
     */
    public Notification saveNotification(Notification notification) throws SQLException {
        // 通知データをnotificationsテーブルに挿入するSQLクエリ
        String sql = """
                INSERT
                    INTO notifications(user_id, type, message, event_id, todo_id, group_invitation_id, sender_user_id)
                    VALUES (? , ? , ? , ? , ? , ? , ? );
                """;

        try (Connection connection = DatabaseUtil.getConnection();
                PreparedStatement pstm = connection.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            pstm.setString(1, notification.getUserId());
            pstm.setString(2, notification.getType());
            pstm.setString(3, notification.getMessage());
            setNullableInt(pstm, 4, notification.getEventId());
            setNullableInt(pstm, 5, notification.getTodoId());
            setNullableInt(pstm, 6, notification.getGroupInvitationId());
            pstm.setString(7, notification.getSenderUserId());

            int affectedRows = pstm.executeUpdate();

            if (affectedRows > 0) {
                // 挿入された通知の自動生成されたIDを取得
                try (ResultSet generatedKeys = pstm.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        notification.setId(generatedKeys.getInt(1));
                        notification.setCreatedAt(generatedKeys.getTimestamp("created_at").toLocalDateTime());
                    }
                }
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("NotificationsDAO: 通知データ保存失敗", e);
            throw e;
        }
        return notification;
    }

    /**
     * 指定されたユーザーIDの通知リストをデータベースから取得します。
     * 通知は作成日時の降順でソートされます。
     *
     * @param userId 通知を取得するユーザーのID
     * @return 指定されたユーザーIDに関連するNotificationオブジェクトのリスト
     * @throws SQLException データベースアクセスエラーが発生した場合
     */
    public List<Notification> findNotificationsByUserId(String userId) throws SQLException {
        List<Notification> notifications = new ArrayList<>();
        String sql = """
                SELECT
                    notification_id, user_id, type, message, created_at, is_read, event_id, todo_id, group_invitation_id, sender_user_id
                FROM
                    notifications
                WHERE
                    user_id = ?
                ORDER BY
                    created_at DESC;
                """;

        try (Connection connection = DatabaseUtil.getConnection();
                PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, userId);
            try (ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    Notification notification = new Notification();
                    notification.setId(rs.getInt("notification_id"));
                    notification.setUserId(rs.getString("user_id"));
                    notification.setType(rs.getString("type"));
                    notification.setMessage(rs.getString("message"));
                    notification.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    notification.setRead(rs.getBoolean("is_read"));

                    // event_idがNULLでない場合のみ設定
                    int eventId = rs.getInt("event_id");
                    if (!rs.wasNull()) {
                        notification.setEventId(eventId);
                    }

                    // todo_idがNULLでない場合のみ設定
                    int todoId = rs.getInt("todo_id");
                    if (!rs.wasNull()) {
                        notification.setTodoId(todoId);
                    }

                    // group_invitation_idがNULLでない場合のみ設定
                    int groupInvitationId = rs.getInt("group_invitation_id");
                    if (!rs.wasNull()) {
                        notification.setGroupInvitationId(groupInvitationId);
                    }

                    notification.setSenderUserId(rs.getString("sender_user_id"));
                    notifications.add(notification);
                }
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("NotificationsDAO: ユーザーIDによる通知リスト取得失敗", e);
            throw e;
        }
        return notifications;
    }

    /**
     * 指定されたユーザーIDの未読通知リストをデータベースから取得します。
     * 通知は作成日時の降順でソートされます。
     *
     * @param userId 未読通知を取得するユーザーのID
     * @return 指定されたユーザーIDに関連する未読Notificationオブジェクトのリスト
     * @throws SQLException データベースアクセスエラーが発生した場合
     */
    public List<Notification> findUnreadNotificationsByUserId(String userId) throws SQLException {
        List<Notification> notifications = new ArrayList<>();
        String sql = """
                SELECT
                    notification_id, user_id, type, message, created_at, is_read, event_id, todo_id, group_invitation_id, sender_user_id
                FROM
                    notifications
                WHERE
                    user_id = ? AND is_read = FALSE
                ORDER BY
                    created_at DESC;
                """;

        try (Connection connection = DatabaseUtil.getConnection();
                PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, userId);
            try (ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    Notification notification = new Notification();
                    notification.setId(rs.getInt("notification_id"));
                    notification.setUserId(rs.getString("user_id"));
                    notification.setType(rs.getString("type"));
                    notification.setMessage(rs.getString("message"));
                    notification.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    notification.setRead(rs.getBoolean("is_read"));

                    // event_idがNULLでない場合のみ設定
                    int eventId = rs.getInt("event_id");
                    if (!rs.wasNull()) {
                        notification.setEventId(eventId);
                    }

                    // todo_idがNULLでない場合のみ設定
                    int todoId = rs.getInt("todo_id");
                    if (!rs.wasNull()) {
                        notification.setTodoId(todoId);
                    }

                    // group_invitation_idがNULLでない場合のみ設定
                    int groupInvitationId = rs.getInt("group_invitation_id");
                    if (!rs.wasNull()) {
                        notification.setGroupInvitationId(groupInvitationId);
                    }

                    notification.setSenderUserId(rs.getString("sender_user_id"));
                    notifications.add(notification);
                }
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("NotificationsDAO: ユーザーIDによる未読通知リスト取得失敗", e);
            throw e;
        }
        return notifications;
    }

    /**
     * 指定された通知IDの通知を既読としてマークします。
     *
     * @param notificationId 既読にする通知のID
     * @return 更新が成功した場合はtrue、それ以外の場合はfalse
     * @throws SQLException データベースアクセスエラーが発生した場合
     */
    public boolean markNotificationAsRead(int notificationId) throws SQLException {
        String sql = """
                UPDATE
                    notifications
                SET
                    is_read = TRUE
                WHERE
                    notification_id = ?;
                """;

        try (Connection connection = DatabaseUtil.getConnection();
                PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, notificationId);
            int affectedRows = pstm.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("NotificationsDAO: 通知を既読に更新失敗", e);
            throw e;
        }
    }

    /**
     * 指定されたユーザーIDとイベントIDに関連するチャット通知をすべて既読としてマークします。
     *
     * @param userId  通知のユーザーID
     * @param eventId 関連するイベントのID
     * @return 更新された通知の数
     * @throws SQLException データベースアクセスエラーが発生した場合
     */
    public int markChatNotificationsAsReadByEventId(String userId, int eventId) throws SQLException {
        String sql = """
                UPDATE
                    notifications
                SET
                    is_read = TRUE
                WHERE
                    user_id = ?
                    AND event_id = ?
                    AND type = 'CHAT'
                    AND is_read = FALSE;
                """;

        try (Connection connection = DatabaseUtil.getConnection();
                PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, userId);
            pstm.setInt(2, eventId);
            return pstm.executeUpdate();
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("NotificationsDAO: チャット通知を既読に更新失敗 (イベントID)", e);
            throw e;
        }
    }

    /**
     * 指定された招待IDに関連するグループ招待通知を既読としてマークします。
     *
     * @param invitationId 既読にするグループ招待のID
     * @return 更新が成功した場合はtrue、それ以外の場合はfalse
     * @throws SQLException データベースアクセスエラーが発生した場合
     */
    public boolean markInviteNotificationAsReadByInvitationId(int invitationId) throws SQLException {
        String sql = """
                UPDATE notifications
                    SET
                        is_read = TRUE
                    WHERE
                        group_invitation_id = ?
                        AND type = 'GROUP_INVITE'
                        AND is_read = FALSE;
                """;
        try (Connection connection = DatabaseUtil.getConnection();
                PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, invitationId);
            int affectedRows = pstm.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("NotificationsDAO: 通知を既読に更新失敗", e);
            throw e;
        }
    }
    /**
     * 指定された値が0より大きい場合、PreparedStatementにint値を設定します。
     * それ以外の場合は、NULLを設定します。
     *
     * @param pstm           PreparedStatementオブジェクト
     * @param parameterIndex 設定するパラメータのインデックス
     * @param value          設定するint値
     * @throws SQLException データベースアクセスエラーが発生した場合
     */
    private void setNullableInt(PreparedStatement pstm, int parameterIndex, int value) throws SQLException {
        if (value > 0) {
            pstm.setInt(parameterIndex, value);
        } else {
            pstm.setNull(parameterIndex, java.sql.Types.INTEGER);
        }
    }
}
