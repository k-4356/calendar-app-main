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

/**
 * グループイベントAPIサーブレット
 * /api/group/* へのGETリクエストを処理し、指定されたグループIDのイベントリストをJSON形式で返します。
 */
@WebServlet("/api/group/*")
public class GroupEventApiServlet extends HttpServlet {

    // レスポンスのContent-Typeヘッダー
    private static final String CONTENT_TYPE = "application/json; charset=UTF-8";
    // レスポンスの文字エンコーディング
    private static final String CHARACTER_ENCODING = "UTF-8";
    // グループIDが指定されていない場合のエラーメッセージ
    private static final String ERROR_MSG_MISSING_GROUP_ID = "グループIDが指定されていません。";
    // グループIDの形式が不正な場合のエラーメッセージ
    private static final String ERROR_MSG_INVALID_GROUP_ID = "不正なグループID形式です。";
    private static final String ERROR_MSG_RUNTIME = "グループイベントAPI処理中にランタイムエラーが発生しました。";
    private static final String ERROR_MSG_IO = "データの送受信中にエラーが発生しました。";

    // JSON変換のためのObjectMapperインスタンス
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

    /**
     * GETリクエストを処理します。
     * 指定されたグループIDに基づいてイベント情報を取得し、JSON形式でクライアントに返します。
     *
     * @param request  HttpServletRequestオブジェクト
     * @param response HttpServletResponseオブジェクト
     * @throws ServletException サーブレット関連のエラーが発生した場合
     * @throws IOException      入出力エラーが発生した場合
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // リクエストパラメータからグループIDを取得
            String groupIdStr = request.getParameter("groupId");

            // グループIDのバリデーション
            if (groupIdStr == null || groupIdStr.isEmpty()) {
                // グループIDが指定されていない場合は400 Bad Requestエラーを返す
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, ERROR_MSG_MISSING_GROUP_ID);
                return;
            }

            int groupId;
            try {
                // グループIDを整数に変換
                groupId = Integer.parseInt(groupIdStr);
            } catch (NumberFormatException e) {
                // グループIDが数値形式でない場合は400 Bad Requestエラーを返す
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, ERROR_MSG_INVALID_GROUP_ID);
                return;
            }

            // レスポンスのエンコードとコンテンツタイプを設定
            response.setContentType(CONTENT_TYPE);
            response.setCharacterEncoding(CHARACTER_ENCODING);

            // EventServiceを使用してグループイベントリストを取得
            List<Event> events = eventService.getGroupEventList(groupId);

            List<EventDTO> eventDTOs = eventService.convertEventsToDTOs(events, request.getContextPath());

            // EventDTOリストをJSON形式でクライアントに送信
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
            System.err.println("処理: グループイベントAPI処理中にIOエラーが発生しました。");
            System.err.println("詳細: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=====================");
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, ERROR_MSG_IO);
        }
    }

}
