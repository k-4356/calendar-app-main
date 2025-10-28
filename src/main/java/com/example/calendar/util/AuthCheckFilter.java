package com.example.calendar.util;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
public class AuthCheckFilter implements Filter {

    // フィルタリングを行うメソッド
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // HTTP固有の処理（セッションなど）のために型変換
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // ログイン状態の確認
        HttpSession session = httpRequest.getSession(false);
        boolean loggedIn = (session != null && session.getAttribute("userId") != null);

        // 開発時用にログインチェックを無効化
        // TODO: ログイン機能実装後削除 ----------
        if (session == null) { // セッションがまだ存在しない場合は作成
            session = httpRequest.getSession(true);
        }

        // リクエストパラメータからdevUserIdを取得
        String devUserIdParam = httpRequest.getParameter("devUserId");
        if (devUserIdParam != null && !devUserIdParam.isEmpty()) {
            session.setAttribute("userId", devUserIdParam); // 指定されたユーザーID(String)を設定
        }
        loggedIn = true;
        // TODO: ------ 削除ここまで

        if (loggedIn) {
            // ログイン済み：次の処理へ進める
            chain.doFilter(request, response);
        } else {
            // 未ログイン：ログインページへ強制リダイレクト
            String loginPage = httpRequest.getContextPath() + "/login";
            httpResponse.sendRedirect(loginPage);
        }
    }
}
