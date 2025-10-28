<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="UTF-8">
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/reset.css">
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/groupList.css">
            <title>グループ一覧</title>
        </head>
        <body>
            <%@ include file="common/header.jsp" %>
                <main>
                    <%@ include file="common/sidebar.jsp" %>
                        <div class="center-area">
                            <div class="content-card">
                                <h1>所属グループ一覧</h1>
                                <div class="list-scroll-container">
                                    <c:if test="${empty groupList}">
                                        <p style="font-size: 1.2em; color: #555;">
                                            参加しているグループがありません。下のボタンからグループを作成してください。
                                        </p>
                                    </c:if>

                                    <c:if test="${not empty groupList}">
                                        <ul>
                                            <c:forEach var="groupInfo" items="${groupList}">
                                                <li class="group-item">
                                                    <%-- 1. グループ名へのリンク --%>
                                                        <a href="${pageContext.request.contextPath}/group/calendarHome?groupId=${groupInfo.groupId}&groupName=${groupInfo.groupName}"
                                                            class="group-name-link">
                                                            <c:out value="${groupInfo.groupName}" />
                                                        </a>

                                                        <%-- 2. グループ更新画面へのリンク --%>
                                                            <a href="${pageContext.request.contextPath}/group/update?groupId=${groupInfo.groupId}&groupName=<c:out value="
                                                                ${groupInfo.groupName}" />"
                                                            class="update-link">
                                                            更新
                                                            </a>

                                                            <%-- 3. グループ削除ボタンのフォーム --%>
                                                                <form method="POST"
                                                                    action="${pageContext.request.contextPath}/group/delete"
                                                                    onsubmit="return confirm('本当にグループ「${groupInfo.groupName}」を削除しますか？\nこの操作は元に戻せません。');"
                                                                    class="delete-form-group">

                                                                    <input type="hidden" name="groupId"
                                                                        value="${groupInfo.groupId}">
                                                                    <button type="submit">削除</button>
                                                                </form>
                                                </li>
                                            </c:forEach>
                                        </ul>
                                    </c:if>
                                </div>
                                <hr>
                            </div>
                            <div class="create-button-area">
                                <form action="${pageContext.request.contextPath}/group/create" method="GET">
                                    <button type="submit" class="standard-btn">グループ作成</button>
                                </form>
                            </div>
                        </div>
                </main>
        </body>

        </html>