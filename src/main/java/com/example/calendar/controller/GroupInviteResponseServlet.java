package com.example.calendar.controller;

import java.io.IOException;

import com.example.calendar.model.GroupInvitation;
import com.example.calendar.service.GroupInviteResponseService;
import com.example.calendar.service.NotificationService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/group/invite/response")
public class GroupInviteResponseServlet extends HttpServlet {

    private final GroupInviteResponseService groupInviteResponseService = new GroupInviteResponseService();
    private final NotificationService notificationService = new NotificationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int invitationId;
        try {
            invitationId = Integer.parseInt(request.getParameter("invitationId"));
            if (invitationId <= 0) {
                throw new NumberFormatException("招待IDは正の整数である必要があります。");
            }
        } catch (NumberFormatException e) {
            request.setAttribute("errorMessage", "URLが不正です。招待IDが指定されていないか、無効な値です。");
            request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
            return; // エラーページへフォワード後は処理を終了
        }

        // インスタンスを取得
        GroupInvitation groupInvitation = groupInviteResponseService.getGroupInvitation(invitationId);

        // 有効期限を確認
        if (groupInviteResponseService.isInvitationExpired(groupInvitation)) {
            request.setAttribute("expiresMessage", "招待の期限が切れています");

            // 通知を既読に変更
            notificationService.markInviteNotificationAsReadByInvitationId(invitationId);

            request.getRequestDispatcher("/WEB-INF/views/groupInviteResponse.jsp").forward(request, response);
            return; // 期限切れページへフォワード後は処理を終了
        }

        // リクエストスコープにセット
        request.setAttribute("groupInvitation", groupInvitation);
        // 招待返信ページへフォワード
        request.getRequestDispatcher("/WEB-INF/views/groupInviteResponse.jsp").forward(request, response);

    }
}
