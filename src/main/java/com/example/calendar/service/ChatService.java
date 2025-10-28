package com.example.calendar.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional; // Optionalクラスのインポートを追加

import com.example.calendar.dao.ChatsDAO;
import com.example.calendar.dao.EventsDAO;
import com.example.calendar.dao.GroupMembersDAO; // GroupMembersDAOをインポート
import com.example.calendar.dao.GroupsDAO;
import com.example.calendar.model.Chat;
import com.example.calendar.model.ChatDTO; // ChatDTOをインポート
import com.example.calendar.model.Event;
import com.example.calendar.model.Notification;

/**
 * チャット関連のビジネスロジックを提供するサービス層クラスです。
 * 主にChatsDAOと連携し、チャットデータの追加や取得を行います。
 */
public class ChatService {
    private static final String NOTIFICATION_TYPE_CHAT = "CHAT";

    // ChatsDAOのインスタンス。データベース操作を担当します。
    private final ChatsDAO chatsDAO;
    // GroupMembersDAOのインスタンス。グループメンバーの取得を担当します。
    private final GroupMembersDAO groupMembersDAO;
    // EventsDAOのインスタンス。イベント情報の取得を担当します。
    private final EventsDAO eventsDAO;
    // GroupsDAOのインスタンス。グループ情報の取得を担当します。
    private final GroupsDAO groupsDAO;
    // スレッドセーフなObjectMapper
    private final NotificationService notificationService;

    /**
     * ChatServiceの新しいインスタンスを初期化します。
     * ChatsDAOのインスタンスを生成し、このサービスがデータベースと対話できるようにします。
     */
    public ChatService() {
        this.chatsDAO = new ChatsDAO();
        this.groupMembersDAO = new GroupMembersDAO(); // GroupMembersDAOを初期化
        this.eventsDAO = new EventsDAO();
        this.groupsDAO = new GroupsDAO();
        this.notificationService = new NotificationService();
    }

    /**
     * 新しいチャットをデータベースに追加します。
     *
     * @param chat 追加するChatオブジェクト。
     * @return チャットが正常に追加された場合はtrue、それ以外の場合はfalse。
     * @throws SQLException データベースアクセスエラーが発生した場合。
     */
    public boolean addChat(Chat chat) throws SQLException {
        return chatsDAO.insertChat(chat);
    }

    /**
     * 指定されたイベントIDに関連するすべてのチャットリストを取得します。
     *
     * @param eventId チャットを取得するイベントのID。
     * @return 指定されたイベントIDに関連するChatオブジェクトのリスト。
     * @throws SQLException データベースアクセスエラーが発生した場合。
     */
    public List<Chat> getChatList(int eventId) {
        try {
            return chatsDAO.findAllChatByEventId(eventId);
        } catch (SQLException e) {
            throw new RuntimeException("チャットリスト取得中にDBエラーが発生しました。", e);
        }
    }

    /**
     * グループチャットの新規メッセージをグループメンバーに通知します。
     *
     * @param eventId 通知対象のイベントID。
     * @param chatDTO 送信するチャットデータ転送オブジェクト。
     */
    public void notifyGroupMembersOfNewMessage(int eventId, ChatDTO chatDTO) {
        List<String> groupMemberUserIds;

        try {
            // イベントIDからグループメンバーのユーザーIDリストを取得
            groupMemberUserIds = groupMembersDAO.findUserIdsByEventId(eventId);
        } catch (SQLException e) {
            System.err.println("グループメンバーの取得中にDBエラーが発生しました (eventId: " + eventId + "): " + e.getMessage());
            // データベースエラーは通知処理の続行を不可能にするため、RuntimeExceptionとして再スロー
            throw new RuntimeException("グループメンバーの取得に失敗しました。", e);
        }

        // 送信者IDを取得
        String senderUserId = chatDTO.getUserId();

        // 各グループメンバーに通知を送信（送信者を除く）
        for (String userId : groupMemberUserIds) {
            if (!userId.equals(senderUserId)) { // 送信者には通知しない
                Notification notification = createNotification(userId, senderUserId, chatDTO);
                notificationService.createAndSendNotification(notification);
            }
        }
    }

    /**
     * 通知オブジェクトを生成します。
     *
     * @param userId       通知を受け取るユーザーのID。
     * @param senderUserId メッセージの送信者ID。
     * @param chatDTO      チャットデータ転送オブジェクト。
     * @return 生成されたNotificationオブジェクト。
     */
    private Notification createNotification(String userId, String senderUserId, ChatDTO chatDTO) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(NOTIFICATION_TYPE_CHAT);
        notification.setEventId(chatDTO.getEventId());
        notification.setSenderUserId(senderUserId);

        try {
            Optional<Event> optionalEvent = eventsDAO.findEventById(chatDTO.getEventId());
            String groupName = "不明なグループ";
            String eventTitle = "不明な予定";

            if (optionalEvent.isPresent()) {
                Event event = optionalEvent.get();
                eventTitle = event.getTitle();
                if (event.getGroupId() != null) {
                    String fetchedGroupName = groupsDAO.findGroupNameByGroupId(event.getGroupId());
                    if (fetchedGroupName != null) {
                        groupName = fetchedGroupName;
                    }
                }
            }

            String notificationMessage = String.format("「%s」（%s）に新しいメッセージがあります", eventTitle, groupName);
            notification.setMessage(notificationMessage);

        } catch (SQLException e) {
            System.err.println("通知メッセージ生成中にDBエラーが発生しました (eventId: " + chatDTO.getEventId() + "): " + e.getMessage());
            notification.setMessage("チャットに新しいメッセージがあります"); // エラー時はデフォルトメッセージ
        }

        return notification;
    }
}
