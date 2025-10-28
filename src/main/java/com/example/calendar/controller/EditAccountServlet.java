package com.example.calendar.controller;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

import com.example.calendar.service.EditAccountService;

/**
 * - GET : 入力画面の表示（現在メールの初期表示）
 * - POST(step=validate) : 入力値の検証 → 確認画面へ or エラーで入力画面へ戻す
 * - POST(step=apply)    : 更新の実行 → 完了画面へ
 */
@WebServlet("/account/edit")
public class EditAccountServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // パスワードのハッシュ値を一時的に保存するセッションキー
    private static final String NEW_PASSWORD_HASH_KEY = "newPasswordHash_for_edit";

    private final EditAccountService service = new EditAccountService();

    /** 入力画面を表示。現在のメールを取得して初期表示に使う */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // ログイン必須：セッションから user_id を取得
        HttpSession session = req.getSession(false);
        String userId = (session != null) ? (String) session.getAttribute("userId") : null;
        if (userId == null) {
            // 未ログインはログイン画面
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // 現在のメールアドレスを取得してJSPへ
        String currentEmail = service.findEmailByUserId(userId);
        req.setAttribute("currentEmail", currentEmail);
        req.getRequestDispatcher("/WEB-INF/views/editAccount.jsp").forward(req, resp);
    }

    /**
     * validate か apply を step で分岐。
     * - validate : 入力検証（メール形式・重複、新PWある場合の現在PW照合）→ 確認JSPへ
     * - apply    : DB更新（メール + 任意でパスワード）→ 完了JSPへ
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);

        String userId = (session != null) ? (String) session.getAttribute("userId") : null;
        if (userId == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        req.setCharacterEncoding("UTF-8");
        String step = req.getParameter("step"); // "validate" or "apply"

        // --- 保存実行（確認画面の「変更」を押したとき） ---
        if ("apply".equals(step)) {
            // 確認画面からそのまま hidden で受け取る(パスワードはハッシュ化されたパスワード)
            String email = req.getParameter("confirm_email");
            String newPwHash = (String) session.getAttribute(NEW_PASSWORD_HASH_KEY); // セッションからハッシュ値を取得
            session.removeAttribute(NEW_PASSWORD_HASH_KEY); // 削除

            if (email == null) {
                 // 不正なリクエストまたはセッション切れ
                 resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "不正なリクエストです。最初からやり直してください。");
                 return;
            }

            try {
                service.apply(userId, email, newPwHash); // 片方だけの更新も可
                req.getRequestDispatcher("/WEB-INF/views/editAccountComplete.jsp").forward(req, resp);
            } catch (EditAccountService.DuplicateEmailException e) {
                req.setAttribute("errors", Map.of("email", "このメールアドレスは既に使用されています"));
                req.setAttribute("form", Map.of("email", email));
                req.getRequestDispatcher("/WEB-INF/views/editAccount.jsp").forward(req, resp);
            } catch (Exception e) {
                req.setAttribute("globalError", "更新に失敗しました。時間をおいて再度お試しください。");
                req.getRequestDispatcher("/WEB-INF/views/editAccount.jsp").forward(req, resp);
            }
            return;
        }

        // --- 入力検証（最初のPOST）---
        String email       = trimOrEmpty(req.getParameter("email"));
        String currentPw   = trimOrEmpty(req.getParameter("currentPassword"));
        String newPw       = trimOrEmpty(req.getParameter("newPassword"));
        String newPwConfirm= trimOrEmpty(req.getParameter("newPasswordConfirm"));

        // Serviceへ渡す：1回目のバリデーションチェックとハッシュ化（エラーがない場合）
        EditAccountService.ValidateResult vr = service.validate(userId, email, currentPw, newPw, newPwConfirm);

        if (!vr.errors().isEmpty()) {
            // 検証NG：エラーメッセージ + 入力値（PWは戻さない）を載せて入力画面へ戻す
            req.setAttribute("errors", vr.errors());
            req.setAttribute("form", Map.of("email", email));
            req.getRequestDispatcher("/WEB-INF/views/editAccount.jsp").forward(req, resp);
            return;
        }

        // 検証OK：確認画面へ（新PWはマスク表示、ハッシュ値はセッションに格納）
        String newPwHash = vr.hashedPassword();

        if (newPwHash != null) {
            // ハッシュ値があればセッションに格納
            session.setAttribute(NEW_PASSWORD_HASH_KEY, newPwHash);
            
            // 可変長マスク表示のため、パスワード長分の '*' を生成してリクエスト属性に格納
            req.setAttribute("confirm_newPasswordMasked", "*".repeat(newPw.length())); 
        } else {
             // PW変更なしの場合、セッションに残留した古いハッシュ値をクリア
             session.removeAttribute(NEW_PASSWORD_HASH_KEY); 
             req.setAttribute("confirm_newPasswordMasked", "(変更なし)");
        }
        req.setAttribute("confirm_email", vr.normalizedEmail());
        req.getRequestDispatcher("/WEB-INF/views/editAccountCheck.jsp").forward(req, resp);
    }

    private static String trimOrEmpty(String s) {
        return (s == null) ? "" : s.trim();
    }
}
