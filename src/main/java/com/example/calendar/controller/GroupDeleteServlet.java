package com.example.calendar.controller;

import com.example.calendar.service.GroupDeleteService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * グループ削除（Controller）
 *  - POST想定
 *  - セッションから user_id を確認
 *  - リクエスト param の groupId を厳格パース
 *  - Service を呼び出し、成功なら PRG で一覧へ
 */
@WebServlet("/group/delete")
public class GroupDeleteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final GroupDeleteService service = new GroupDeleteService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        //  ログイン確認
        HttpSession session = request.getSession(false);
        String userId = (session != null) ? (String) session.getAttribute("userId") : null;
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "ログインが必要です。");
            return;
        }

        //  パラメータ取得
        String groupIdStr = request.getParameter("groupId");
        if (groupIdStr == null || groupIdStr.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "グループIDが指定されていません。");
            return;
        }

        final int groupId;
        try {
            groupId = Integer.parseInt(groupIdStr);
            if (groupId <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "グループIDが不正です。");
            return;
        }

        //  サービス呼び出し
        try {
            boolean deleted = service.deleteGroup(groupId);
            if (deleted) {
                //  正常：PRGでグループ一覧へ（groupList.jsp を想定した一覧表示ルートに合わせてパス調整）
                response.sendRedirect(request.getContextPath() + "/group/list");
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "対象のグループが見つかりません。");
            }
        } catch (RuntimeException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "システムエラーが発生しました。");
        }
    }
}
