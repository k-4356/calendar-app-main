package com.example.calendar.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.calendar.model.Chat;
import com.example.calendar.util.DatabaseUtil;

/**
 * チャットデータへのデータベースアクセスを提供するDAOクラスです。
 * 主にチャットメッセージの挿入とイベントIDによる検索機能を提供します。
 */
public class ChatsDAO {

    /**
     * 新しいチャットメッセージをデータベースに挿入します。
     *
     * @param chat 挿入するChatオブジェクト
     * @return 挿入が成功した場合はtrue、それ以外の場合はfalse
     * @throws SQLException データベースアクセスエラーが発生した場合
     */
    public boolean insertChat(Chat chat) throws SQLException {
        // 新しいチャットメッセージを挿入するSQLクエリ
        String sql = "INSERT INTO chats(event_id, user_id, message_text, sent_at) VALUES (? , ? , ? , ? );";

        // データベース接続とプリペアドステートメントをtry-with-resourcesで自動的に閉じます
        try (Connection connection = DatabaseUtil.getConnection();
                PreparedStatement pstm = connection.prepareStatement(sql)) {

            // プリペアドステートメントのプレースホルダに値を設定
            pstm.setInt(1, chat.getEventId()); // イベントID
            pstm.setString(2, chat.getUserId()); // ユーザーID
            pstm.setString(3, chat.getMessageText());// メッセージ本文
            pstm.setTimestamp(4, Timestamp.valueOf(chat.getSentAt())); // 送信日時

            // SQLクエリを実行し、影響を受けた行数を取得
            int rows = pstm.executeUpdate();
            // 1行が挿入された場合のみ成功とみなします
            return rows == 1;
        } catch (SQLException e) {
            // SQLエラーが発生した場合、ログに記録し、例外を再スローします
            DatabaseUtil.logSQLError("ChatsDao insertChat", e);
            throw e;
        }
    }

    /**
     * 指定されたイベントIDに関連するすべてのチャットメッセージを検索します。
     * メッセージは送信日時が古い順にソートされます。
     *
     * @param eventId 検索するイベントのID
     * @return 指定されたイベントIDに関連するChatオブジェクトのリスト。チャットが見つからない場合は空のリストを返します。
     * @throws SQLException データベースアクセスエラーが発生した場合
     */
    public List<Chat> findAllChatByEventId(int eventId) throws SQLException {
        // 指定されたイベントIDのチャットメッセージを送信日時順に取得するSQLクエリ
        String sql = "SELECT * FROM chats WHERE event_id = ? ORDER BY sent_at ASC;";

        // 取得したチャットメッセージを格納するリスト
        List<Chat> chats = new ArrayList<>();

        // データベース接続とプリペアドステートメントをtry-with-resourcesで自動的に閉じます
        try (Connection connection = DatabaseUtil.getConnection();
                PreparedStatement pstm = connection.prepareStatement(sql)) {

            // プリペアドステートメントのプレースホルダにイベントIDを設定
            pstm.setInt(1, eventId);

            // SQLクエリを実行し、結果セットを取得
            try (ResultSet rs = pstm.executeQuery()) {
                // 結果セットの各行をChatオブジェクトにマッピング
                while (rs.next()) {
                    int messageId = rs.getInt("message_id"); // メッセージID
                    String userId = rs.getString("user_id"); // ユーザーID
                    String messageText = rs.getString("message_text"); // メッセージ本文
                    LocalDateTime sentAt = rs.getTimestamp("sent_at").toLocalDateTime(); // 送信日時

                    // Chatオブジェクトを生成し、リストに追加
                    Chat chat = new Chat(messageId, eventId, userId, messageText, sentAt);
                    chats.add(chat);
                }
            }
            // 取得したチャットメッセージのリストを返します
            return chats;

        } catch (SQLException e) {
            // SQLエラーが発生した場合、ログに記録し、例外を再スローします
            DatabaseUtil.logSQLError("ChatsDao findAllChatByEventId", e);
            throw e;
        }
    }
}
