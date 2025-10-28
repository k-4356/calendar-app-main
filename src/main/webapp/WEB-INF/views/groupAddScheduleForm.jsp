<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!DOCTYPE html>
<html lang="ja">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <script src='https://cdn.jsdelivr.net/npm/fullcalendar@6.1.19/index.global.min.js' defer></script>
    <script>
        const groupId = "${sessionScope.groupId}";
        const groupName = "${sessionScope.groupName}";
    </script>
    <script src="${pageContext.request.contextPath}/js/groupFullCalendar.js" defer></script>
    <script src="https://unpkg.com/@popperjs/core@2" defer></script>
    <script src="https://unpkg.com/tippy.js@6" defer></script>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/reset.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/addScheduleForm.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/calendar-half.css">
    <title>${groupName}カレンダー</title>
</head>

<body>
    <%@ include file="common/header.jsp" %>
    <%-- 使用時 ../を消す --%>
    <main>
        <%@ include file="common/groupSidebar.jsp" %>
        <%-- 使用時 ../を消す --%>
        <div class="container">
            <div id="calendar"></div>
        </div>
        <div class="right-space form-area">
            <h1>グループ新規予定追加</h1>
             <form method="POST" action="${pageContext.request.contextPath}/group/event/add">
                    <!-- ユーザーIDはログインしているユーザーのIDを使用する想定 -->
                     <input type="hidden" name="userId" value="${userId}" />
                     
                     <label>予定タイトル: <input type="text" name="title" required /></label>
                     
                     <label>メモ: <textarea name="description"></textarea></label>
                     
                     <label>場所: <input type="text" name="location"></label>
                     
                     <div class="datetime-group">
                        <label class="datetime-label">開始日時: 
                            <input type="datetime-local" name="startTime" required value="${currentDateTime}" />
                        </label>
                     
                        <label class="datetime-label">終了日時: 
                            <input type="datetime-local" name="endTime" />
                        </label>
                     </div>
                     
                     <label>優先度:
                        <select name="priorityId">
                            <option value="1">高</option>
                            <option value="2">中</option>
                            <option value="3">低</option>
                        </select>
                    </label>
                    <label>色テーマ:
                    <div style="display: flex; flex-wrap: wrap; gap: 2px;">
                        <label><input type="radio" name="colorId" value="1" required checked>赤</label>
                        <label><input type="radio" name="colorId" value="2">緑</label>
                        <label><input type="radio" name="colorId" value="3">青</label>
                        <label><input type="radio" name="colorId" value="4">水</label>
                        <label><input type="radio" name="colorId" value="5">黄</label>
                        <label><input type="radio" name="colorId" value="6">オレンジ</label>
                        <label><input type="radio" name="colorId" value="7">ピンク</label>
                        <label><input type="radio" name="colorId" value="8">紫</label>
                    </div>
                    </label>
                    
                    <button type="submit">予定追加</button>
                </form>
                <a href="${pageContext.request.contextPath}/group/calendarHome">キャンセル</a>
        </div>
    </main>
</body>

</html>