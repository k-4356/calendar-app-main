package com.example.calendar.util;

import java.io.IOException;
import java.util.List;

import com.example.calendar.model.NotificationDTO;
import com.example.calendar.service.NotificationService;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@WebFilter(urlPatterns = {
        // ログイン後のユーザー機能すべてをカバー
        "/calendarHome",
        "/event/*",
        "/group",
        "/group/*",
        "/notification",
        "/api/*"
})
public class NotificationFilter implements Filter {

    private NotificationService notificationService;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        notificationService = new NotificationService();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // セッション処理のため型変換
        HttpServletRequest httpRequest = (HttpServletRequest) request;

        // userIdをsessionから取得
        HttpSession session = httpRequest.getSession(false);
        String userId = null;
        if (session != null) {
            userId = (String) session.getAttribute("userId");
        }

        // userIdが存在する場合のみ通知を取得
        if (userId != null) {
            try {
                List<NotificationDTO> notifications = notificationService.getUnreadNotificationsByUserId(userId);
                request.setAttribute("notifications", notifications);
            } catch (RuntimeException e) {
                System.err.println("通知の取得中にエラーが発生しました: " + e.getMessage());
                request.setAttribute("notifyError", "通知の取得に失敗しました");
            }
        }

        chain.doFilter(request, response);
    }

}
