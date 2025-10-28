package com.example.calendar.controller;

import com.example.calendar.service.GroupDeleteScheduleService;
import com.example.calendar.service.GroupDeleteScheduleService.ScheduleServiceException;
import com.example.calendar.service.GroupDeleteScheduleService.ForbiddenException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * グループ用：予定削除（Controller）
 * 役割：
 *  - 文字化け対策
 *  - セッションから user_id / group_id を取得（未ログイン・未選択は 401）
 *  - リクエストから eventId を取得し、形式と値を厳格にチェック
 *  - Service を呼び出して削除実行（groupId も渡して整合チェックするように変更）
 *  - 成功：グループカレンダーに PRG（リダイレクト）
 *  - 失敗：適切なエラー応答 or 画面戻し
 */
@WebServlet("/group/event/delete")
public class GroupDeleteScheduleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final GroupDeleteScheduleService deleteService = new GroupDeleteScheduleService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // エラー画面へのパスを設定
        final String ERROR_HANDLER = "/errorHandler";

        // --- セッション確認：ログイン & グループ選択が前提 ---
        HttpSession session = request.getSession(false);
        String  userId  = (session != null) ? (String)  session.getAttribute("userId")  : null;
        Integer groupId = (session != null) ? (Integer) session.getAttribute("groupId") : null;
        if (userId == null || groupId == null) {
            // セッションが無い/必須属性が無い場合
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "ログインまたはグループ選択が必要です");
            return;
        }

        // --- リクエストパラメータから eventId を取得 ---
        String eventIdStr = request.getParameter("eventId");
        int eventId;

        // パラメータの存在チェック
        if (eventIdStr == null || eventIdStr.isEmpty()) {
            request.setAttribute("errorTitle", "リクエストエラー");
            request.setAttribute("errorMessage", "eventIdが指定されていません。");
            request.getRequestDispatcher(ERROR_HANDLER).forward(request, response);
            return;
        }

        // 文字列を整数に変換（形式チェック）
        try {
            eventId = Integer.parseInt(eventIdStr);
            if (eventId <= 0) {
                // 0 や負数は不正（DBのPKに存在しないため）
                request.setAttribute("errorTitle", "リクエストエラー");
                request.setAttribute("errorMessage", "無効なeventIdです。正の数値で指定してください。");
                request.getRequestDispatcher(ERROR_HANDLER).forward(request, response);
                return;
            }
        } catch (NumberFormatException e) {
            // 数値に変換できない場合
            request.setAttribute("errorTitle", "リクエストエラー");
            request.setAttribute("errorMessage", "無効なeventIdです。数値で指定してください。");
            request.getRequestDispatcher(ERROR_HANDLER).forward(request, response);
            return;
        }

        // --- Service呼び出し（削除処理） ---
        try {
            boolean deleted = deleteService.deleteEventById(eventId, groupId);

            if (deleted) {
                // --- 正常：PRG(Post-Redirect-Get)
                //     → 二重送信防止のため、一覧（グループカレンダー）へリダイレクト
                response.sendRedirect(request.getContextPath() + "/group/calendarHome?groupId=" + groupId);
            } else {
                // 対象レコードが見つからない（削除件数0）→ 404
                request.setAttribute("errorTitle", "削除エラー");
                request.setAttribute("errorMessage", "削除対象の予定IDが見つかりませんでした。ID: " + eventId + "。");
                request.getRequestDispatcher(ERROR_HANDLER).forward(request, response);
                return;
            }

        } catch (ForbiddenException e) {
            // 認可/整合エラー（そのグループのイベントではない 等）
            request.setAttribute("errorTitle", "操作不許可");
            request.setAttribute("errorMessage", "削除操作が許可されていません：" + e.getMessage());
            request.getRequestDispatcher(ERROR_HANDLER).forward(request, response);
            return;
        } catch (ScheduleServiceException e) {
            // --- 例外系：DB/Service層の致命的なエラー
            request.setAttribute("errorTitle", "システムエラー");
            request.setAttribute("errorMessage", "予定の削除中にシステムエラーが発生しました。時間をおいて再度お試しください。");
            request.getRequestDispatcher(ERROR_HANDLER).forward(request, response);
        }
    }
}
