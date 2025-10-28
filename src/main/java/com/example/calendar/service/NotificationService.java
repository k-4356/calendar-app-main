package com.example.calendar.service;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.example.calendar.dao.EventsDAO;
import com.example.calendar.dao.NotificationsDAO;
import com.example.calendar.model.Event;
import com.example.calendar.model.Notification;
import com.example.calendar.model.NotificationDTO;
import com.example.calendar.websocket.NotificationEndPoint;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * 通知関連のビジネスロジックを提供するサービスです。
 * 通知の作成、保存、送信を担当します。
 */
public class NotificationService {
    // 通知データアクセスオブジェクト
    private final NotificationsDAO notificationsDAO;
    private final EventsDAO eventsDAO; // EventsDAOを追加
    // JSONオブジェクトマッパー。JavaTimeModuleを登録して日付/時刻APIをサポート
    private static final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");

    /**
     * NotificationServiceの新しいインスタンスを初期化します。
     * NotificationsDAOのインスタンスを内部で生成します。
     */
    public NotificationService() {
        this.notificationsDAO = new NotificationsDAO();
        this.eventsDAO = new EventsDAO(); // EventsDAOを初期化
    }

    /**
     * 通知を作成し、データベースに保存し、指定されたユーザーにWebSocket経由で送信します。
     *
     * @param notification 送信する通知オブジェクト
     * @throws RuntimeException 通知の保存またはJSON変換に失敗した場合
     */
    public void createAndSendNotification(Notification notification) {
        try {
            // 通知をデータベースに保存
            Notification savedNotification = notificationsDAO.saveNotification(notification);
            // NotificationをNotificationDTOに変換
            NotificationDTO notificationDTO = convertToDto(savedNotification);
            // 通知オブジェクトをJSON文字列に変換
            String notificationJsonString = objectMapper.writeValueAsString(notificationDTO);
            // WebSocket経由でユーザーに通知を送信
            NotificationEndPoint.sendNotificationToUser(savedNotification.getUserId(), notificationJsonString);
        } catch (SQLException e) {
            // SQL例外が発生した場合、エラーメッセージを出力し、RuntimeExceptionとして再スロー
            System.err.println("通知の保存処理中にデータベースエラーが発生しました (通知タイプ: " + notification.getType() + ", ユーザーID: " + notification.getUserId() + ")。エラーコード: "
                    + e.getErrorCode() + ", 詳細: " + e.getMessage());
            throw new RuntimeException("通知の保存処理中にデータベースエラーが発生しました", e);
        } catch (IOException e) {
            // JSON変換中にIO例外が発生した場合、エラーメッセージを出力し、RuntimeExceptionとして再スロー
            System.err.println("通知オブジェクトのJSON変換中にエラーが発生しました。詳細: " + e.getMessage());
            // JSON変換エラーは通知メッセージの生成に失敗するため、RuntimeExceptionとして再スロー
            throw new RuntimeException("通知メッセージの生成に失敗しました。", e);
        }
    }

    /**
     * 指定されたユーザーIDの通知リストを取得します。
     *
     * @param userId 通知を取得するユーザーのID
     * @return 指定されたユーザーIDに関連するNotificationDTOオブジェクトのリスト
     * @throws RuntimeException データベースアクセスエラーが発生した場合
     */
    public List<NotificationDTO> getNotificationsByUserId(String userId) {
        try {
            List<Notification> notifications = notificationsDAO.findNotificationsByUserId(userId);
            return notifications.stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
        } catch (SQLException e) {
            System.err.println("ユーザーIDによる通知リスト取得中にデータベースエラーが発生しました。詳細: " + e.getMessage());
            throw new RuntimeException("通知リストの取得に失敗しました。", e);
        }
    }

    /**
     * 指定されたユーザーIDの未読通知リストを取得します。
     *
     * @param userId 未読通知を取得するユーザーのID
     * @return 指定されたユーザーIDに関連する未読NotificationDTOオブジェクトのリスト
     * @throws RuntimeException データベースアクセスエラーが発生した場合
     */
    public List<NotificationDTO> getUnreadNotificationsByUserId(String userId) {
        try {
            List<Notification> notifications = notificationsDAO.findUnreadNotificationsByUserId(userId);
            return notifications.stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
        } catch (SQLException e) {
            System.err.println("ユーザーIDによる未読通知リスト取得中にデータベースエラーが発生しました。詳細: " + e.getMessage());
            throw new RuntimeException("未読通知リストの取得に失敗しました。", e);
        }
    }

