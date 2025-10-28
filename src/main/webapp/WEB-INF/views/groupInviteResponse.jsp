<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!DOCTYPE html>
<html lang="ja">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <script src='https://cdn.jsdelivr.net/npm/fullcalendar@6.1.19/index.global.min.js' defer></script>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/reset.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/groupinviteResponse.css">
    <title>グループ招待返信ページ</title>
</head>

<body>
    <%@ include file="common/header.jsp" %>
    <main>
        <%@ include file="common/sidebar.jsp" %>
        <div class="container">
            <c:if test="${not empty expiresMessage}">
                <div class="message error">
                    <p>${expiresMessage}</p>
                </div>
            </c:if>
            
            <c:choose>
                <c:when test="${not empty groupInvitation}">
                    <div class="invite-details">
                        <h1>グループ招待</h1>
                        <p><strong>グループ名:</strong> <c:out value="${groupInvitation.groupName}" /></p>
                        <p><strong>招待者:</strong> <c:out value="${groupInvitation.inviterUserId}" /></p>
                        <p>グループ「<c:out value="${groupInvitation.groupName}" />」への招待が届いています。</p>
                        <p>参加しますか？</p>
                    </div>

                    <div class="invite-actions">
                        <form action="${pageContext.request.contextPath}/invite/accept" method="post">
                            <input type="hidden" name="invitationId" value="<c:out value="${groupInvitation.invitationId}" />">
                            <button type="submit">参加する</button>
                        </form>
                        <form action="${pageContext.request.contextPath}/invite/reject" method="post">
                            <input type="hidden" name="invitationId" value="<c:out value="${groupInvitation.invitationId}" />">
                            <button type="submit">参加しない</button>
                        </form>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="message info">
                        <p>有効な招待が見つかりませんでした。</p>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </main>
</body>

</html>
