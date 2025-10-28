package com.example.calendar.controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.example.calendar.service.DeleteScheduleService;

// Service層で定義したカスタム例外をインポート (Serviceクラス内の内部クラスの場合)
import com.example.calendar.service.DeleteScheduleService.ScheduleServiceException; 

@WebServlet("/event/delete/*")
public class DeleteScheduleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    // Serviceインスタンスを保持
    private final DeleteScheduleService deleteScheduleService = new DeleteScheduleService();
    
    // POSTメソッドでのリクエストを処理
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // リクエストパラメータからeventIdを取得
        String eventIdStr = request.getParameter("eventId");
        int eventId;

        //パラメータの存在チェック
        if (eventIdStr == null || eventIdStr.isEmpty()) {
             response.sendError(HttpServletResponse.SC_BAD_REQUEST, "eventIdが指定されていません。");
             return;
        }

        //文字列を整数に変換（形式チェック）
        try {
            eventId = Integer.parseInt(eventIdStr);
        } catch (NumberFormatException e) {
            // eventIdが数値でない場合はエラーを返す
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "無効なeventIdです。数値で指定してください。");
            return;
        }
        
        //  Service層を呼び出して削除処理を実行（例外処理を含む）
        try {
            boolean deleted = deleteScheduleService.deleteEventById(eventId);

            if (deleted) {
                // 削除成功 → カレンダーのホーム画面（/calendarHome）にリダイレクト
                response.sendRedirect(request.getContextPath() + "/calendarHome"); 
            } else {
                // 削除対象のイベントが見つからなかった場合（ID不正など）
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "削除対象の予定IDが見つかりませんでした。ID: " + eventId);
            }
            
        } catch (ScheduleServiceException e) {
            // DBエラーなどのService層からスローされた致命的なエラー
            // ログに記録し、500エラーとして再スロー
            // logger.log(Level.SEVERE, "予定削除中にDBエラー", e);
            throw new ServletException("予定の削除中にDB接続エラーが発生しました。", e);
        }
    }
}