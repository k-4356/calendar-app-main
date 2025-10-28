// グループ一覧画面表示用

package com.example.calendar.controller;

import java.io.IOException;
import java.util.List;

import com.example.calendar.model.GroupMember;
import com.example.calendar.service.GroupListService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/group/list")
public class GroupListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final GroupListService groupListService = new GroupListService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        String userId = (session != null) ? (String) session.getAttribute("userId") : null;
        if (userId == null || userId.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try { // サービスの呼び出し
            List<GroupMember> groupList = groupListService.getGroupList(userId);
            // 成功
            request.setAttribute("groupList", groupList);
            request.getRequestDispatcher("/WEB-INF/views/groupList.jsp").forward(request, response);
        } catch (RuntimeException e) {
            request.setAttribute("errorTitle", "データベースエラー");
            request.setAttribute("errorMessage", "グループ一覧の取得中にエラーが発生しました。");
            request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
            return;
        }
    }
}
