package com.example.calendar.controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import com.example.calendar.model.Event;
import com.example.calendar.service.EditScheduleService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/event/edit") // ScheduleDetail.jspのフォーム送信先と一致
public class EditScheduleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    // HTMLの datetime-local 形式に対応したフォーマッタ
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 文字化け防止
        request.setCharacterEncoding("UTF-8");

        // 1. パラメータの取得
        String eventIdStr = request.getParameter("eventId");
        String title = request.getParameter("title");
        String description = request.getParameter("detail"); // JSPのname属性と合わせる
        String location = request.getParameter("location");
        String startTimeStr = request.getParameter("start_date"); // JSPのname属性と合わせる
        String endTimeStr = request.getParameter("end_date"); // JSPのname属性と合わせる
        String priorityIdStr = request.getParameter("priority_id");
        String colorIdStr = request.getParameter("color_id");

        Event eventToUpdate = new Event();
        try {
            // 2. データのパースとEventオブジェクトへの詰め替え
            eventToUpdate.setEventId(Integer.parseInt(eventIdStr));
            eventToUpdate.setTitle(title);
            eventToUpdate.setDescription(description);
            eventToUpdate.setLocation(location);

            // FKのパース (null許容)
            if (priorityIdStr != null && !priorityIdStr.isEmpty()) {
                eventToUpdate.setPriorityId(Integer.parseInt(priorityIdStr));
            } else {
                eventToUpdate.setPriorityId(null);
            }
            // colorId (必須と仮定)
            eventToUpdate.setColorId(Integer.parseInt(colorIdStr));

            // 日時データのパース
            eventToUpdate.setStartTime(parseDateTime(startTimeStr));
            eventToUpdate.setEndTime(parseDateTime(endTimeStr));

        } catch (NumberFormatException e) {
            // パースエラーの場合は編集画面に戻す
            request.setAttribute("errorMessage", "入力された数値データに不備があります。日付やIDの形式を確認してください。");
            request.setAttribute("schedule", eventToUpdate);
            request.getRequestDispatcher("/WEB-INF/views/editCalendarDetail.jsp").forward(request, response);
            return;
        } catch (DateTimeParseException e) {
            // パースエラーの場合は編集画面に戻す
            request.setAttribute("errorMessage", "入力された日付データに不備があります。日付やIDの形式を確認してください。");
            request.setAttribute("schedule", eventToUpdate);
            request.getRequestDispatcher("/WEB-INF/views/editCalendarDetail.jsp").forward(request, response);
            return;
        }
        // 3. サービス層の呼び出し
        EditScheduleService service = new EditScheduleService();
        try {
            if (service.updateEvent(eventToUpdate)) {
                // 4. 更新成功: カレンダーホーム画面へリダイレクト
                response.sendRedirect(request.getContextPath() + "/calendarHome");
            } else {
                // 更新失敗（DB側で該当IDが見つからなかったなど）
                request.setAttribute("errorMessage", "更新に失敗しました。指定された予定が見つからない可能性があります。");
                request.setAttribute("schedule", eventToUpdate);
                request.getRequestDispatcher("/WEB-INF/views/editCalendarDetail.jsp").forward(request, response);
            }

        } catch (IllegalArgumentException e) {
            // バリデーションエラー（Serviceからの例外）
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("schedule", eventToUpdate);
            request.getRequestDispatcher("/WEB-INF/views/editCalendarDetail.jsp").forward(request, response);

        } catch (RuntimeException e) {
            // DBエラーなどのシステムエラー
            e.printStackTrace();
            request.setAttribute("errorMessage", "システムエラーにより更新できませんでした。");
            request.setAttribute("schedule", eventToUpdate);
            request.getRequestDispatcher("/WEB-INF/views/editCalendarDetail.jsp").forward(request, response);
        }
    }

    // 文字列の日時データを LocalDateTime に変換するヘルパーメソッド
    private LocalDateTime parseDateTime(String dateTimeStr) throws DateTimeParseException {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(dateTimeStr, FORMATTER);
    }
}
