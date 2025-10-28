<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    // リクエスト属性を取得
    String confirmEmail = (String) request.getAttribute("confirm_email");
    String maskedPassword = (String) request.getAttribute("confirm_newPasswordMasked");
    
    // 値が取得できない場合は不正な遷移として扱う
    if (confirmEmail == null || maskedPassword == null) {
        response.sendRedirect(request.getContextPath() + "/account/edit");
        return;
    }
%>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <title>アカウント情報編集 - 確認</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/account-common.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/editAccountCheck.css">
</head>
<body>
    <div class="container-account">
        <h2>アカウント情報編集 - 確認</h2>

        <%-- 緑色の確認メッセージ --%>
        <div class="success-message">
            <p>以下の内容で変更します。よろしいですか？</p>
        </div>

        <%-- 確認内容表示エリア --%>
        <div class="data-display-area">
            
            <%-- 1. メールアドレス --%>
            <div class="data-group">
                <div class="data-label">email:</div>
                <div class="data-value">
                    <%= confirmEmail %>
                </div>
            </div>

            <%-- 2. 新しいパスワード (変更なしの場合は「(変更なし)」が表示される) --%>
            <div class="data-group">
                <div class="data-label">新しいパスワード:</div>
                <div class="data-value">
                    <%= maskedPassword %>
                </div>
            </div>
            
        </div>
        
        <%-- ボタンエリア --%>
        <div class="button-group-account">
            
            <%-- 戻るボタン (入力フォーム画面へ) --%>
            <a href="<%= request.getContextPath() %>/account/edit" class="standard-btn back-btn">
                戻る
            </a>
            
            <%-- 変更ボタン (POSTで更新処理へ) --%>
            <form action="<%= request.getContextPath() %>/account/edit" method="post" class="inline-form">
                
                <input type="hidden" name="confirm_email" value="<%= confirmEmail %>">
                
                <%-- 隠しフィールド: 処理の種類をコントローラに伝える --%>
                <input type="hidden" name="step" value="apply">
                <button type="submit" class="standard-btn primary-btn">
                    変更
                </button>
            </form>
            
        </div>
    </div>
</body>
</html>