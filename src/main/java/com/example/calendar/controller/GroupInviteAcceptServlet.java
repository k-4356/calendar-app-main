package com.example.calendar.controller;

import com.example.calendar.service.GroupInviteService;
import com.example.calendar.service.NotificationService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;
import java.io.IOException;

/**
 * グループ招待：承認（Controller）
 * 役割:
 * - セッションの user_id を確認（承認者=自分）
 * - Service.accept() 実行 → 成功: 204 / 失敗: 403
 *
 * リクエスト:
 * - POST /invite/accept (form: invitationId)
 */

@WebServlet("/invite/accept")
public class GroupInviteAcceptServlet extends HttpServlet {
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
        boolean ok = service.accept(me, invitationId);
        if (ok) {
            notificationService.markInviteNotificationAsReadByInvitationId((int) invitationId);
            resp.sendRedirect(req.getContextPath() + "/group/list");
        } else
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "無効な招待です");
    }
}
