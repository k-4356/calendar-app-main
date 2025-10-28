// エラーページ関連の修正が必要(修正終わったらこのコメント削除してください）
package com.example.calendar.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.calendar.model.Chat;
import com.example.calendar.model.ChatDTO;
import com.example.calendar.model.Event;
import com.example.calendar.model.NotificationDTO;
import com.example.calendar.service.ChatService;
import com.example.calendar.service.GroupScheduleDetailService;
import com.example.calendar.service.GroupScheduleDetailService.ForbiddenException;
import com.example.calendar.service.NotificationService; // NotificationService をインポート

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * グループ予定詳細表示（Controller）
 * - GETのみ対応。クエリ param の eventId / groupId を受け取り、Service で認可 & 取得
 * - 正常なら JSP へフォワード、エラーは適切に応答
 */
@WebServlet("/group/event/detail")
public class GroupScheduleDetailServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final GroupScheduleDetailService service = new GroupScheduleDetailService();
    private final ChatService chatService = new ChatService();
    private final NotificationService notificationService = new NotificationService(); // NotificationService のインスタンスを作成

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // --- セッションから user_id を取得 ---
        HttpSession session = request.getSession(false);
        String userId = (session != null) ? (String) session.getAttribute("userId")
                : null;
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "ログインが必要です。");
            return;
        }

        // --- eventId / groupId の取得（GETパラメータ） & 形式チェック ---
        String eventIdStr = request.getParameter("eventId");
        String groupIdStr = request.getParameter("groupId");
        if (eventIdStr == null || eventIdStr.isEmpty()) {
            // eventId が指定されていなければ 400 Bad Request エラーを応答
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "予定IDが指定されていません。");
            return;
        }
        if (groupIdStr == null || groupIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "グループIDが指定されていません。");
            return;
        }

        final int eventId;
        final int groupId;
        try {
            // 取得したパラメータ文字列を int 型に変換
            eventId = Integer.parseInt(eventIdStr);
            groupId = Integer.parseInt(groupIdStr);
        } catch (NumberFormatException e) {
            // 変換に失敗した場合、400 Bad Request エラーを応答
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "無効なIDが指定されました。");
            return;
        }

        try {
            // --- Service で認可 & 取得 ---
            // GroupScheduleDetailService を呼び出し、予定詳細の取得と認可（グループ所属チェックなど）を実行
            Optional<Event> eventOpt = service.getGroupEventDetail(eventId, userId, groupId);

            if (eventOpt.isPresent()) {
                // 予定が正常に取得できた場合
                Event event = eventOpt.get();
                request.setAttribute("schedule", event);

                // チャットログを取得
                try {
                    // ChatService を使って eventId に紐づくチャットログのリストを取得
                    List<Chat> chatLogs = chatService.getChatList(eventId);
                    List<ChatDTO> chatDTOs = new ArrayList<>();
                    for (Chat chat : chatLogs) {
                        chatDTOs.add(new ChatDTO(chat)); // ChatオブジェクトをChatDTOに変換
                    }
                    request.setAttribute("chatLogs", chatDTOs); // ChatDTOのリストをJSPに渡す

                    // チャットページアクセス時に、関連する未読チャット通知を既読にする
                    notificationService.markChatNotificationsAsReadByEventId(userId, eventId);

                } catch (RuntimeException e) {
                    e.printStackTrace();
                    // チャットログ取得中にエラーが発生した場合のエラーハンドリング
                    request.setAttribute("errorMessage", "チャットログの取得中にエラーが発生しました: " + e.getMessage());
                }

                // eventId,groupName,groupIdをリクエストスコープに保存
                request.setAttribute("eventId", eventId);
                request.setAttribute("groupName", event.getGroupName());
                request.setAttribute("groupId", groupId); // groupId をリクエストスコープに追加

                try {
                    List<NotificationDTO> notifications = notificationService.getUnreadNotificationsByUserId(userId);
                    request.setAttribute("notifications", notifications);
                } catch (RuntimeException e) {
                    System.err.println("通知の取得中にエラーが発生しました: " + e.getMessage());
                    request.setAttribute("notifyError", "通知の取得に失敗しました");
                }

                // JSPへフォワード
                String path = "/WEB-INF/views/groupEventDetail.jsp";
                RequestDispatcher dispatcher = request.getRequestDispatcher(path);
                dispatcher.forward(request, response);
            } else {
                // 該当の予定IDが見つからなかった場合（Serviceから空のOptionalが返された場合）
                // 404 Not Found エラーを応答
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                        "指定された予定ID (" + eventId + ") は見つかりませんでした。");
            }

        } catch (ForbiddenException e) {
            // Service側で発生した認可エラー（グループに所属していない、指定グループの予定でないなど）をキャッチ
            // 403 Forbidden エラーを応答
            response.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());

        } catch (RuntimeException e) {
            // Service側で発生した予期せぬエラー（DBアクセスエラーなど）をキャッチ
            e.printStackTrace();
            // 500 Internal Server Error エラーを応答
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "予定詳細の取得中にシステムエラーが発生しました。");
        }
    }
}
