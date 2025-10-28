<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ja">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/reset.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/group-create.css" />
    <title>グループ招待</title>
</head>

<body class="group-update-page">
    <%@ include file="common/header.jsp" %>
    
    <main class="container">
        
        <%@ include file="common/groupSidebar.jsp" %>
        
        <section class="card" style="margin-left: 200px;">

            <h1 class="title">グループに招待するユーザーを検索</h1>

            <c:if test="${not empty successMessage}">
                <div class="alert success" role="status"><c:out value="${successMessage}"/></div>
            </c:if>
            <c:if test="${not empty error}">
                <div class="alert error" role="alert">エラー: <c:out value="${error}" /></div>
            </c:if>
            <c:if test="${param.invited == '1'}">
                <div class="alert success" role="status">ユーザー（ID: ${param.invitedUserId}）をグループに招待しました。</div>
            </c:if>


            <form action="${pageContext.request.contextPath}/group/invite" method="GET" novalidate>
                <label for="userIdInput" class="label">ユーザーID</label>
                <input 
                    type="text" 
                    id="userIdInput" 
                    name="userId" 
                    class="input"
                    required 
                    maxlength="15"
                    autocomplete="off"
                    autofocus
                    value="<c:out value="${param.userId}" />"
                    aria-describedby="userIdHelp"
                >
                <div id="userIdHelp" class="help">検索したいユーザーのID（1〜15文字）を入力してください。</div>
                <div class="actions">
                    <button type="submit" class="btn primary" id="searchBtn">検索</button>
                </div>
            </form>
            
            <hr style="margin: 20px 0;">

            <div class="search-results">
                
                <c:if test="${not empty param.userId and empty candidates}">
                    <p style="font-size: 1.1rem; color: var(--muted);">
                        条件に合うユーザーが見つかりませんでした。
                    </p>
                </c:if>

                <c:if test="${not empty candidates}">
                    <h2 style="font-size: 1.4rem; margin-bottom: 12px;">招待候補ユーザー</h2>
                    <ul style="list-style: none; padding: 0;">
                        <c:forEach var="candidate" items="${candidates}">
                            <li style="
                                display: flex; 
                                justify-content: space-between; 
                                align-items: center; 
                                padding: 10px 0; 
                                border-bottom: 1px solid #f3f4f6;"
                            >
                                <span style="font-weight: 600;">ユーザーID: <c:out value="${candidate}" /></span>

                                <form action="${pageContext.request.contextPath}/group/invite"
                                    method="POST" style="display: inline;">
                                    
                                    <input 
                                        type="hidden" 
                                        name="user_id" 
                                        value="<c:out value="${candidate}" />"
                                    >
                                    <button type="submit" class="btn primary invite-btn" data-user-id="${candidate}">招待</button>
                                </form>
                            </li>
                        </c:forEach>
                    </ul>
                </c:if>
            </div>
            
        </section>
    </main>
    
    <script>
    (function () {
      // 検索フォームに対するバリデーションと二重送信防止
      const searchForm = document.querySelector('form[method="GET"]');
      const searchInput = document.getElementById('userIdInput');
      const searchBtn = document.getElementById('searchBtn');

      if (searchForm && searchInput && searchBtn) {
        
        // ★文字数カウンタ (復活)
        const counter = document.createElement('div');
        counter.className = 'char-counter';
        // maxlength="15" に基づく
        const max = searchInput.maxLength || 15; 
        function updateCounter() { counter.textContent = searchInput.value.length + '/' + max; }
        
        // 入力フィールドの次に挿入
        searchInput.insertAdjacentElement('afterend', counter);
        searchInput.addEventListener('input', updateCounter);
        updateCounter(); // 初期値の表示

        // 送信前処理
        searchForm.addEventListener('submit', function (e) {
          searchInput.value = searchInput.value.trim();
          
          if (!searchInput.value) {
            e.preventDefault();
            alert('ユーザーIDを入力してください。');
            searchInput.focus();
            return false;
          }
          
          searchBtn.disabled = true;
          searchBtn.textContent = '検索中...';
          searchBtn.dataset.loading = '1'; 
          
        }, { passive: false });
      }

      // 招待フォームに対する二重送信防止 (変更なし)
      document.querySelectorAll('form[method="POST"]').forEach(inviteForm => {
        inviteForm.addEventListener('submit', function (e) {
          const inviteBtn = e.submitter; 
          
          if (!inviteBtn || !inviteBtn.classList.contains('invite-btn')) return;

          inviteBtn.disabled = true;
          inviteBtn.textContent = '招待中...';
          inviteBtn.dataset.loading = '1';
        }, { passive: false });
      });
      
    })();
    </script>
</body>

</html>