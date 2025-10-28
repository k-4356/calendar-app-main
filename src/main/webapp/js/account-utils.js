/**
 * アカウント関連フォームの入力制限ユーティリティ
 */

// 1. 半角英数字（記号なし）に制限する関数
// ユーザーIDなどで利用
function restrictToAlphanumeric(event) {
    // \x20-\x7E は半角文字 (スペースからチルダまで) の範囲。
    // そのうち、英数字と基本的な記号（一部のブラウザで日本語入力になるのを防ぐため）に絞る
    // [^a-zA-Z0-9] は英数字以外
    
    // 全角文字や制御文字（半角英数字以外）を削除
    event.target.value = event.target.value.replace(/[^\x20-\x7E]/g, '');
    
    // 入力後の値に対して、特に英数字以外の半角記号を削除（必要に応じて調整）
    // 今回は、英数字のみを許可する想定で、英数字以外の半角文字を削除
    // \W は英数字とアンダースコア（_）以外の文字にマッチ。
    // \_ を除外するために、[^a-zA-Z0-9] を使うのが確実。
    event.target.value = event.target.value.replace(/[^a-zA-Z0-9]/g, '');
}

// 2. 半角メールアドレス文字に制限する関数
// Emailフィールドで利用
function restrictToEmailCharacters(event) {
    // 半角英数字と、メールアドレスで使用される一般的な記号 (. @ - _ %) 以外を削除
    event.target.value = event.target.value.replace(/[^a-zA-Z0-9\.\@\-\_\%]/g, '');
}

// 3. 半角英数字・記号すべてに制限する関数
// パスワードフィールドで利用
function restrictToAscii(event) {
    // 半角文字 (ASCII文字) 以外（全角文字など）を削除
    event.target.value = event.target.value.replace(/[^\x20-\x7E]/g, '');
}

// 4. すべての対象フォームにイベントリスナーを設定する関数 (オプション)
// 画面ロード時に自動で全てのフィールドに制限を設定する場合に便利
function setupInputRestrictions() {
    // ユーザーIDフィールド (半角英数字)
    const userIdInput = document.getElementById('userId');
    if (userIdInput) {
        userIdInput.addEventListener('input', restrictToAlphanumeric);
    }
    
    // Emailフィールド (半角Email文字)
    const emailInput = document.getElementById('email');
    if (emailInput) {
        emailInput.addEventListener('input', restrictToEmailCharacters);
    }
    
    // パスワードフィールド (半角ASCII文字)
    const passwordInput = document.getElementById('plainPassword');
    if (passwordInput) {
        passwordInput.addEventListener('input', restrictToAscii);
    }
    
    const passwordConfirmInput = document.getElementById('plainPasswordConfirm');
    if (passwordConfirmInput) {
        passwordConfirmInput.addEventListener('input', restrictToAscii);
    }
}

// ページロード完了後に自動で制限を設定
// window.addEventListener('load', setupInputRestrictions);