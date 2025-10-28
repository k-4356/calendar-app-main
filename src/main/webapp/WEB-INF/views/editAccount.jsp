<%@page language="java" contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@page import="java.util.List,java.util.Map"%>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <title>アカウント編集</title>
    <link rel="stylesheet" href="<%=request.getContextPath()%>/css/account-common.css">
    <link rel="stylesheet" href="<%=request.getContextPath()%>/css/registerUser.css">

    <script src="<%=request.getContextPath()%>/js/account-utils.js"></script>
</head>
<body>
    <div class="container-account">
        <h2>アカウント編集</h2>

        <%-- エラーメッセージ表示 --%>
        <%
            // グローバルエラーメッセージ（apply処理失敗時など）
            String globalError=(String)request.getAttribute("globalError");
            if(globalError!=null){
        %>
            <div class="error-box global-error">
                <p><%=globalError%></p>
            </div>
        <%
            }

            // 個別エラーメッセージ（validate処理失敗時）
            Map<String,String> errors=(Map<String,String>)request.getAttribute("errors");
            if(errors!=null&&!errors.isEmpty()){
        %>
            <div class="error-box global-error">
                <%-- エラーMapの値をすべて表示 --%>
                <%for(String error:errors.values()){%>
                    <p><%=error%></p>
                <%}%>
            </div>
        <%}%>

        <%
            // 入力値復元用のMapを取得
            Map<String,String> form=(Map<String,String>)request.getAttribute("form");
            String inputEmail="";
            if(form!=null&&form.containsKey("email")){
                inputEmail=form.get("email");
            }else{
                // 初回表示またはエラー復元時にformがない場合、現在のメールアドレスを初期値として使用
                inputEmail=(String)request.getAttribute("currentEmail");
            }
        %>
        

        <%-- コントローラで定義されているPOSTパスを利用 --%>
        <form action="<%=request.getContextPath()%>/account/edit" method="post">
            
            <%-- 隠しフィールド:処理の種類をコントローラに伝える（入力検証） --%>
            <input type="hidden" name="step" value="validate">
            
            <%-- 1. email入力フォーム --%>
            <div class="form-group-vertical">
                <label for="email" class="account-label-full">
                    email
                    <span class="required-mark">※必須</span>
                </label>
                <input type="email" id="email" name="email" class="account-input" 
						placeholder="メールアドレスを入力" 
						value="<%=inputEmail!=null?inputEmail:""%>" 
						required
						pattern="^[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,6}$"
						title="半角英数字と一部の記号（.@-_%+）のみ使用可能です"
						oninput="restrictToEmailCharacters(event)"> </div>

            <%-- 2. 現在のパスワード入力フォーム --%>
            <div class="form-group-vertical">
                <label for="currentPassword" class="account-label-full">
                    現在のパスワード
                    <span class="required-mark">※必須</span>
                </label>
                <input type="password" id="currentPassword" name="currentPassword" class="account-input" 
                        placeholder="入力必須" required
                        oninput="restrictToAscii(event)"> </div>

            <%-- 3. 新しいパスワード入力フォーム --%>
            <div class="form-group-vertical">
                <label for="newPassword" class="account-label-full">新しいパスワード</label>
                <input type="password" id="newPassword" name="newPassword" class="account-input" 
                        placeholder="変更しない場合は空欄"
                        oninput="restrictToAscii(event)"> </div>

            <%-- 4. 新しいパスワード（確認用）入力フォーム --%>
            <div class="form-group-vertical">
                <label for="newPasswordConfirm" class="account-label-full">新しいパスワード（確認用）</label>
                <input type="password" id="newPasswordConfirm" name="newPasswordConfirm" class="account-input" 
                        placeholder="再入力"
                        oninput="restrictToAscii(event)"> </div>
            
            <%-- 注意書き --%>
            <p class="password-hint">
                **現在のパスワード**は、メールアドレスのみを変更する場合も入力が**必須**です。<br>
                **新しいパスワードの要件**：8文字以上16文字以下で、英小文字、英大文字、数字をそれぞれ1文字以上含めてください。
            </p>

            <%-- ボタンエリア --%>
            <div class="button-group-account">
                <%-- 戻るボタン (calendarHome.jsp へ) --%>
                <a href="<%=request.getContextPath()%>/calendarHome" class="standard-btn back-btn">
                    戻る
                </a>
                
                <%-- 確認ボタン (コントローラ /account/edit の POST へ送信) --%>
                <button type="submit" class="standard-btn primary-btn">
                    確認
                </button>
            </div>
        </form>
    </div>
</body>
</html>