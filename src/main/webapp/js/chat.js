let socket = null;
const msgInput = document.getElementById("msgInput");
const chatDiv = document.getElementById("chat");
const sendBtn = document.getElementById("sendBtn"); // sendBtnの取得を追加

function createDiv(className) {
    const element = document.createElement("div");
    element.classList.add(className);
    return element;
}

function createMessageElement(messageData, isSystemMessage = false) {
    const messageElement = createDiv("message");
    if (isSystemMessage) {
        messageElement.textContent = messageData;
        messageElement.classList.add("system");
    } else {
        const parsedMessage = JSON.parse(messageData);
        const side = parsedMessage.userId === userId ? "mine" : "other";
        const sideElement = createDiv(side);
        const sideTextElement = createDiv(`${side}-text`);
        const subTextElement = createDiv("sub-text");
        const timeElement = createDiv("time");
        const nameElement = createDiv("name");
        const textElement = createDiv("text");

        timeElement.textContent = parsedMessage.formattedSentAt;
        nameElement.textContent = parsedMessage.userId;
        textElement.textContent = parsedMessage.messageText;

        // 自分のメッセージでない場合のみ名前を追加
        if (parsedMessage.userId !== userId) {
            subTextElement.append(nameElement);
        }
        subTextElement.append(timeElement); // 時間は常に表示

        sideTextElement.append(subTextElement, textElement);
        sideElement.appendChild(sideTextElement);
        messageElement.appendChild(sideElement);
    }
    return messageElement;
}

function addMessage(messageData, isSystemMessage = false) {
    chatDiv.appendChild(createMessageElement(messageData, isSystemMessage));
    chatDiv.scrollTop = chatDiv.scrollHeight;
}

document.addEventListener("DOMContentLoaded", () => {
    const protocol = window.location.protocol === "https:" ? "wss://" : "ws://";
    const host = window.location.host;
    const wsUrl =
        protocol + host + contextPath + "/chat/" + eventId + "/" + userId;

    socket = new WebSocket(wsUrl);

    socket.onopen = () => {
        // 必要に応じてUI要素を有効にする
        // msgInput.disabled = false;
        // sendBtn.disabled = false;
    };

    socket.onmessage = (event) => {
        addMessage(event.data);
    };

    socket.onclose = () => {
        // 必要に応じてUI要素を無効にする
        // msgInput.disabled = true;
        // sendBtn.disabled = true;
    };

    socket.onerror = (err) => {
        addMessage("エラーが発生しました。ページをリロードしてください", true);
        console.error("WebSocketエラー:", err);
    };

    sendBtn.addEventListener("click", sendMessage);

    msgInput.addEventListener("keypress", (e) => {
        if (e.key === "Enter") {
            sendMessage();
        }
    });
});

function sendMessage() {
    const messageText = msgInput.value.trim();
    if (messageText && socket && socket.readyState === WebSocket.OPEN) {
        const messageData = {
            eventId: eventId, // eventIdがどこかで定義されていることを前提とする
            userId: userId, // userIdがどこかで定義されていることを前提とする
            messageText: messageText,
        };
        socket.send(JSON.stringify(messageData));
        msgInput.value = "";
        msgInput.focus();
    }
}
