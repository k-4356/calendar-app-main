package com.example.calendar.controller;

import java.io.IOException;
import java.util.List;

import com.example.calendar.model.Event;
import com.example.calendar.service.EventService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// ユーザーの予定を取得せずに直接カレンダー（ホーム）画面に遷移させるコントロールファイル

@WebServlet("/calendarHome")
public class CalendarHomeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ユーザーIDをセッションから取得 (ログイン状態の確認)
        HttpSession session = request.getSession(false);
        String userId = null;
        if (session != null && session.getAttribute("userId") != null) {
            userId = (String) session.getAttribute("userId");
        }

        // ユーザーIDが存在する場合のみ、直近の予定を取得
        if (userId != null) {
            EventService eventService = new EventService();
            try {
                // Serviceを呼び出し、DBから直近5件の予定を取得
                List<Event> upcomingSchedules = eventService.getUpcomingSchedules(userId);

                // System.err.println("直近の予定取得に成功しました。件数: " + upcomingSchedules.size());
                // リクエストスコープに格納
                request.setAttribute("upcomingSchedules", upcomingSchedules);
            } catch (RuntimeException e) {
                System.err.println("直近の予定取得に失敗しました: " + e.getMessage());
                // エラーが発生しても、カレンダーホーム自体は表示を続行させる
            }
        }
        request.getRequestDispatcher("/WEB-INF/views/calendarHome.jsp").forward(request, response);

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
