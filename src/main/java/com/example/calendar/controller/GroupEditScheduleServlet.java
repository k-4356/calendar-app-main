package com.example.calendar.controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import com.example.calendar.model.Chat;
import com.example.calendar.model.ChatDTO;
import com.example.calendar.model.Event;
import com.example.calendar.service.ChatService; // ChatService をインポート
import com.example.calendar.service.GroupEditScheduleService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/group/event/edit") // グループ用の編集リクエスト
public class GroupEditScheduleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    // JSPパスの定数化
    private static final String GROUP_EVENT_DETAIL_JSP = "/WEB-INF/views/groupEventDetail.jsp";
    private static final String ERROR_HANDLER = "/errorHandler";

    private final ChatService chatService;

    public GroupEditScheduleServlet() {
        this.chatService = new ChatService();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // セッションから user_id を取得（必須）
        HttpSession session = request.getSession(false);
        String userId = (session != null) ? (String) session.getAttribute("userId") : null;
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "ログインが必要です。");
            return;
        }

        // 1. パラメータの取得
        String eventIdStr = request.getParameter("eventId");
        String groupName = request.getParameter("groupName"); // groupName をリクエストパラメータから取得
        String groupIdStr = request.getParameter("groupId"); // groupId をリクエストパラメータから取得

        // groupId のチェックとパース
        if (groupIdStr == null || groupIdStr.isEmpty()) {
            request.setAttribute("errorMessage", "グループIDが指定されていません。");
            request.getRequestDispatcher(ERROR_HANDLER).forward(request, response);
            return;
        }
        Integer groupId = null; // groupId をここで宣言
        try {
            groupId = Integer.parseInt(groupIdStr);
        } catch (NumberFormatException e) {
            request.setAttribute("errorMessage", "グループIDが指定されていません。");
            request.getRequestDispatcher(ERROR_HANDLER).forward(request, response);
            return;
        }
        Integer eventId = null;
        try {
            eventId = Integer.parseInt(eventIdStr);
        } catch (Exception e) {
            request.setAttribute("errorMessage", "イベントIDが指定されていません。");
            request.getRequestDispatcher(ERROR_HANDLER).forward(request, response);
            return;
        }

        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String location = request.getParameter("location");
        String startTimeStr = request.getParameter("startTime");
        String endTimeStr = request.getParameter("endTime");
        String priorityIdStr = request.getParameter("priorityId");
        String colorIdStr = request.getParameter("colorId");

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
            handleError(request, response, "入力された数値データに不備があります。日付やIDの形式を確認してください。",
                    GROUP_EVENT_DETAIL_JSP, eventToUpdate, eventId, groupName, groupId);
            return;
        } catch (DateTimeParseException e) {
            handleError(request, response, "入力された日付データに不備があります。日付やIDの形式を確認してください。",
                    GROUP_EVENT_DETAIL_JSP, eventToUpdate, eventId, groupName, groupId);
            return;
        }

        // 3. サービス層の呼び出し（グループメンバー認可 + 更新）
        GroupEditScheduleService service = new GroupEditScheduleService();
        try {
            if (service.updateEvent(eventToUpdate, userId, groupId)) {
                // 4. 更新成功: グループのカレンダーホームへリダイレクト
                response.sendRedirect(request.getContextPath() + "/group/calendarHome?groupId=" + groupId);
            } else {
                // 更新失敗（DB側で該当IDが見つからなかったなど）
                handleError(request, response, "更新に失敗しました。指定された予定が見つからない可能性があります。",
                        GROUP_EVENT_DETAIL_JSP, eventToUpdate, eventId, groupName, groupId);
            }

        } catch (IllegalArgumentException e) {
            // バリデーションエラー（Serviceからの例外）
            handleError(request, response, e.getMessage(),
                    GROUP_EVENT_DETAIL_JSP, eventToUpdate, eventId, groupName, groupId);

        } catch (GroupEditScheduleService.ForbiddenException e) {
            // 認可エラー（グループメンバーでない等）
            response.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());

        } catch (RuntimeException e) {
            // DBエラーなどのシステムエラー
            e.printStackTrace();
            handleError(request, response, "システムエラーにより更新できませんでした。",
                    GROUP_EVENT_DETAIL_JSP, eventToUpdate, eventId, groupName, groupId);
        }
    }

    // 文字列の日時データを LocalDateTime に変換するヘルパーメソッド
    private LocalDateTime parseDateTime(String dateTimeStr) throws DateTimeParseException {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(dateTimeStr, FORMATTER);
    }

    // チャットログをリクエストスコープに設定するヘルパーメソッド
    private void setChatLogs(HttpServletRequest request, int eventId) {
        try {
            List<Chat> chatLogs = chatService.getChatList(eventId);
            List<ChatDTO> chatDTOs = new ArrayList<>();
            for (Chat chat : chatLogs) {
                chatDTOs.add(new ChatDTO(chat));
            }
            request.setAttribute("chatLogs", chatDTOs);
        } catch (RuntimeException e) {
            e.printStackTrace();
            request.setAttribute("chatErrorMessage", "チャットログの取得中にエラーが発生しました: " + e.getMessage());
        }
    }

    // エラー処理を共通化するヘルパーメソッド
    private void handleError(HttpServletRequest request, HttpServletResponse response, String errorMessage,
            String jspPath, Event eventToUpdate, Integer eventId, String groupName, Integer groupId)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", errorMessage);
        request.setAttribute("schedule", eventToUpdate);
        request.setAttribute("eventId", eventId);
        request.setAttribute("groupName", groupName);
        request.setAttribute("groupId", groupId);
        setChatLogs(request, eventId);
        request.getRequestDispatcher(jspPath).forward(request, response);
    }
}
