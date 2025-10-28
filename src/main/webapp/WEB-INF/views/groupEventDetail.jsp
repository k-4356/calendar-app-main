<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

        <!DOCTYPE html>
        <html lang="ja">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <script src='https://cdn.jsdelivr.net/npm/fullcalendar@6.1.19/index.global.min.js' defer></script>
            <script>
                const initialDateStr = "${schedule.startTime != null ? schedule.startTime.toLocalDate().toString() : ''}";
            </script>
            <script src="${pageContext.request.contextPath}/js/FullCalendar.js" defer></script>
            <script src="${pageContext.request.contextPath}/js/chat.js" defer></script>
            <script src="https://unpkg.com/@popperjs/core@2" defer></script>
            <script src="https://unpkg.com/tippy.js@6" defer></script>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/reset.css">
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/calendar-half.css">
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/group-event-detail.css">
            <title>グループ予定詳細</title>
        </head>

        <body>
            <%@ include file="common/header.jsp" %>
                <main>
                    <%@ include file="common/groupSidebar.jsp" %>
                        <div class="container">
                            <div id="calendar"></div>
                        </div>
                        <div class="right-space ">
                            <div class="event-form">
                                <!-- 予定編集フォームをここから追加 -->
                                <c:if test="${not empty schedule}">
                                    <div class="title-with-delete">
                                        <h1>予定の詳細・編集</h1>
                                        <c:if test="${not empty errorMessage}">
                                            <div
                                                style="color: #d8000c; background-color: #ffbaba; border: 1px solid #d8000c; padding: 10px; margin-bottom: 15px; border-radius: 5px; font-weight: bold;">
                                                <p>${errorMessage}</p>
                                            </div>
                                        </c:if>
                                        <form method="POST"
                                            action="${pageContext.request.contextPath}/group/event/delete"
                                            onsubmit="return confirm('グループの予定を完全に削除しますか？\nチャット履歴も全て消去されます。');"
                                            id="delete-form" style="display: inline-block;">
                                            <input type="hidden" name="eventId" value="${schedule.eventId}" />
                                            <button type="submit" class="delete-button nav-button">
                                                <div class="icon">
                                                    <svg xmlns="http://www.w3.org/2000/svg" fill="none"
                                                        viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor"
                                                        class="size-6">
                                                        <path stroke-linecap="round" stroke-linejoin="round"
                                                            d="m14.74 9-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 0 1-2.244 2.077H8.084a2.25 2.25 0 0 1-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 0 0-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 0 1 3.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 0 0-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 0 0-7.5 0" />
                                                    </svg>
                                                </div>
                                            </button>
                                        </form>
                                    </div>

                                    <form method="POST" action="${pageContext.request.contextPath}/group/event/edit"
                                        id="edit-form">
                                        <input type="hidden" name="eventId" value="${schedule.eventId}" />
                                        <input type="hidden" name="groupName" value="${groupName}" />
                                        <input type="hidden" name="groupId" value="${groupId}" />

                                        <label>
                                            <span class="label-name">予定タイトル:</span>
                                            <input type="text" name="title" value="${schedule.title}" required />
                                        </label>

                                        <label>
                                            <span class="label-name">メモ:</span>
                                            <textarea name="description">${schedule.description}</textarea>
                                        </label>

                                        <label>
                                            <span class="label-name">場所:</span>
                                            <input type="text" name="location" value="${schedule.location}"></label>

                                        <div class="datetime-group">
                                            <label class="datetime-label">
                                                <span class="label-name">開始日時:</span>
                                                <input type="datetime-local" name="startTime"
                                                    value="${schedule.startTime != null ? schedule.startTime.toString() : ''}" /><br>
                                            </label>

                                            <label class="datetime-label">
                                                <span class="label-name">終了日時:</span>
                                                <input type="datetime-local" name="endTime"
                                                    value="${schedule.endTime != null ? schedule.endTime.toString() : ''}" /><br>
                                            </label>
                                        </div>

                                        <label>
                                            <span class="label-name">優先度:</span>
                                            <select name="priorityId">
                                                <option value="1" <c:if test="${schedule.priorityId == 1}">selected
                                </c:if>>高</option>
                                <option value="2" <c:if test="${schedule.priorityId == 2}">selected</c:if>>中</option>
                                <option value="3" <c:if test="${schedule.priorityId == 3}">selected</c:if>>低</option>
                                </select>
                                </label><br>

                                <label>
                                    <span class="label-name">色テーマ:</span>
                                    <div style="display: flex; flex-wrap: wrap; gap: 1px;">
                                        <label><input type="radio" name="colorId" value="1" <c:if
                                                test="${schedule.colorId == 1}">checked</c:if>> 赤</label>
                                        <label><input type="radio" name="colorId" value="2" <c:if
                                                test="${schedule.colorId == 2}">checked</c:if>> 緑</label>
                                        <label><input type="radio" name="colorId" value="3" <c:if
                                                test="${schedule.colorId == 3}">checked</c:if>> 青</label>
                                        <label><input type="radio" name="colorId" value="4" <c:if
                                                test="${schedule.colorId == 4}">checked</c:if>> 水</label>
                                        <label><input type="radio" name="colorId" value="5" <c:if
                                                test="${schedule.colorId == 5}">checked</c:if>> 黄</label>
                                        <label><input type="radio" name="colorId" value="6" <c:if
                                                test="${schedule.colorId == 6}">checked</c:if>> オレンジ</label>
                                        <label><input type="radio" name="colorId" value="7" <c:if
                                                test="${schedule.colorId == 7}">checked</c:if>> ピンク</label>
                                        <label><input type="radio" name="colorId" value="8" <c:if
                                                test="${schedule.colorId == 8}">checked</c:if>> 紫</label>
                                    </div>
                                </label>
                                </form>

                                <div class="schedule-actions">
                                    <nav class="action-right-nav">
                                        <ul>
                                            <li>
                                                <a href="${pageContext.request.contextPath}/group/calendarHome"
                                                    class="cancel-link">キャンセル</a>
                                            </li>
                                            <li>
                                                <button type="submit" class="update-button nav-button" form="edit-form">
                                                    更新して保存
                                                </button>
                                            </li>
                                        </ul>
                                    </nav>
                                </div>
                                </c:if>
                                <c:if test="${empty schedule}">
                                    <h1>予定が見つかりません</h1>
                                    <p>指定された予定は存在しないか、アクセス権限がありません。</p>
                                </c:if>
                                <!-- 予定編集フォームここまで -->
                            </div>
                            <div class="chat-area">
                                <!-- チャットエリア -->
                                <div class="chat-title">${groupName}</div>
                                <div class="chat-contents chat-scroll" id="chat">
                                    <c:forEach var="chat" items="${chatLogs}">
                                        <div class="message">
                                            <div class="${chat.userId == userId ? 'mine' : 'other'}">
                                                <div class="${chat.userId == userId ? 'mine-text' : 'other-text'}">
                                                    <div class="sub-text">
                                                        <c:if test="${chat.userId != userId}">
                                                            <div class="name">${chat.userId}</div>
                                                        </c:if>
                                                        <div class="time">${chat.formattedSentAt}</div>
                                                    </div>
                                                    <div class="text">${chat.messageText}</div>
                                                </div>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                                <div class="chat-contents chat-input">
                                    <div class="input-area">
                                        <input type="text" id="msgInput" class="chat-msg" placeholder="message">
                                        <button onclick="sendMessage()" id="sendBtn">送信</button>
                                    </div>
                                </div>
                            </div>
                        </div>
                </main>
        </body>

        </html>
