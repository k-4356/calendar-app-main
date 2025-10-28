package com.example.calendar.service;

import java.sql.SQLException;

import com.example.calendar.dao.UsersDAO;
import com.example.calendar.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class RegisterUserService {

    // UsersDAO のインスタンス化
    private final UsersDAO usersDAO = new UsersDAO();

    // バリデーションチェック
    /**
     * パスワードチェックはコントローラで行う
     * @param user
     * @return エラーメッセージのリスト。問題なければ空。
     */
    public List<String> validateRegistrationData(User user) {
        String userId = user.getUserId();
        String email = user.getEmail();
        List<String> errors = new ArrayList<>();

        // ユーザーID
        if (userId == null || userId.isEmpty()) {
            errors.add("ユーザーIDは必須項目です。");
        } else {
            if (userId.length() < 6 || userId.length() > 15) {
                errors.add("ユーザーIDは6文字以上15文字以下で入力してください。");
            }
            Pattern requiredCharsPattern = Pattern.compile("^[a-zA-Z0-9]*[a-zA-Z]+[a-zA-Z0-9]*$");
            if (!requiredCharsPattern.matcher(userId).matches()) {
                errors.add("ユーザーIDは英数字で作成し、英字を1文字以上含めてください。");
            }
        }

        // メールアドレス
        if (email == null || email.isEmpty()) {
            errors.add("メールアドレスは必須項目です。");
        } else {
            if (email.length() < 1 || email.length() > 254) {
                errors.add("メールアドレスは254文字以下で入力してください。");
            }
            Pattern requiredCharsPattern = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$");
            if (!requiredCharsPattern.matcher(email).matches()) {
                errors.add("メールアドレスの形式が正しくありません。");
            }
        }
        return errors;
    }

    /* 確認画面前 */
    /**
     * ユーザーID/Emailの重複チェックを行い、パスワードをハッシュ化して登録準備をする。
     * 
     * @param user
     * @return ステータスコード(0: 成功、1: ID重複、2: Email重複、-1: DBエラー)
     */
    public int validateAndPrepareUser(User user) {
        // 重複チェック
        try {
            if (usersDAO.checkUserIdExists(user.getUserId())) {
                return 1; // ユーザーID重複
            }
            if (usersDAO.checkEmailExists(user.getEmail())) {
                return 2; // email重複
            }
        } catch (SQLException e) {
            // DAOからSQLExceptionが来たらシステムエラーとして処理
            return -1;
        }

        // パスワードハッシュ化
        String plainPassword = user.getPlainPassword(); // ユーザーが入力したパスワード

        // BCryptでハッシュ化
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        user.setHashedPassword(hashedPassword);

        // ユーザーが入力したパスワードを破棄
        user.setPlainPassword(null);
        return 0; // 成功
    }

    /* 確認画面後 */
    /**
     * ハッシュ化済みのデータを使用して、最終的なユーザー登録をデータベースで行う
     * 
     * @param user
     * @return true: 登録成功, false: DBエラーによる登録失敗
     */
    public boolean finalizeRegistration(User user) {
        try {
            // DAOのinsertUserを呼び出し、DBに保存
            return usersDAO.insertUser(user);
        } catch (SQLException e) {
            return false;
        }
    }
}