    /**
     * 指定された通知IDの通知を既読としてマークします。
     *
     * @param notificationId 既読にする通知のID
     * @return 更新が成功した場合はtrue、それ以外の場合はfalse
     * @throws RuntimeException データベースアクセスエラーが発生した場合
     */
    public boolean markNotificationAsRead(int notificationId) {
        try {
            return notificationsDAO.markNotificationAsRead(notificationId);
        } catch (SQLException e) {
            System.err.println("通知を既読に更新中にデータベースエラーが発生しました。詳細: " + e.getMessage());
            throw new RuntimeException("通知の既読更新に失敗しました。", e);
        }
    }

    /**
     * 指定されたユーザーIDとイベントIDに関連するチャット通知をすべて既読としてマークします。
     *
     * @param userId  通知のユーザーID
     * @param eventId 関連するイベントのID
     * @return 更新された通知の数
     * @throws RuntimeException データベースアクセスエラーが発生した場合
     */
    public int markChatNotificationsAsReadByEventId(String userId, int eventId) {
        try {
            return notificationsDAO.markChatNotificationsAsReadByEventId(userId, eventId);
        } catch (SQLException e) {
            System.err.println("チャット通知を既読に更新中にデータベースエラーが発生しました (イベントID)。詳細: " + e.getMessage());
            throw new RuntimeException("チャット通知の既読更新に失敗しました。", e);
        }
    }

    /**
     * 指定された招待IDに関連するグループ招待通知を既読としてマークします。
     *
     * @param invitationId 既読にするグループ招待のID
     * @throws RuntimeException データベースアクセスエラーが発生した場合
     */
    public void markInviteNotificationAsReadByInvitationId(int invitationId) {
        try {
            // 招待IDから通知を既読に変更
            notificationsDAO.markInviteNotificationAsReadByInvitationId(invitationId);

        } catch (SQLException e) {
            // エラーメッセージを修正し、より具体的な情報を含める
            System.err.println("グループ招待通知を既読に更新中にデータベースエラーが発生しました (招待ID: " + invitationId + ")。詳細: " + e.getMessage());
            throw new RuntimeException("グループ招待通知の既読更新に失敗しました。", e);
        }
    }
    /**
     * NotificationオブジェクトをNotificationDTOに変換します。
     *
     * @param notification 変換するNotificationオブジェクト
     * @return 変換されたNotificationDTOオブジェクト
     */
    private NotificationDTO convertToDto(Notification notification) {
        String createdAtStr = notification.getCreatedAt() != null ? notification.getCreatedAt().format(formatter)
                : null;
        String url = generateNotificationUrl(notification);
        return new NotificationDTO(
                notification.getId(),
                notification.getUserId(),
                notification.getMessage(),
                createdAtStr,
                url);
    }

    /**
     * 通知タイプに基づいてURLを生成します。
     *
     * @param notification URLを生成するためのNotificationオブジェクト
     * @return 生成されたURL。通知タイプがCHATでイベントIDが有効な場合はグループイベント詳細URL、
     *         GROUP_INVITEで招待IDが有効な場合はグループ招待応答URL、
     *         それ以外の場合はカレンダーホームURL。
     */
    private String generateNotificationUrl(Notification notification) {
        // チャット通知の場合、イベントIDが有効であればグループイベント詳細URLを生成
        if ("CHAT".equals(notification.getType()) && notification.getEventId() > 0) {
            try {
                Optional<Event> eventOpt = eventsDAO.findEventById(notification.getEventId());
                if (eventOpt.isPresent() && eventOpt.get().getGroupId() != null) {
                    int groupId = eventOpt.get().getGroupId();
                    // GroupScheduleDetailServletに対応するURL
                    return "/group/event/detail?eventId=" + notification.getEventId() + "&groupId=" + groupId;
                }
            } catch (SQLException e) {
                System.err.println("イベントIDからグループIDの取得中にデータベースエラーが発生しました: " + e.getMessage());
                throw new RuntimeException("通知メッセージの生成に失敗しました。", e);

            }
        } else if ("GROUP_INVITE".equals(notification.getType()) && notification.getGroupInvitationId() > 0) {
            // グループ招待通知の場合、招待IDが有効であればグループ招待応答URLを生成
            return "/group/invite/response?invitationId=" + notification.getGroupInvitationId();
        }
        // その他の通知タイプはURL未定のため、トップページ
        return "/calendarHome";
    }
}
