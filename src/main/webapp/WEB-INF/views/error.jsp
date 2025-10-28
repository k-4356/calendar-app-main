<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!DOCTYPE html>
<html lang="ja">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/reset.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <title>エラー</title>
    <style>
        .error-container {
            padding: 20px;
            text-align: center;
        }
        .error-code {
            font-size: 48px;
            font-weight: bold;
            color: #dc3545;
        }
        .error-message {
            font-size: 24px;
            margin-top: 10px;
        }
        .home-link {
            margin-top: 20px;
            display: inline-block;
            padding: 10px 20px;
            background-color: #007bff;
            color: white;
            text-decoration: none;
            border-radius: 5px;
        }
    </style>
</head>

<body>
    <%@ include file="common/header.jsp" %>
    <main>
        <div class="error-container">
            <h1 class="error-code">
                <c:choose>
                    <c:when test="${not empty statusCode}">
                        ${statusCode}
                    </c:when>
                    <c:when test="${not empty errorTitle}">
                        ${errorTitle}
                    </c:when>
                    <c:otherwise>
                        エラー
                    </c:otherwise>
                </c:choose>
            </h1>
            <p class="error-message">
                <c:choose>
                    <c:when test="${not empty errorMessage}">
                        ${errorMessage}
                    </c:when>
                    <c:otherwise>
                        予期せぬエラーが発生しました。
                    </c:otherwise>
                </c:choose>
            </p>
            <a href="${pageContext.request.contextPath}/calendarHome" class="home-link">ホームに戻る</a>
        </div>
    </main>
</body>

</html>
