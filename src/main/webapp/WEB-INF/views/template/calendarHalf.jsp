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
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/calendar-half.css">
    <title>カレンダーハーフページ</title>
</head>

<body>
    <%@ include file="../common/header.jsp" %>
    <%-- 使用時 ../を消す --%>
    <main>
        <%@ include file="../common/sidebar.jsp" %>
        <%-- 使用時 ../を消す --%>
        <div class="container">
            <div id="calendar"></div>
        </div>
        <div class="right-space">
            <!-- ここに画面右部分を追加 -->
        </div>
    </main>
</body>

</html>