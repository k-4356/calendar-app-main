// 認証処理

package com.example.calendar.controller;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;
import com.example.calendar.service.PasswordAuthService;

/**
 * 本人確認 (user_idとemailの照合)
 * - GET  : 認証画面の表示
 * - POST : 入力チェック＆DB照合 → OKなら変更画面へ、NGならエラーをつけて戻す
 */
@WebServlet("/password/auth")
public class PasswordAuthServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final PasswordAuthService service = new PasswordAuthService();

    /** 認証入力画面の表示 (GET) */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/passwordAuth.jsp").forward(req, resp);
    }

    /** 認証の実行 (POST) */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        // フォーム項目を取得し、空白を除去
        String userId = trimOrEmpty(req.getParameter("user_id"));
        String email  = trimOrEmpty(req.getParameter("email"));
        
        // Serviceに処理を委譲し、入力チェック&DB照合を実行
        Map<String, String> errors = service.authenticate(userId, email);

        if (!errors.isEmpty()) {
            // エラーあり：エラーメッセージをリクエスト属性に設定、認証画面に戻す
            req.setAttribute("errors", errors);
            req.getRequestDispatcher("/WEB-INF/views/passwordAuth.jsp").forward(req, resp);
            return;
        }

        // 認証成功：ユーザーIDをセッションに保存(次のパスワード変更画面で利用するため)
        HttpSession session = req.getSession(true);
        session.setAttribute("pw_change_user_id", userId);
        resp.sendRedirect(req.getContextPath() + "/password/change");
    }
    
    /** nullチェックとtrimを行うヘルパーメソッド */
    private static String trimOrEmpty(String s) {
        return (s == null) ? "" : s.trim();
    }
}