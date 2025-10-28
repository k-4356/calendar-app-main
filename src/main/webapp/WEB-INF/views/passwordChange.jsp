<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.Map" %>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <title>パスワード再設定</title>
    <%-- 共通CSSと固有CSSを読み込みます --%>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/account-common.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/passwordChange.css">

    <script src="<%= request.getContextPath() %>/js/account-utils.js"></script>
</head>
<body>
    <div class="container-account">
        <h2>新しいパスワードの設定</h2>

        <%-- エラーメッセージ表示 --%>
        <%
            // リクエスト属性からエラーマップを取得
            Map<String, String> errors = (Map<String, String>) request.getAttribute("errors");
            String globalError = (errors != null) ? (errors.containsKey("global") ? errors.get("global") : errors.get("password")) : null;
            
            if (globalError != null && !globalError.isEmpty()) {
        %>
            <div class="error-box global-error">
                <p><%= globalError %></p>
            </div>
        <% } %>

        <form id="password-change-form" action="<%= request.getContextPath() %>/password/change" method="post">
            
            <%-- 新しいパスワード入力フォーム --%>
            <div class="form-group-vertical">
                <label for="new_password" class="account-label-full">
                    パスワード
                    <span class="required-mark">※必須</span>
                </label>
                <input type="password" id="new_password" name="new_password" class="account-input" 
						placeholder="新しいパスワードを入力（8～16文字）" 
						required
						minlength="8" 
						maxlength="16" 
						pattern="^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d]{8,16}$" 
						title="8～16文字で、英小文字、英大文字、数字をそれぞれ1文字以上含めてください。"
						oninput="restrictToAscii(event)"> </div>

            <%-- パスワード（確認用）入力フォーム --%>
            <div class="form-group-vertical">
                <label for="new_password_confirm" class="account-label-full">
                    パスワード（確認用）
                    <span class="required-mark">※必須</span> 
                </label>
                <input type="password" id="new_password_confirm" name="new_password_confirm" class="account-input" 
						placeholder="確認のため再入力" 
						required
						minlength="8" 
						maxlength="16" 
						pattern="^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d]{8,16}$" 
						title="新しいパスワードと同じものを入力してください。"
						oninput="restrictToAscii(event)"> </div>
            
            <%-- 注意書き --%>
            <p class="password-hint">
                ※8～16文字で、英小文字、英大文字、数字をそれぞれ1文字以上含めてください。
            </p>

            <%-- ボタンエリア --%>
            <div class="button-group-account">
                <%-- 戻るボタン --%>
                <a href="<%= request.getContextPath() %>/password/auth" class="standard-btn back-btn">
                    戻る
                </a>
                
                <%-- 変更ボタン --%>
                <button type="submit" class="standard-btn primary-btn" id="change-button">
                    変更
                </button>
            </div>
        </form>
    </div>
</body>
</html>