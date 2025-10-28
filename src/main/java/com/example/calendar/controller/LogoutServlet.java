// ログアウト処理を行う（ログアウトボタンを押したらすぐに処理されるように変更）

package com.example.calendar.controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;


@WebServlet("/logout") 
public class LogoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // final String confirm = req.getParameter("confirm");
        final String ctx = req.getContextPath();

        // if ("yes".equals(confirm)) {
            Service.logout(req);
            Service.noCache(resp); // ログアウト処理後、WEB側で戻るボタンを選択すると前の画面が表示されるのを防ぐため

            // ログイン画面へ
            resp.sendRedirect(ctx + "/login?loggedOut=1");
            return;
        // }

        // if ("no".equals(confirm)) {
        //     // 「いいえ」→元の画面に戻す(Referer)無ければアプリのルートへ。
        //     String referer = req.getHeader("Referer");
        //     if (referer != null && !referer.isBlank()) {
        //         resp.sendRedirect(referer);
        //     } else {
        //         resp.sendRedirect(ctx + "/"); // ルート（必要なら /home 等に変更）
        //     }
        //     return;
        // }

        // resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
    }

    /** GETは状態変更しない（POST専用） */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED); // 405
    }

    // ===== Service.java 想定（同一ファイル内の呼び出しメソッド） =====
    public static final class Service {
        private Service() {}

        /** セッション破棄 */
        public static void logout(HttpServletRequest req) {
            HttpSession session = req.getSession(false);
            if (session != null) session.invalidate();
        }

        /** 戻るボタン対策：*/
        public static void noCache(HttpServletResponse resp) {
            resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");  // 保存禁止(no-store)＋再利用前に必ず再検証(no-cache)＋期限切れは絶対再検証(must-revalidate)
            resp.setHeader("Pragma", "no-cache");                                    // HTTP/1.0 互換のキャッシュ無効化（念のため併記）
            resp.setDateHeader("Expires", 0);                                         // 有効期限を過去に設定＝受信直後に期限切れ扱い
        }
    }
}