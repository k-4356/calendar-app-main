package com.example.calendar.controller;

import com.example.calendar.service.GroupInviteService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

/**
 * グループ用：招待作成（Controller）
 * 役割：
 * - セッションの user_id（招待者）/ group_id を確認（未ログイン・未選択は401/400）
 * - GET: user_id 完全一致で候補を検索（未所属のみ）→ JSP に渡す
 * - POST: 送信ボタンから招待を作成 → 成功は再表示、エラーはJSPでメッセージ表示
 * - 例外はBAD_REQUEST/UNAUTHORIZED/INTERNAL_SERVER_ERRORへ適切にマッピング
 */

@WebServlet("/group/invite")
public class GroupInviteServlet extends HttpServlet {

    private final GroupInviteService service = new GroupInviteService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // セッションから group_id, user_id を使用
        HttpSession session = req.getSession(false);
        String inviterUserId = (session != null) ? (String) session.getAttribute("userId") : null;
        Integer groupId = (session != null) ? (Integer) session.getAttribute("groupId") : null;

        if (inviterUserId == null || groupId == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // 検索（完全一致）
        String q = req.getParameter("userId"); // 検索ボックスの name="userId"
        if (q != null && !q.isBlank()) {
            List<String> candidates = service.searchByUserIdNotInGroup(groupId, q.trim());
            req.setAttribute("candidates", candidates);
        }
        req.getRequestDispatcher("/WEB-INF/views/groupInvite.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        String inviterUserId = (session != null) ? (String) session.getAttribute("userId") : null;
        Integer groupId = (session != null) ? (Integer) session.getAttribute("groupId") : null;

        if (inviterUserId == null || groupId == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String invitedUserId = req.getParameter("user_id");
        try {
            service.invite(inviterUserId, groupId, invitedUserId);
            // 成功時は元の画面へ
            resp.sendRedirect(req.getContextPath() + "/group/invite");
        } catch (IllegalStateException e) {
            // 既メンバー / 重複招待など
            req.setAttribute("error", e.getMessage());
            doGet(req, resp);
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
