<!-- 読み込み用ファイル -->
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
        <script>
            const eventId = "${eventId}";
            const userId = "${sessionScope.userId}";
            const contextPath = "<%= request.getContextPath() %>";
        </script>
        <script src="${pageContext.request.contextPath}/js/notification.js" defer></script>

        <header>
            <a href="${pageContext.request.contextPath}/calendarHome">
                <div class="icon">
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor">
                        <path
                            d="M11.47 3.841a.75.75 0 0 1 1.06 0l8.69 8.69a.75.75 0 1 0 1.06-1.061l-8.689-8.69a2.25 2.25 0 0 0-3.182 0l-8.69 8.69a.75.75 0 1 0 1.061 1.06l8.69-8.689Z" />
                        <path
                            d="m12 5.432 8.159 8.159c.03.03.06.058.091.086v6.198c0 1.035-.84 1.875-1.875 1.875H15a.75.75 0 0 1-.75-.75v-4.5a.75.75 0 0 0-.75-.75h-3a.75.75 0 0 0-.75.75V21a.75.75 0 0 1-.75.75H5.625a1.875 1.875 0 0 1-1.875-1.875v-6.198a2.29 2.29 0 0 0 .091-.086L12 5.432Z" />
                    </svg>
                    ホーム
                </div>
            </a>

            <nav>
                <ul class="nav-items">
                    <li class="notification-dropdown-container">
                        <button id="notifyBtn">
                            <div class="icon">
                                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor">
                                    <path fill-rule="evenodd"
                                        d="M5.25 9a6.75 6.75 0 0 1 13.5 0v.75c0 2.123.8 4.057 2.118 5.52a.75.75 0 0 1-.297 1.206c-1.544.57-3.16.99-4.831 1.243a3.75 3.75 0 1 1-7.48 0 24.585 24.585 0 0 1-4.831-1.244.75.75 0 0 1-.298-1.205A8.217 8.217 0 0 0 5.25 9.75V9Zm4.502 8.9a2.25 2.25 0 1 0 4.496 0 25.057 25.057 0 0 1-4.496 0Z"
                                        clip-rule="evenodd" />
                                </svg>
                                通知
                                <span id="notifyBadge" class="badge"
                                    data-unread-count="${not empty requestScope.notifications ? requestScope.notifications.size() : 0}">0</span>
                            </div>
                        </button>
                        <ul id="notifyDropdown" class="dropdown-menu" hidden>
                            <c:set var="notifications" value="${requestScope.notifications}" />
                            <c:if test="${not empty notifications}">
                                <c:forEach var="notification" items="${notifications}">
                                    <li>
                                        <p class="notification-time" data-timestamp="${notification.createdAtStr}"></p>
                                        <div class="notification-msg">
                                            <p class="notification-mark">●</p>
                                            <a href="${pageContext.request.contextPath}${notification.url}">
                                                ${notification.message}
                                            </a>
                                        </div>
                                    </li>
                                </c:forEach>
                            </c:if>
                            <c:if test="${empty notifications}">
                                <li role="menuitem" id="noNotificationsMessage">通知はありません</li>
                            </c:if>
                        </ul>
                    </li>
                    <li>
                        <form action="<%= request.getContextPath() %>/logout" onsubmit="return confirm('ログアウトしますか？');"
                            method="post">
                            <button type="submit">ログアウト</button>
                        </form>
                    </li>
                </ul>
            </nav>
        </header>
