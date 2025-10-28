<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8" />
  <title>グループ名更新</title>
  <meta name="viewport" content="width=device-width, initial-scale=1" />

  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/reset.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/group-update.css" />
</head>
<body class="group-update-page">

  <!-- ヘッダー -->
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
          <path d="M11.47 3.841a.75.75 0 0 1 1.06 0l8.69 8.69a.75.75 0 1 0 1.06-1.061l-8.689-8.69a2.25 2.25 0 0 0-3.182 0l-8.69 8.69a.75.75 0 1 0 1.061 1.06l8.69-8.689Z" />
          <path d="m12 5.432 8.159 8.159c.03.03.06.058.091.086v6.198c0 1.035-.84 1.875-1.875 1.875H15a.75.75 0 0 1-.75-.75v-4.5a.75.75 0 0 0-.75-.75h-3a.75.75 0 0 0-.75.75V21a.75.75 0 0 1-.75.75H5.625a1.875 1.875 0 0 1-1.875-1.875v-6.198a2.29 2.29 0 0 0 .091-.086L12 5.432Z" />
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
                <path fill-rule="evenodd" d="M5.25 9a6.75 6.75 0 0 1 13.5 0v.75c0 2.123.8 4.057 2.118 5.52a.75.75 0 0 1-.297 1.206c-1.544.57-3.16.99-4.831 1.243a3.75 3.75 0 1 1-7.48 0 24.585 24.585 0 0 1-4.831-1.244.75.75 0 0 1-.298-1.205A8.217 8.217 0 0 0 5.25 9.75V9Zm4.502 8.9a2.25 2.25 0 1 0 4.496 0 25.057 25.057 0 0 1-4.496 0Z" clip-rule="evenodd"/>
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
                    <a href="${pageContext.request.contextPath}${notification.url}">${notification.message}</a>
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
          <form action="<%= request.getContextPath() %>/logout" method="post"
                onsubmit="return confirm('ログアウトしますか？');">
            <button type="submit">ログアウト</button>
          </form>
        </li>
      </ul>
    </nav>
  </header>

  <main class="with-sidebar">
    <!-- サイドバー -->
    <aside>
      <a href="${pageContext.request.contextPath}/group/list">
        <div class="icon">
          <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor">
            <path fill-rule="evenodd" d="M8.25 6.75a3.75 3.75 0 1 1 7.5 0 3.75 3.75 0 0 1-7.5 0ZM15.75 9.75a3 3 0 1 1 6 0 3 3 0 0 1-6 0ZM2.25 9.75a3 3 0 1 1 6 0 3 3 0 0 1-6 0ZM6.31 15.117A6.745 6.745 0 0 1 12 12a6.745 6.745 0 0 1 6.709 7.498.75.75 0 0 1-.372.568A12.696 12.696 0 0 1 12 21.75c-2.305 0-4.47-.612-6.337-1.684a.75.75 0 0 1-.372-.568 6.787 6.787 0 0 1 1.019-4.38Z" clip-rule="evenodd"/>
            <path d="M5.082 14.254a8.287 8.287 0 0 0-1.308 5.135 9.687 9.687 0 0 1-1.764-.44l-.115-.04a.563.563 0 0 1-.373-.487l-.01-.121a3.75 3.75 0 0 1 3.57-4.047ZM20.226 19.389a8.287 8.287 0 0 0-1.308-5.135 3.75 3.75 0 0 1 3.57 4.047l-.01.121a.563.563 0 0 1-.373.486l-.115.04c-.567.2-1.156.349-1.764.441Z"/>
        </div></a>
      <a href="${pageContext.request.contextPath}/event/new">
        <div class="icon">
          <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="event-plus">
            <path stroke-linecap="round" stroke-linejoin="round" d="M12 4.5v15m7.5-7.5h-15"/>
          </svg>
          予定追加
        </div>
      </a>
    </aside>

    <div class="page-content">
      <section class="card">
        <h1 class="title">グループ名更新</h1>

        <c:if test="${not empty successMessage}">
          <div class="alert success" role="status"><c:out value="${successMessage}"/></div>
        </c:if>
        <c:if test="${not empty errorMessage}">
          <div class="alert error" role="alert"><c:out value="${errorMessage}"/></div>
        </c:if>
        <c:if test="${param.updated == '1'}">
          <div class="alert success" role="status">グループ名を更新しました。</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/group/update" method="POST" novalidate>
          <input type="hidden" name="groupId" value="<c:out value='${groupId}'/>">

          <p class="current-name"><strong>現在のグループ名:</strong> <c:out value="${groupName}"/></p>

          <label for="groupName" class="label">新しいグループ名</label>
          <input id="groupName" name="groupName" type="text" class="input"
                 value="<c:out value='${groupName}'/>"
                 maxlength="30" required autocomplete="off" autofocus
                 aria-describedby="groupNameHelp" />
          <div id="groupNameHelp" class="help">30文字以内で入力してください。</div>

          <div class="actions">
            <button type="submit" class="btn primary" id="submitBtn">グループ名を更新</button>
            <a href="${pageContext.request.contextPath}/group/list" class="btn ghost">グループ一覧に戻る</a>
          </div>
        </form>
      </section>
    </div>
  </main>

  <script>
    (function () {
      const form = document.querySelector('form[action$="/group/update"]');
      if (!form) return;
      const input = document.getElementById('groupName');
      const btn   = document.getElementById('submitBtn');

      const counter = document.createElement('div');
      counter.className = 'char-counter';
      const max = input.maxLength || 30;
      function updateCounter(){ counter.textContent = input.value.length + '/' + max; }
      input.insertAdjacentElement('afterend', counter);
      input.addEventListener('input', updateCounter);
      updateCounter();

      form.addEventListener('submit', function(e){
        input.value = input.value.trim();
        if(!input.value){
          e.preventDefault(); alert('グループ名を入力してください。'); input.focus(); return false;
        }
        btn.disabled = true; btn.dataset.loading = '1';
      }, { passive:false });
    })();
  </script>
</body>
</html>
