<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>

<!DOCTYPE html>
<html lang="ja">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <script src='https://cdn.jsdelivr.net/npm/fullcalendar@6.1.19/index.global.min.js' defer></script>
    <script src="${pageContext.request.contextPath}/js/FullCalendar.js" defer></script>
    <script src="https://unpkg.com/@popperjs/core@2"defer></script>
    <script src="https://unpkg.com/tippy.js@6" defer></script>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/reset.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/home.css">
    <title>カレンダーアプリ</title>
</head>

<body>
    <%@ include file="common/header.jsp" %>
    <main>
        <%@ include file="common/sidebar.jsp" %>
        <div class="main-content">

            <div class="container">
                <div id="calendar"></div>
            </div>
            <div class="event-list">
                <h2>直近の予定</h2>
                
                <c:choose>
                    <c:when test="${not empty upcomingSchedules}">
                        <ul>
                            <fmt:setLocale value="ja_JP" /> 
                            <c:forEach var="schedule" items="${upcomingSchedules}">
                                <li class="event-item">
                                    <a href="${pageContext.request.contextPath}/event/detail?eventId=${schedule.eventId}" 
                                       class="event-link">
                                       
                                        <%-- 開始時刻をパース --%>
                                        <fmt:parseDate value="${schedule.startTime}" pattern="yyyy-MM-dd'T'HH:mm" var="parsedStartTime" type="both" />
                                        <fmt:formatDate value="${parsedStartTime}" pattern="MM月dd日 HH:mm" var="formattedStartDateTime" />
                                        <%-- div class="event-detail-line" --%>
                                        
                                        <%-- 2. 終了日時をパースし、表示変数を用意 --%>
                                        <c:set var="formattedEndDateTime" value="" />
                                        <c:if test="${not empty schedule.endTime}">
                                            <fmt:parseDate value="${schedule.endTime}" pattern="yyyy-MM-dd'T'HH:mm" var="parsedEndTime" type="both" />
                                            <fmt:formatDate value="${parsedEndTime}" pattern="MM月dd日 HH:mm" var="formattedEndDateTime" />
                                        </c:if>

                                        <div class="event-detail-line">
                                            <%-- 1. 日付 (月/日 (曜日)) を表示 --%>
                                            <span class="event-time-range">
                                                ${formattedStartDateTime}
                                                
                                                <%-- 終了日時がある場合のみ表示 --%>
                                                <c:if test="${not empty formattedEndDateTime}">
                                                    ~ ${formattedEndDateTime}
                                                </c:if>
                                                <%-- 終了日時がない場合は、「～」末尾をつける --%>
                                                <c:if test="${empty formattedEndDateTime}">
                                                    ~
                                                </c:if>
                                            </span>
                                            <br>

                                            <%-- 2. 時刻とタイトルをまとめる行 --%>

                                            <%--  ここに優先度名を追加します  --%>
                                            <c:if test="${not empty schedule.priorityName}">
                                                <span class="event-priority-name">
                                                    優先度:[${schedule.priorityName}] 
                                                </span>
                                            </c:if>

                                            <span style="color: ${schedule.hexCode};">●</span><span class="event-title-text">${schedule.title}</span><br>

                                            
                                            <%-- タイトルを表示 --%>
                                            <%--span class="event-title-text">${schedule.title} --%>
                                        </div>
                                    </a>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:when>
                    <c:otherwise>
                        <p class="no-events">直近の予定はありません。</p>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

    </main>
</body>

</html>