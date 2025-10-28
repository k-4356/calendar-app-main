package com.example.calendar.controller;

import java.io.IOException;
import java.util.Optional;

import com.example.calendar.model.Event;
import com.example.calendar.service.ScheduleDetailService;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/event/detail/*") // FullCalendar.jsの遷移先URLと一致
public class ScheduleDetailServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // リクエストパラメータから eventId を取得
        String eventIdStr = request.getParameter("eventId");
        
        if (eventIdStr == null || eventIdStr.isEmpty()) {
            // IDがない場合はエラー
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "予定IDが指定されていません。");
            return;
        }

        try {
            int eventId = Integer.parseInt(eventIdStr);
            ScheduleDetailService service = new ScheduleDetailService();
            
            // サービス層から予定の詳細データを取得
            Optional<Event> eventOptional = service.getEventDetail(eventId);

            if (eventOptional.isPresent()) {
                // データをリクエストスコープに格納 (JSPで ${schedule} として参照)
                request.setAttribute("schedule", eventOptional.get());
                
                // 詳細・編集画面へフォワード
                String path = "/WEB-INF/views/editCalendarDetail.jsp"; 
                RequestDispatcher dispatcher = request.getRequestDispatcher(path);
                dispatcher.forward(request, response);
                
            } else {
                // 予定が見つからなかった場合
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "指定された予定ID (" + eventId + ") は見つかりませんでした。");
                return;
            }

        } catch (NumberFormatException e) {
            // event_idが数値でない場合のエラー処理
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "無効な予定IDが指定されました。");
            return;
        } catch (RuntimeException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "予定詳細の取得中にシステムエラーが発生しました。");
            return;
        }
    }
}