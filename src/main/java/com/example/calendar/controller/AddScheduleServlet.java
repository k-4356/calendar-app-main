package com.example.calendar.controller;

import com.example.calendar.model.Event;
import com.example.calendar.service.AddScheduleService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@WebServlet("/event/new")
public class AddScheduleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final AddScheduleService addScheduleService = new AddScheduleService();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    // GET：フォーム表示用
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter displayformatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

        // jspに現在日時を渡す
        request.setAttribute("currentDateTime", now.format(displayformatter));
        // フォーム画面を表示
        request.getRequestDispatcher("/WEB-INF/views/addCalendarForm.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // リクエストパラメータの取得（エンコーディングを明示的に指定）
        request.setCharacterEncoding("UTF-8");

        // EditScheduleServletと同様に、Eventオブジェクトを早期に生成
        Event eventToRegister = new Event(); 
        String errorMessage = null;

        try {
            //String userId = "testUser1";
            String userId = request.getParameter("userId");
            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String location = request.getParameter("location");
            String startTimeStr = request.getParameter("startTime");
            String endTimeStr = request.getParameter("endTime");
            String priorityIdStr = request.getParameter("priorityId");
            String colorIdStr = request.getParameter("colorId");

            // 2. データのパースとEventオブジェクトへの詰め替え（エラー時に再表示するため）
            eventToRegister.setUserId(userId);
            eventToRegister.setTitle(title);
            eventToRegister.setDescription(description);
            eventToRegister.setLocation(location);

            // 日時のパース（例: "2025-10-08T13:00" を LocalDateTime に変換）
            eventToRegister.setStartTime(parseDateTime(startTimeStr));
            eventToRegister.setEndTime(parseDateTime(endTimeStr));

            // priorityId は null 許容
            Integer priorityId = (priorityIdStr != null && !priorityIdStr.isEmpty())
                    ? Integer.parseInt(priorityIdStr)
                    : null;

            eventToRegister.setPriorityId(priorityId);
            
            // colorId (必須と仮定)
            eventToRegister.setColorId(Integer.parseInt(colorIdStr));

            // Service を使ってビジネスロジックを実行
            addScheduleService.register(eventToRegister);
                // 登録成功 → カレンダーのホーム画面へリダイレクト
                response.sendRedirect(request.getContextPath() + "/calendarHome");
            } catch (NumberFormatException e) {
            errorMessage = "入力された数値データに不備があります。IDの形式を確認してください。";

        } catch (DateTimeParseException e) {
            errorMessage = "日付の形式が不正です。正しく入力してください。";

        } catch (IllegalArgumentException e) {
            // Service層からのバリデーションエラー
            errorMessage = e.getMessage();

        } catch (SQLException e) {
            // DBアクセスエラーをServletExceptionにラップ
            e.printStackTrace();
            throw new ServletException("データベースアクセス中にエラーが発生しました。", e);
            
        } catch (Exception e) {
            e.printStackTrace();
            errorMessage = "システムエラーにより、予定の登録中に予期せぬエラーが発生しました。";
        }

        // エラーが発生した場合、EventオブジェクトとメッセージをJSPに転送
        if (errorMessage != null) {
            request.setAttribute("event", eventToRegister); // "schedule"ではなく"event"で統一
            request.setAttribute("errorMessage", errorMessage);
            request.getRequestDispatcher("/WEB-INF/views/addCalendarForm.jsp").forward(request, response);
        }
    }

    // 文字列の日時データを LocalDateTime に変換するヘルパーメソッド
    private LocalDateTime parseDateTime(String dateTimeStr) throws DateTimeParseException {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            return null;
        }
        // HTMLの datetime-local 形式に対応
        return LocalDateTime.parse(dateTimeStr, FORMATTER);
    }
}
