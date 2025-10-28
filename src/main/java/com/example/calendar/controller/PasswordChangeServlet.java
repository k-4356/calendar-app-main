// 新しいパスワードの入力と更新を行うサーブレット
package com.example.calendar.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

import com.example.calendar.service.PasswordChangeService;

/**
 * 新しいパスワードの入力・保存
 * - GET  : 新しいパスワード入力画面の表示（セッションに本人確認済みの user_id が必要）
 * - POST : 入力検証 → OKならDB更新・完了画面へ、NGならエラーを付けて戻す
 */
@WebServlet("/password/change")
public class PasswordChangeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // 変更フェーズの業務ロジック
    private final PasswordChangeService service = new PasswordChangeService();

    /** 入力画面表示 */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // セッションから本人確認済みユーザーIDを取得
        HttpSession session = req.getSession(false);
        String userId = (session == null) ? null : (String) session.getAttribute("pw_change_user_id");

        if (userId == null) {
            // 直接アクセスやセッション切れ → 認証画面へリダイレクト
            resp.sendRedirect(req.getContextPath() + "/password/auth");
            return;
        }

        // 変更フォームを表示
        req.getRequestDispatcher("/WEB-INF/views/passwordChange.jsp")
           .forward(req, resp);
    }

    /** パスワード更新（POST） */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        // 本人確認情報（user_id）はセッションから取得
        HttpSession session = req.getSession(false);
        String userId = (session == null) ? null : (String) session.getAttribute("pw_change_user_id");
        if (userId == null) {
            // セッション切れの場合、認証画面へリダイレクト
            resp.sendRedirect(req.getContextPath() + "/password/auth");
            return;
        }

        // 入力された新パスワードと確認用パスワードを取得
        String newPw  = trim(req.getParameter("new_password"));
        String newPw2 = trim(req.getParameter("new_password_confirm"));

        // サービス側で入力検証、ハッシュ化、更新処理を実行
        Map<String, String> errors = service.changePassword(userId, newPw, newPw2);

        if (!errors.isEmpty()) {
            // エラーをリクエストに格納し、入力画面にフォワード
            req.setAttribute("errors", errors);
            req.getRequestDispatcher("/WEB-INF/views/passwordChange.jsp")
               .forward(req, resp);
            return;
        }

        // 正常終了：完了画面を表示
        session.removeAttribute("pw_change_user_id");
        req.getRequestDispatcher("/WEB-INF/views/passwordChangeDialog.jsp")
           .forward(req, resp);
    }

    /** nullチェックとtrimを行うヘルパーメソッド */
     // 渡された文字列 s が null（未入力やパラメータがない状態）かチェック
     // sがnullの場合、NullPointerExceptionを防ぐために安全な空文字列("")を返す
     // sがnullでない場合、文字列の前後の空白文字（スペース、タブなど）を除去（trim）して返す
    private static String trim(String s) {
        return (s == null) ? "" : s.trim();
    }
}