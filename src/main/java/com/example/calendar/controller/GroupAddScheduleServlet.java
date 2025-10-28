package com.example.calendar.controller;

import com.example.calendar.model.Event;
import com.example.calendar.service.GroupAddScheduleService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * グループ用：予定追加（Controller）
 * 役割：
 * - ログイン／グループ選択のセッション確認
 * - 入力値のパース
 * - Service呼出し → 成功: 一覧へ ／ 失敗: 編集画面へフォワード
 */
@WebServlet("/group/event/add")
public class GroupAddScheduleServlet extends HttpServlet {

    // 日時文字列（例: "2024-05-30T10:30"）をパースするためのフォーマット定義
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final GroupAddScheduleService service = new GroupAddScheduleService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // フォワード
        req.getRequestDispatcher("/WEB-INF/views/groupAddScheduleForm.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        
        // --- セッション確認 ---
        // セッションからユーザーID・グループID取得
        HttpSession session = req.getSession(false);
        String userId   = (session != null) ? (String)  session.getAttribute("userId")  : null;
        Integer groupId = (session != null) ? (Integer) session.getAttribute("groupId") : null;
        // ログインまたはグループ未選択の場合、エラーを返す
        if (userId == null || groupId == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "ログインまたはグループ選択が必要です");
            return;
        }

        // --- パラメータ取得 ---
        // フォームから各種パラメータを取得
        String title       = req.getParameter("title");
        String description = req.getParameter("description");
        String location    = req.getParameter("location");
        String startStr    = req.getParameter("startTime");
        String endStr      = req.getParameter("endTime");
        String colorIdStr  = req.getParameter("colorId"); 
        String prioIdStr   = req.getParameter("priorityId");

        // 開始日時はスキーマ上 NOT NULL。未入力はフォームに戻す
        if (startStr == null || startStr.isBlank()) {
            req.setAttribute("errorMessage", "開始日時は必須です。");
            req.setAttribute("form", req.getParameterMap());
            req.getRequestDispatcher("/WEB-INF/views/groupAddScheduleForm.jsp").forward(req, resp);
            return;
        }

        // --- ColorIDのパースとチェック ---
        // color_idは必須項目(0は未選択扱いとしてエラー)
        int colorId;
        try {
            colorId = Integer.parseInt(colorIdStr);
            if (colorId == 0) throw new NumberFormatException("colorId=0");
        } catch (Exception ex) {
            // エラー時：エラーメッセージと入力値をリクエストに保存してフォームへ戻す
            req.setAttribute("errorMessage", "色を選択してください。");
            req.setAttribute("form", req.getParameterMap());
            req.getRequestDispatcher("/WEB-INF/views/groupAddScheduleForm.jsp").forward(req, resp);
            return;
        }

        // Eventオブジェクト生成とセットアップ
        Event ev = new Event();
        try {
            ev.setUserId(userId);
            ev.setGroupId(groupId);
            ev.setTitle(title);
            ev.setDescription(description);
            ev.setLocation(location);
            ev.setColorId(colorId);

            // 優先度のパースとセット(任意項目)
            if (prioIdStr != null && !prioIdStr.isBlank()) {
                ev.setPriorityId(Integer.parseInt(prioIdStr));
            } else {
                ev.setPriorityId(null);
            }

            // 開始・終了日時の文字列を LocalDateTime にパースしてセット
            ev.setStartTime(parseDT(startStr));
            ev.setEndTime(parseDT(endStr));

        } catch (NumberFormatException | DateTimeParseException ex) {
            // 入力形式エラー：エラーメッセージと入力値をフォームに返す
            req.setAttribute("errorMessage", "入力値の形式に誤りがあります。");
            req.setAttribute("form", req.getParameterMap());
            req.getRequestDispatcher("/WEB-INF/views/groupAddScheduleForm.jsp").forward(req, resp);
            return;
        }

        // --- Service呼び出し（登録処理） --- 
        try {
            // サービス側に登録処理を依頼
            boolean ok = service.register(ev);
            if (ok) {
                // 登録成功時：グループカレンダー画面へリダイレクト
                resp.sendRedirect(req.getContextPath() + "/group/calendarHome?groupId=" + groupId);
            } else {
                // 登録失敗時：エラーとしてフォームへ戻す
                req.setAttribute("errorMessage", "登録に失敗しました。");
                req.getRequestDispatcher("/WEB-INF/views/groupAddScheduleForm.jsp").forward(req, resp);
            }
        } catch (RuntimeException e) {
            // DBエラーなどのシステムエラーが発生した場合
            e.printStackTrace();
            // システムエラー発生時は、ユーザーの入力値を保持したままフォームへ戻し再入力を促す
            req.setAttribute("errorMessage", "システムエラーにより登録できませんでした。");
            req.getRequestDispatcher("/WEB-INF/views/groupAddScheduleForm.jsp").forward(req, resp);
        }
    }

    // 日時文字列を LocalDateTime に変換 (空白なら null を返す)
    private static LocalDateTime parseDT(String s) {
        return (s == null || s.isBlank()) ? null : LocalDateTime.parse(s, F);
    }
}
