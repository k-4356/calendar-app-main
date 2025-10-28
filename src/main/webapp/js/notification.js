let notifySocket = null;

document.addEventListener("DOMContentLoaded", () => {
    const notifyBtn = document.getElementById("notifyBtn");
    const notifyDropdown = document.getElementById("notifyDropdown");
    const notifyBadge = document.getElementById("notifyBadge");

    updateNotifyBadge(
        notifyBadge,
        parseInt(notifyBadge.dataset.unreadCount || "0")
    );
    initializeWebSocket(notifyDropdown, notifyBadge);

    notifyBtn.addEventListener("click", () => {
        if (notifyDropdown.hidden) {
            changeNotifyTime(formatRelativeTime);
        }
        notifyDropdown.hidden = !notifyDropdown.hidden;
    });

    document.addEventListener("click", (event) => {
        if (
            !notifyBtn.contains(event.target) &&
            !notifyDropdown.contains(event.target)
        ) {
            notifyDropdown.hidden = true;
        }
    });
});

// 未読通知バッジを更新する関数
function updateNotifyBadge(badgeElement, count) {
    if (count === 0) {
        badgeElement.style.display = "none";
    } else {
        badgeElement.innerText = count;
        badgeElement.style.display = "inline-block";
    }
}

// WebSocket接続を初期化する関数
function initializeWebSocket(notifyDropdown, notifyBadge) {
    const protocol = window.location.protocol === "https:" ? "wss://" : "ws://";
    const host = window.location.host;
    const wsUrl = protocol + host + contextPath + "/notify/" + userId;

    notifySocket = new WebSocket(wsUrl);

    notifySocket.onopen = () => {
        console.log("WebSocket接続が開かれました。");
    };

    notifySocket.onmessage = (event) => {
        console.log("新しい通知を受信しました:", event.data);
        createNotifyElement(event.data, notifyDropdown, notifyBadge);
    };

    notifySocket.onclose = () => {
        console.log("WebSocket接続が閉じられました。");
    };

    notifySocket.onerror = (err) => {
        console.error("WebSocketエラー:", err);
    };
}

// 相対的な時間表示をフォーマットする関数
function formatRelativeTime(dateString) {
    const SECONDS_IN_MINUTE = 60;
    const SECONDS_IN_HOUR = SECONDS_IN_MINUTE * 60;
    const SECONDS_IN_DAY = SECONDS_IN_HOUR * 24;
    const DAYS_IN_MONTH = 30; // 簡易的な30日

    const date = new Date(dateString);
    const now = new Date();
    const diffSeconds = Math.floor((now - date) / 1000);

    if (diffSeconds < SECONDS_IN_MINUTE) {
        return `${diffSeconds}秒前`;
    }

    const diffMinutes = Math.floor(diffSeconds / SECONDS_IN_MINUTE);
    if (diffMinutes < SECONDS_IN_MINUTE) {
        return `${diffMinutes}分前`;
    }

    const diffHours = Math.floor(diffMinutes / SECONDS_IN_MINUTE);
    if (diffHours < 24) {
        return `${diffHours}時間前`;
    }

    const diffDays = Math.floor(diffHours / 24);
    if (diffDays < DAYS_IN_MONTH) {
        return `${diffDays}日前`;
    }

    return date.toLocaleDateString();
}

function changeNotifyTime(formatRelativeTime) {
    document.querySelectorAll(".notification-time").forEach((element) => {
        const timestamp = element.dataset.timestamp;
        console.log("通知タイムスタンプ:", timestamp);
        if (timestamp) {
            const formattedTime = formatRelativeTime(timestamp);
            element.innerText = formattedTime;
            console.log("フォーマットされた時間:", formattedTime);
        } else {
            console.log("タイムスタンプが見つかりません。");
        }
    });
}

function createNotifyElement(notifyData, notifyDropdown, notifyBadge) {
    let parsedNotify;
    try {
        parsedNotify = JSON.parse(notifyData);
    } catch (e) {
        console.error("通知データのパースに失敗しました:", e);
        return;
    }

    const notifyElement = document.createElement("li");

    const timeElement = document.createElement("p");
    timeElement.className = "notification-time";
    timeElement.setAttribute("data-timestamp", parsedNotify.createdAtStr);
    timeElement.textContent = formatRelativeTime(parsedNotify.createdAtStr);

    const msgElement = document.createElement("div");
    msgElement.className = "notification-msg";

    const markElement = document.createElement("p");
    markElement.className = "notification-mark";
    markElement.textContent = "●";

    const urlElement = document.createElement("a");
    urlElement.href = contextPath + "/" + parsedNotify.url;
    urlElement.textContent = parsedNotify.message;

    msgElement.append(markElement, urlElement);
    notifyElement.append(timeElement, msgElement);

    // 「通知はありません」メッセージが存在する場合は削除
    const noNotificationsMessage = document.getElementById(
        "noNotificationsMessage"
    );
    if (noNotificationsMessage) {
        noNotificationsMessage.remove();
    }

    notifyDropdown.prepend(notifyElement); // 新しい通知を先頭に追加

    // 未読通知数を更新
    let currentUnreadCount = parseInt(notifyBadge.innerText || "0");
    currentUnreadCount++;
    updateNotifyBadge(notifyBadge, currentUnreadCount);
}
