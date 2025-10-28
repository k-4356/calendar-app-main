package com.example.calendar.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.example.calendar.model.User;
import com.example.calendar.service.LoginService;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    // LoginService.java をインスタンス化
    private final LoginService loginService = new LoginService();

    // ログイン画面の表示
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    // ログイン認証処理
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        List<String> errors = new ArrayList<>();

        // データ受け取り
        String userId = request.getParameter("userId");
        String plainPassword = request.getParameter("plainPassword");

        // ユーザーIDとパスワードが空でないかチェック
        if (userId == null || userId.isEmpty() || plainPassword == null || plainPassword.isEmpty()) {
            errors.add("ユーザーIDとパスワードを入力してください。");
            request.setAttribute("userId", userId);
            request.setAttribute("errors", errors);
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        // サービス呼び出し
        try {
            User authenticatedUser = loginService.authenticate(userId, plainPassword);

            if (authenticatedUser != null) {
                // 成功
                HttpSession session = request.getSession();
                session.setAttribute("userId", userId);
                response.sendRedirect(request.getContextPath() + "/calendarHome"); /* 予定表示用に変更する際はパスを変更 */
            } else {
                // 認証失敗
                errors.add("ユーザーIDかパスワードが間違っています。");
                request.setAttribute("errors", errors);
                request.setAttribute("userId", userId);
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            }
        } catch (RuntimeException e) {
            // システムエラー
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "システムエラーが発生しました。時間を置いて再度お試しください。");
            return;
        }
    }
}
