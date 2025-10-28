package com.example.calendar.websocket;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.example.calendar.model.Chat;
import com.example.calendar.model.ChatDTO;
import com.example.calendar.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

/**
 * WebSocketチャットエンドポイント。
 * クライアントからのメッセージを受信し、同じeventIdグループ内のクライアントへブロードキャスト。
 */
@ServerEndpoint("/chat/{eventId}/{userId}")
public class ChatEndpoint {

    // eventIdごとのセッションを保持
    private static final Map<Integer, Set<Session>> groupSessions = new ConcurrentHashMap<>();

    // スレッドセーフなObjectMapper
    private static final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    // ChatServiceは使い回す（DB接続効率向上）
    private static final ChatService chatService = new ChatService();

    /**
     * 接続確立時
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("eventId") int eventId, @PathParam("userId") String userId) {
        // System.out.printf("接続開始: eventId=%d, userId=%s, sessionId=%s%n", eventId,
        // userId, session.getId());

        groupSessions.computeIfAbsent(eventId, k -> ConcurrentHashMap.newKeySet()).add(session);
        session.setMaxIdleTimeout(10 * 60 * 1000); // 10分で切断
        // System.out.printf("現在のセッション数: %d%n", groupSessions.get(eventId).size());
    }

    /**
     * メッセージ受信時
     */
    @OnMessage
    public void onMessage(String message, Session session,
            @PathParam("eventId") int eventId,
            @PathParam("userId") String userId) {
        // System.out.printf("受信: eventId=%d, userId=%s, message=%s%n", eventId, userId,
        // message);

        try {
            // JSON → Chatオブジェクトに直接マッピング
            Chat chat = objectMapper.readValue(message, Chat.class);

            // @PathParamから取得したeventIdで上書き
            chat.setEventId(eventId);
            // @PathParamから取得したuserIdで上書き
            chat.setUserId(userId);

            // サーバー側で日時を設定
            chat.setSentAt(LocalDateTime.now());

            // DB保存
            chatService.addChat(chat);
            // System.out.println("チャット保存成功: " + chat.getMessageText());

            // ChatDTOに変換
            ChatDTO chatDTO = new ChatDTO(chat);

            // 同じイベントIDのセッションにブロードキャスト
            broadcast(eventId, chatDTO);

            // 同じイベントIDのグループメンバーに通知を送信
            chatService.notifyGroupMembersOfNewMessage(eventId, chatDTO);

        } catch (SQLException e) {
            sendError(session, "メッセージの保存に失敗しました。再度お試しください。", e);
        } catch (IOException e) {
            sendError(session, "受信データの形式が不正です。", e);
        } catch (Exception e) {
            sendError(session, "サーバー内部でエラーが発生しました。", e);
        }
    }

    /**
     * 接続切断時
     */
    @OnClose
    public void onClose(Session session, @PathParam("eventId") int eventId, @PathParam("userId") String userId) {
        // System.out.printf("接続終了: eventId=%d, userId=%s, sessionId=%s%n", eventId,
        // userId, session.getId());

        Set<Session> sessions = groupSessions.get(eventId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                groupSessions.remove(eventId);
                // System.out.println("全セッション終了: eventId=" + eventId);
            }
        }
    }

    /**
     * 指定グループにChatDTOをブロードキャスト
     */
    private void broadcast(int eventId, ChatDTO chatDTO) {
        Set<Session> sessions = groupSessions.get(eventId);
        if (sessions == null || sessions.isEmpty())
            return;

        try {
            String jsonMessage = objectMapper.writeValueAsString(chatDTO);

            sessions.forEach(s -> s.getAsyncRemote().sendText(jsonMessage, result -> {
                if (result.getException() != null) {
                    System.err.println("送信失敗: " + result.getException().getMessage());
                    sessions.remove(s); // クリーンアップ（異常切断対応）
                }
            }));

        } catch (IOException e) {
            System.err.println("ブロードキャスト変換失敗: " + e.getMessage());
        }
    }

    /**
     * エラー送信共通処理
     */
    private void sendError(Session session, String message, Exception e) {
        System.err.printf("エラー: %s | 詳細: %s%n", message, e.getMessage());
        e.printStackTrace();
        session.getAsyncRemote().sendText(String.format("{\"type\":\"error\",\"message\":\"%s\"}", message));
    }
}
