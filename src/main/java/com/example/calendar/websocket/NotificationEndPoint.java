package com.example.calendar.websocket;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

@ServerEndpoint("/notify/{userId}")
public class NotificationEndPoint {

    // userIdとSessionをマッピングするConcurrentHashMapを使用
    private static final Map<String, Session> sessions = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") String userId) {
        // 接続開始
        sessions.put(userId, session);
        // System.out.println("通知接続開始: userId=" + userId + ", sessionId=" +
        // session.getId());
    }

    @OnClose
    public void onClose(Session session, @PathParam("userId") String userId) {
        sessions.remove(userId);
        // System.out.println("通知接続終了: userId=" + userId + ", sessionId=" +
        // session.getId());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        // System.out.println("通知受信: sessionId=" + session.getId() + ", message=" +
        // message);
    }

    @OnError
    public void onError(Session session, @PathParam("userId") String userId, Throwable throwable) {
        System.err.println("通知エラー: userId=" + userId + ", sessionId=" +
                session.getId() + ", エラー: " + throwable.getMessage());
        throwable.printStackTrace(); // エラーの詳細を出力
    }

    /**
     * 全ての接続中のユーザーに通知を送信します。
     * 
     * @param notificationString 送信する通知メッセージ
     */
    public static void sendNotification(String notificationString) {
        sessions.forEach((userId, session) -> {
            try {
                if (session.isOpen()) {
                    session.getBasicRemote().sendText(notificationString);
                }
            } catch (IOException e) {
                System.err.println("通知の送信中にエラーが発生しました (userId: " + userId + ", sessionId: " + session.getId() + "): "
                        + e.getMessage());
            }
        });
    }

    /**
     * 特定のユーザーに通知を送信します。
     * 
     * @param userId             通知を送信するユーザーのID
     * @param notificationString 送信する通知メッセージ
     */
    public static void sendNotificationToUser(String userId, String notificationString) {
        Session session = sessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(notificationString);
                // System.out.println("通知を送信しました userId: " + userId);
            } catch (IOException e) {
                System.err.println("特定のユーザーへの通知送信中にエラーが発生しました (userId: " + userId + ", sessionId: " + session.getId()
                        + "): " + e.getMessage());
            }
        } else {
            // System.out.println("ユーザーID " + userId + " のセッションが見つからないか、開いていません。");
        }
    }
}
