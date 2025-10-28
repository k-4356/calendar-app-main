// 各グループ用のカレンダーホーム画面に移動するためのファイル

package com.example.calendar.controller;

import java.io.IOException;
import java.util.List;

import com.example.calendar.model.Event;
import com.example.calendar.service.EventService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/group/calendarHome")
public class GroupCalendarHomeServlet extends HttpServlet {
    // EventServiceのインスタンスを定義
    private final EventService eventService = new EventService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();

        // currentGroupIdの定義と初期化
        Integer currentGroupId = (Integer) session.getAttribute("groupId");
        request.setCharacterEncoding("UTF-8");

        // リクエストスコープからグループID、グループ名を取得
        String groupIdStr = request.getParameter("groupId");
        String groupName = request.getParameter("groupName");

        // リクエストパラメーターがあるか確認
        if (groupIdStr != null && !groupIdStr.trim().isEmpty() &&
                groupName != null && !groupName.trim().isEmpty()) {

            // ある場合（グループ一覧からグループを選んだ場合）
            Integer newGroupId = null;
            try { // 文字列を数値に変換
                newGroupId = Integer.parseInt(groupIdStr);

                // IDが1以上の正の整数であるかチェック
                if (newGroupId <= 0) {
                    // IDが無効な場合はNumberFormatExceptionとして処理
                    throw new NumberFormatException("グループIDは1以上の正の整数である必要があります。");
                }

                // グループIDとグループ名をセッションに保存(2回目以降なら上書き)
                session.setAttribute("groupId", newGroupId);
                session.setAttribute("groupName", groupName);

                // currentGroupIdを新しい値で更新
                currentGroupId = newGroupId;

            } catch (NumberFormatException e) {
                // 数値に変換できない場合の処理
                request.setAttribute("errorTitle", "リクエストエラー");
                request.setAttribute("errorMessage", "無効なグループIDです。数値で指定してください。");
                request.getRequestDispatcher("/errorHandler").forward(request, response);
                return;
            }
        } else if (currentGroupId == null || session.getAttribute("groupName") == null) {
            // グループID、グループ名がなかった場合
            request.setAttribute("errorTitle", "グループ未選択");
            request.setAttribute("errorMessage", "グループが選択されていません。グループ一覧から選択してください。");
            request.getRequestDispatcher("/errorHandler").forward(request, response);
            return;
        }

        // --- 2. 直近5件のグループ予定の取得 ---
        
        try {
            // Serviceを呼び出し、DBから直近5件のグループ予定を取得
            List<Event> upcomingSchedules = eventService.getUpcomingGroupSchedules(currentGroupId);
            
            // 取得したリストをJSPに渡すためにリクエストスコープにセット
            request.setAttribute("upcomingGroupSchedules", upcomingSchedules);
            
        } catch (RuntimeException e) {
            // Service層からのRuntimeException（DBエラー等）をキャッチ
            System.err.println("直近のグループ予定取得に失敗しました。GroupID: " + currentGroupId);
            e.printStackTrace();
            request.setAttribute("errorTitle", "システムエラー");
            request.setAttribute("errorMessage", "予定の取得中にシステムエラーが発生しました。");
            request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
            return;
        }

        // 既にグループを選択済みの場合
        request.getRequestDispatcher("/WEB-INF/views/groupSchedule.jsp").forward(request, response);
    }
}
