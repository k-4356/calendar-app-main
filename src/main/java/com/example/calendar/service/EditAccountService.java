package com.example.calendar.service;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import com.example.calendar.dao.UsersDAO;
import org.mindrot.jbcrypt.BCrypt;

/**
 * アカウント編集の業務ロジック
 * - validate : メール形式/重複、新PW入力時は現在PWの照合
 * - apply : DBへ適用（メール更新＋任意でPW更新／Tx）
 */
public class EditAccountService {

    private final UsersDAO usersDao = new UsersDAO();

    private static final Pattern EMAIL_RE = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    private static final Pattern PW_COMPLEXITY_RE = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$");

    /** 入力画面初期表示用：現在のメールを取得 */
    public String findEmailByUserId(String userId) {
        try {
            return usersDao.findEmailByUserId(userId);
        } catch (SQLException e) {
            throw new RuntimeException("メール取得中にエラーが発生しました", e);
        }
    }

    /**
     * パスワードの形式・長さ・複雑性のチェックを行うメソッド
     * @param newPw 新しいパスワード (未入力可)
     * @return エラーメッセージのマップ (エラーがなければ空)
     */
    private Map<String, String> validatePasswordFormat(String newPw) {
        Map<String, String> errors = new HashMap<>();

        if (isBlank(newPw)) {
            return errors; // newPW未入力ならチェック無し
        }

        if (newPw.length() < 8 || newPw.length() > 16) {
                errors.put("newPassword", "新しいパスワードは8文字以上16文字以下で入力してください");
            } else if (!PW_COMPLEXITY_RE.matcher(newPw).matches()) {
                errors.put("newPassword", "新しいパスワードには英小文字、英大文字、数字をそれぞれ1文字以上含めてください");
            }
            return errors;
    }

    /**
     * パスワード関連3項目の入力必須と一致をチェックするメソッド
     * currentPw は常に入力必須
     * newPw または newPwConfirm のどちらかに入力があれば、両方とも必須
     */
    private Map<String, String> validatePasswordInputs(String currentPw, String newPw, String newPwConfirm) {
        Map<String, String> errors = new HashMap<>();
        
        // 現在のパスワードは常に入力必須（セキュリティ対策）
        if (isBlank(currentPw)) {
            errors.put("currentPassword", "現在のパスワードを入力してください");
        }
        
        // 新しいパスワードのいずれか一つでも入力されているかチェック
        boolean anyNewPwFieldIsFilled = !isBlank(newPw) || !isBlank(newPwConfirm);
            
            if (anyNewPwFieldIsFilled) {
            // 新しいパスワードのどちらかに入力があれば、両方とも必須
            if (isBlank(newPw)) {
                errors.put("newPassword", "新しいパスワードを入力してください");
            }
            if (isBlank(newPwConfirm)) {
                errors.put("newPasswordConfirm", "新しいパスワード（確認用）を入力してください");
            }
            
            // 新しいパスワードの一致チェック (両方に値がある場合のみ実行)
            if (!isBlank(newPw) && !isBlank(newPwConfirm) && !newPw.equals(newPwConfirm)) {
                errors.put("newPasswordConfirm", "新しいパスワードと確認用パスワードが一致しません");
            }
        }
        return errors;
    }

    /**
     * メールアドレスの形式・長さのチェックを行うメソッド
     * @param email メールアドレス
     * @return エラーメッセージのマップ (エラーがなければ空)
     */
    private Map<String, String> validateEmailFormat(String email) {
        Map<String, String> errors = new HashMap<>();

        if (isBlank(email)) {
            errors.put("email", "メールアドレスを入力してください");
        } else if (email.length() > 254) {
            errors.put("email", "メールアドレスは254文字以下で入力してください");
        } else if (!EMAIL_RE.matcher(email).matches()) {
            errors.put("email", "メールアドレスの形式が正しくありません");
        }
        return errors;
    }
    
    /**
     * 検証フェーズ (1回目のバリデーション（入力時）)
     * - email: 必須 / 形式 / 重複（本人以外）
     * - newPw: 入力がある場合のみ、長さ / 現在PWの照合（ハッシュ比較）
     */
    public ValidateResult validate(String userId, String email, String currentPw, String newPw, String newPwConfirm) {
        Map<String, String> errors = new HashMap<>();
        
        // バリデーションチェック(email, newPW) + パスワード関連3項目の入力必須/一致チェック
        errors.putAll(validateEmailFormat(email));
        errors.putAll(validatePasswordInputs(currentPw, newPw, newPwConfirm));
        errors.putAll(validatePasswordFormat(newPw));

        // DBアクセスを伴うチェック
        if (!errors.containsKey("email")) { // 形式エラーがなければ重複チェック
            try {
                if (usersDao.isEmailUsedByOther(email, userId)) {
                    errors.put("email", "このメールアドレスは既に使用されています");
                }
            } catch (SQLException e) {
                errors.put("email", "メール重複チェック中にエラーが発生しました");
            }
        }

        if (!errors.containsKey("currentPassword")) {
                try {
                    String currentHash = usersDao.findPasswordHashByUserId(userId);
                    if (currentHash == null || !BCrypt.checkpw(currentPw, currentHash)) {
                        errors.put("currentPassword", "現在のパスワードが正しくありません");
                    }
                } catch (SQLException e) {
                    errors.put("currentPassword", "パスワード照合中にエラーが発生しました");
                }
            
        }

        // エラーがない場合、ハッシュ化を実行
        String newPwHash = null;
        if (errors.isEmpty()) {
            if (!isBlank(newPw)) {
                newPwHash = BCrypt.hashpw(newPw, BCrypt.gensalt());
            }
        }
        return new ValidateResult(errors, email, newPwHash);
    }

    /**
     * - メール重複を再チェック(2回目のバリデーションチェック)、値の更新実行
     * - newPwHash はハッシュ化された値（Hash）で受け取る。
     * - DAO 側で Tx（commit/rollback）
     */
    public void apply(String userId, String email, String newPwHash)
            throws DuplicateEmailException {

        // バリデーションチェック(email)
        Map<String, String> errors = validateEmailFormat(email);

        if (!errors.isEmpty()) {
            // ここでエラーが発生：データ改ざんの可能性あり
            throw new RuntimeException("確認画面から送信されたデータに不正があります。");
        }

        try { // メール重複を再チェック
            if (usersDao.isEmailUsedByOther(email, userId)) {
                throw new DuplicateEmailException();
            }

            // newPwHash が空/blank なら PW は更新しない
            usersDao.updateUser(userId, email, isBlank(newPwHash) ? null : newPwHash);

        } catch (SQLException e) {
            throw new RuntimeException("アカウント情報の更新に失敗しました", e);
        }
    }

    // ===== DTO / 例外 =====
    public record ValidateResult(Map<String, String> errors, String normalizedEmail, String hashedPassword) {
    }

    public static class DuplicateEmailException extends Exception {
        private static final long serialVersionUID = 1L;
    }

    // ===== 小ユーティリティ =====
    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}