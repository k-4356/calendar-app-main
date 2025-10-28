package com.example.calendar.controller;

import com.example.calendar.service.GroupCreateService;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/group/create")
public class GroupCreateServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final GroupCreateService service = new GroupCreateService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
// --- GETリクエスト処理：グループ作成画面の表示 ---
        // セッションの確認とログインチェック
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            // 未ログインの場合、401 Unauthorized エラーを応答
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "ログインが必要です。");
            return;
        }
        // グループ作成画面（JSP）へフォワード
        RequestDispatcher rd = req.getRequestDispatcher("/WEB-INF/views/groupCreateForm.jsp");
        rd.forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

// --- POSTリクエスト処理：グループ作成の実行 ---
        // リクエストのエンコーディングをUTF-8に設定
        req.setCharacterEncoding("UTF-8");

        // ログインチェック
        HttpSession session = req.getSession(false);
        String userId = (String) session.getAttribute("userId");
        if (session == null || userId == null) {
            // 未ログインの場合、401 Unauthorized エラーを応答
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "ログインが必要です。");
            return;
        }

        // POSTパラメータからグループ名を取得
        String groupName = req.getParameter("groupName");
        if (groupName == null) groupName = "";
        groupName = groupName.trim(); // 前後の空白を除去

        // バリデーションチェック（1〜30文字）
        if (groupName.isBlank() || groupName.length() > 30) {
            // バリデーションエラーの場合
            req.setAttribute("errorTitle", "バリデーションエラー");
            req.setAttribute("errorMessage", "グループ名を1〜30文字で入力してください。");
            req.setAttribute("groupName", groupName);
            // 再びグループ作成画面（JSP）へフォワードしてエラー表示
            req.getRequestDispatcher("/WEB-INF/views/groupCreateForm.jsp").forward(req, resp);
            return;
        }

        try {
            // Serviceを呼び出してグループ作成処理を実行
            // DBにグループを登録
            service.createGroup(groupName, userId);

            // グループ一覧画面へリダイレクト
            resp.sendRedirect(req.getContextPath() + "/group/list");

        } catch (RuntimeException e) {
            // Service層でDBエラーなどの例外が発生した場合
            e.printStackTrace();
            req.setAttribute("errorTitle", "システムエラー");
            req.setAttribute("errorMessage", "グループ作成に失敗しました。");
            req.setAttribute("groupName", groupName);
            // 再びグループ作成画面（JSP）へフォワードしてエラー表示
            req.getRequestDispatcher("/WEB-INF/views/groupCreateForm.jsp").forward(req, resp);
            return;
        }
    }
}
