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
    <script src="https://unpkg.com/@popperjs/core@2" defer></script>
    <script src="https://unpkg.com/tippy.js@6" defer></script>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/reset.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/editScheduleDetail.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/calendar-half.css">
    <title>予定詳細・編集</title>
</head>

<body>
    <%@ include file="common/header.jsp" %>
    <main>
        <%@ include file="common/sidebar.jsp" %>
        <div class="container">
            <div id="calendar"></div>
        </div>
        
        <div class="right-space edit-area">
            <c:if test="${not empty errorMessage}">
                <div style="color: red; font-weight: bold; margin-bottom: 15px; border: 1px solid red; padding: 10px; border-radius: 5px;">
                <p class="error-message">${errorMessage}</p>
                </div>
            </c:if>

            <c:choose>
                <c:when test="${not empty schedule}">
                    
                    <div class="title-with-delete">
                        <h1>予定の詳細・編集</h1>
                        
                        <form method="POST" 
                                action="${pageContext.request.contextPath}/event/delete" 
                                onsubmit="return confirm('本当にこの予定を削除しますか？\nこの操作は元に戻せません。');"
                                id="delete-form" style="display: inline-block;">
                            <input type="hidden" name="eventId" value="${schedule.eventId}" />
                            <button type="submit" class="delete-button nav-button">
                                <div class="icon">
                                    <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="size-6">
                                        <path stroke-linecap="round" stroke-linejoin="round" d="m14.74 9-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 0 1-2.244 2.077H8.084a2.25 2.25 0 0 1-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 0 0-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 0 1 3.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 0 0-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 0 0-7.5 0" />
                                    </svg>
                                </div>
                            </button>
                        </form>
                    </div>
                    
                    <form method="POST" action="${pageContext.request.contextPath}/event/edit" id="edit-form">
                        <input type="hidden" name="eventId" value="${schedule.eventId}" />

                        <label>予定タイトル: 
                            <input type="text" name="title" value="${schedule.title}" />
                        </label>

                        <label>メモ: 
                            <textarea name="detail">${schedule.description}</textarea>
                        </label>

                        <label>場所: 
                            <input type="text" name="location" value="${schedule.location}"></label><br>

                        <div class="datetime-group">
                            <label class="datetime-label">開始日時: 
                                <input type="datetime-local" name="start_date" 
                                        value="${schedule.startTime != null ? schedule.startTime.toString() : ''}" />
                            </label>
                            
                            <label class="datetime-label">終了日時: 
                                <input type="datetime-local" name="end_date" 
                                        value="${schedule.endTime != null ? schedule.endTime.toString() : ''}" />
                            </label>
                        </div>
                        
                        <label>優先度:
                            <select name="priority_id">
                                <option value="1" <c:if test="${schedule.priorityId == 1}">selected</c:if>>高</option>
                                <option value="2" <c:if test="${schedule.priorityId == 2}">selected</c:if>>中</option>
                                <option value="3" <c:if test="${schedule.priorityId == 3}">selected</c:if>>低</option>
                            </select>
                        </label><br>

                        <label>色テーマ:
                            <div style="display: flex; flex-wrap: wrap; gap: 1px;">
                                <label><input type="radio" name="color_id" value="1" <c:if test="${schedule.colorId == 1}">checked</c:if>> 赤</label>
                                <label><input type="radio" name="color_id" value="2" <c:if test="${schedule.colorId == 2}">checked</c:if>> 緑</label>
                                <label><input type="radio" name="color_id" value="3" <c:if test="${schedule.colorId == 3}">checked</c:if>> 青</label>
                                <label><input type="radio" name="color_id" value="4" <c:if test="${schedule.colorId == 4}">checked</c:if>> シアン</label>
                                <label><input type="radio" name="color_id" value="5" <c:if test="${schedule.colorId == 5}">checked</c:if>> 黄</label>
                                <label><input type="radio" name="color_id" value="6" <c:if test="${schedule.colorId == 6}">checked</c:if>> オレンジ</label>
                                <label><input type="radio" name="color_id" value="7" <c:if test="${schedule.colorId == 7}">checked</c:if>> ピンク</label>
                                <label><input type="radio" name="color_id" value="8" <c:if test="${schedule.colorId == 8}">checked</c:if>> 紫</label>
                            </div>
                        </label>
                    </form>
                    
                    <div class="schedule-actions">
                        
                        <nav class="action-right-nav">
                            <ul>
                                <li>
                                    <a href="${pageContext.request.contextPath}/calendarHome" class="cancel-link">キャンセル</a>
                                </li>
                                <li>
                                    <button type="submit" class="update-button nav-button" form="edit-form">
                                        更新して保存
                                    </button>
                                </li>
                            </ul>
                        </nav>
                    </div>
                    
                </c:when>
                <c:otherwise>
                    <h1>予定が見つかりません</h1>
                    <p>指定された予定は存在しないか、アクセス権限がありません。</p>
                </c:otherwise>
            </c:choose>
        </div>
    </main>
</body>

</html>
