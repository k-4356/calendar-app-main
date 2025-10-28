package com.example.calendar.controller;

import com.example.calendar.service.GroupInviteService; // ← ここを変更
import com.example.calendar.service.NotificationService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;
import java.io.IOException;

/**
 * グループ招待：辞退（Controller）
 * 役割:
 * - セッションの user_id を確認（辞退者=自分）
 * - Service.reject() 実行 → 成功: 204 / 失敗: 403
 *
 * リクエスト:
 * - POST /invite/reject (form: invitationId)
 */

@WebServlet("/invite/reject")
public class GroupInviteRejectServlet extends HttpServlet {
    private final GroupInviteService service = new GroupInviteService();
    private final NotificationService notificationService = new NotificationService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        String me = (session != null) ? (String) session.getAttribute("userId") : null;
        if (me == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        long invitationId = Long.parseLong(req.getParameter("invitationId"));
        boolean ok = service.reject(me, invitationId);
        if (ok) {
            notificationService.markInviteNotificationAsReadByInvitationId((int) invitationId);
            resp.sendRedirect(req.getContextPath() + "/calendarHome");
        } else
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "無効な招待です");
    }
}
