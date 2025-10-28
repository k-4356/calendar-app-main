<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>ログイン</title>
    <Link rel="stylesheet" href="<%= request.getContextPath() %>/css/account-common.css"></Link>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/login.css"></Link>
</head>
<body>
    <div class="container">
        <h1>スケジュール管理システム</h1>

        <% 
            if ("1".equals(request.getParameter("loggedOut"))) {
        %>
            <p class="success-message">ログアウトが完了しました。<br>ご利用ありがとうございました。</p>
        <%
            }
        %>

        <% 
            List<String> errors = (List<String>) request.getAttribute("errors");
            if (errors != null && !errors.isEmpty()) {
        %>
            <div class="error-box">
                <ul>
                    <% for (String error : errors) { %>
                        <li><%= error %></li>
                    <% } %>
                </ul>
            </div>
        <%
            }
        %>

        <form action="<%= request.getContextPath() %>/login" method="post">
            
            <div class="form-group-account">
                <label for="userId" class="account-label">ID</label>
                <input 
                    type="text" 
                    id="userId" 
                    name="userId" 
                    class="account-input"
                    value="<%= request.getAttribute("userId") != null ? request.getAttribute("userId") : "" %>"
                    required
                >
            </div>
            
            <div class="form-group-account">
                <label for="password" class="account-label">パスワード</label>
                <input 
                    type="password" 
                    id="password" 
                    name="plainPassword" 
                    class="account-input"
                    required
                >
            </div>
            
            <button type="submit" class="standard-btn">ログイン</button>
        </form>

        <div class="link-area">
            <a href="<%= request.getContextPath() %>/register">新規登録</a>
            <br>
            <a href="<%= request.getContextPath() %>/password/auth">パスワードを忘れた場合はこちら</a>
        </div>
    </div>
</body>
</html>