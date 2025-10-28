// 新しいパスワードの入力チェック、ハッシュ化、およびDB更新を行うサービスロジック

package com.example.calendar.service;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import com.example.calendar.dao.UsersDAO;
import org.mindrot.jbcrypt.BCrypt;
import java.util.regex.Pattern;

public class PasswordChangeService {

    private final UsersDAO usersDao = new UsersDAO();

    // (英小文字、英大文字、数字をそれぞれ1文字以上含む)
    private static final Pattern COMPLEXITY_RE = 
        Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$"); 

    public Map<String, String> changePassword(String userId, String newPw, String newPw2) {
        Map<String, String> errors = new HashMap<>();

        // 新しいパスワードの入力チェックと検証
        if (newPw.isBlank() || newPw2.isBlank()) {
            errors.put("password", "パスワードを入力してください");
        } else if (!newPw.equals(newPw2)) {
            errors.put("password", "確認用パスワードが一致しません");
        } else if (newPw.length() < 8 || newPw.length() > 16) {
            errors.put("password", "パスワードは8文字以上16文字以下にしてください");
        } else if (!COMPLEXITY_RE.matcher(newPw).matches()) {
            errors.put("password", "パスワードには英小文字、英大文字、数字をそれぞれ1文字以上含めてください");
        }

        // 入力チェックを通過した場合、DBを更新
        if (errors.isEmpty()) {
            try {
                // BCryptで新しいパスワードをハッシュ化
                String hash = BCrypt.hashpw(newPw, BCrypt.gensalt());
                // DAOを使ってデータベースのパスワードを更新
                usersDao.updatePassword(userId, hash);
            } catch (SQLException e) {
                // DB更新中に例外が発生した場合の処理
                errors.put("global", "パスワード更新中にエラーが発生しました");
            }
        }

        return errors;
    }
}