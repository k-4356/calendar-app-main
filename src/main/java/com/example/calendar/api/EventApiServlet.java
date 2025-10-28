package com.example.calendar.api;

import java.io.IOException;
import java.util.List;

import com.example.calendar.model.Event;
import com.example.calendar.model.EventDTO;
import com.example.calendar.service.EventService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession; //セッション未実装のためコメントアウト

@WebServlet("/api/events")
public class EventApiServlet extends HttpServlet {

    private static final String CONTENT_TYPE = "application/json; charset=UTF-8";
    private static final String CHARACTER_ENCODING = "UTF-8";
    private static final String ERROR_MSG_RUNTIME = "イベントAPI処理中にランタイムエラーが発生しました。";
    private static final String ERROR_MSG_IO = "データの送受信中にエラーが発生しました。";

    private EventService eventService;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        super.init();
        eventService = new EventService();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // ユーザーIDを取得
            HttpSession session = request.getSession(false);
            String userId = (String) session.getAttribute("userId");

            // エンコードとコンテンツタイプを設定
            response.setContentType(CONTENT_TYPE);
            response.setCharacterEncoding(CHARACTER_ENCODING);

            // 個人とグループのイベントデータを取得
            List<Event> events = eventService.getAllEventsForUser(userId);
            // データ送信用eventDTOに変換
            List<EventDTO> eventDTOs = eventService.convertEventsToDTOs(events, request.getContextPath());

            // jsonファイルを送信
            objectMapper.writeValue(response.getOutputStream(), eventDTOs);

        } catch (RuntimeException e) {
            // サービス層からのランタイム例外をキャッチ
            System.err.println("=== サーブレットエラー ===");
            System.err.println("処理: " + ERROR_MSG_RUNTIME);
            System.err.println("詳細: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=====================");
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, ERROR_MSG_RUNTIME);
        } catch (IOException e) {
            // IO例外をキャッチ
            System.err.println("=== サーブレットエラー ===");
            System.err.println("処理: イベントAPI処理中にIOエラーが発生しました。");
            System.err.println("詳細: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=====================");
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, ERROR_MSG_IO);
        }
    }
}
