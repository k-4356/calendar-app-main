package com.example.calendar.controller;

import com.example.calendar.service.GroupUpdateService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * グループ更新（グループ名の変更のみ）
 *  - POST想定
 *  - セッションから user_id を取得（必須）
 *  - リクエスト param の groupId / groupName を厳格パース
 *  - 所属メンバーなら更新可
 */
@WebServlet("/group/update")
public class GroupUpdateServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final GroupUpdateService service = new GroupUpdateService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // パラメータの取得
        String groupIdStr = request.getParameter("groupId");
        String groupName  = request.getParameter("groupName");

        if (groupName != null) groupName = groupName.trim();

        request.setAttribute("groupId", groupIdStr);
        request.setAttribute("groupName", groupName);
        request.getRequestDispatcher("/WEB-INF/views/groupUpdateForm.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // セッション
        HttpSession session = request.getSession(false);
        String userId = (session != null) ? (String) session.getAttribute("userId") : null;
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // パラメータ
        String groupIdStr = request.getParameter("groupId");
        String groupName  = request.getParameter("groupName");

        if (groupName != null) groupName = groupName.trim();

        if (groupIdStr == null || groupIdStr.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("errorTitle", "グループ未選択エラー");
            request.setAttribute("errorMessage", "グループIDが指定されていません。");
            request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
            return;
        }
        if (groupName == null || groupName.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("errorTitle", "グループ未選択エラー");
            request.setAttribute("errorMessage", "グループ名は必須です。");
            request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
            return;
        }

        final int groupId;
        try {
            groupId = Integer.parseInt(groupIdStr);
            if (groupId <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("errorTitle", "リクエストエラー");
            request.setAttribute("errorMessage", "グループIDが不正です。");
            request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
            return;
        }

        try {
            boolean updated = service.updateGroupName(userId, groupId, groupName);

            if (updated) {
                // 成功 → 一覧 or カレンダーへ
                response.sendRedirect(request.getContextPath() + "/group/list?groupId=" + groupId);
            } else {
                // 所属していない/対象無し 等
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "このグループを更新する権限がありません。");
            }
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "システムエラーが発生しました。");
        }
    }
}
