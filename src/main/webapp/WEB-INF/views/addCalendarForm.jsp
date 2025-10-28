<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!DOCTYPE html>
<html lang="ja">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <script src='https://cdn.jsdelivr.net/npm/fullcalendar@6.1.19/index.global.min.js' defer></script>
    <script src="${pageContext.request.contextPath}/js/FullCalendar.js" defer></script>
    <script src="https://unpkg.com/@popperjs/core@2" defer></script>
    <script src="https://unpkg.com/tippy.js@6" defer></script>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/reset.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/addScheduleForm.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/calendar-half.css">
    <title>新規予定作成</title>
</head>

<body>
    <%@ include file="common/header.jsp" %>
    <%-- 使用時 ../を消す --%>
    <main>
        <%@ include file="common/sidebar.jsp" %>
        <%-- 使用時 ../を消す --%>
        <div class="container">
            <div id="calendar"></div>
        </div>
        <div class="right-space form-area">
            <h1>新規予定追加</h1>

            <c:if test="${not empty errorMessage}">
                <div style="color: red; font-weight: bold; margin-bottom: 15px; border: 1px solid red; padding: 10px; border-radius: 5px;">
                    ${errorMessage}
                </div>
            </c:if>
             <form method="POST" action="${pageContext.request.contextPath}/event/new">
                    <!-- ユーザーIDはログインしているユーザーのIDを使用する想定 -->
                     <input type="hidden" name="userId" value="${userId}" />
                     
                     <label>予定タイトル: <input type="text" name="title" required value="<c:out value="${event.title}" />" /></label>
                     
                     <label>メモ: <textarea name="description"><c:out value="${event.description}" /></textarea></label>
                     
                     <label>場所: <input type="text" name="location"value="<c:out value="${event.location}" />"></label>
                     
                     <div class="datetime-group">
                        <label class="datetime-label">開始日時: 
                            <input type="datetime-local" name="startTime" required value="<c:out value="${empty event.startTime ? currentDateTime : event.startTime}" />" />
                        </label>
                     
                        <label class="datetime-label">終了日時: 
                            <input type="datetime-local" name="endTime"value="<c:out value="${event.endTime}" />" />
                        </label>
                     </div>
                     
                     <label>優先度:
                        <select name="priorityId">
                            <option value="1" <c:if test="${event.priorityId == 1}">selected</c:if>>高</option>
                            <option value="2" <c:if test="${event.priorityId == 2}">selected</c:if>>中</option>
                            <option value="3" <c:if test="${event.priorityId == 3}">selected</c:if>>低</option>
                        </select>
                    </label>
                    <label>色テーマ:
                    <div style="display: flex; flex-wrap: wrap; gap: 2px;">
                        <label><input type="radio" name="colorId" value="1" required <c:if test="${empty event.colorId || event.colorId == 1}"></c:if> checked>赤</label>
                        <label><input type="radio" name="colorId" value="2"<c:if test="${event.colorId == 2}">checked</c:if>>緑</label>
                        <label><input type="radio" name="colorId" value="3"<c:if test="${event.colorId == 3}">checked</c:if>>青</label>
                        <label><input type="radio" name="colorId" value="4"<c:if test="${event.colorId == 4}">checked</c:if>>水</label>
                        <label><input type="radio" name="colorId" value="5"<c:if test="${event.colorId == 5}">checked</c:if>>黄</label>
                        <label><input type="radio" name="colorId" value="6"<c:if test="${event.colorId == 6}">checked</c:if>>オレンジ</label>
                        <label><input type="radio" name="colorId" value="7"<c:if test="${event.colorId == 7}">checked</c:if>>ピンク</label>
                        <label><input type="radio" name="colorId" value="8"<c:if test="${event.colorId == 8}">checked</c:if>>紫</label>
                    </div>
                    </label>
                    
                    <button type="submit">予定追加</button>
                </form>
                <a href="${pageContext.request.contextPath}/calendarHome">キャンセル</a>
        </div>
    </main>
</body>

</html>