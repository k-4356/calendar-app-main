// 認証ロジック

package com.example.calendar.service;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import com.example.calendar.dao.UsersDAO;

public class PasswordAuthService {

    // ユーザー情報にアクセスするためのDAOをインスタンス化
    private final UsersDAO usersDao = new UsersDAO();

    public Map<String, String> authenticate(String userId, String email) {
        // エラーを格納するマップを初期化
        Map<String, String> errors = new HashMap<>();

        // フォーム項目の入力チェック
        if (userId.isBlank()) {
            errors.put("user_id", "ユーザーIDを入力してください");
        }
        if (email.isBlank()) {
            errors.put("email", "メールアドレスを入力してください");
        }

        // 入力エラーがない場合のみ、DBとの照合に進む
        if (errors.isEmpty()) {
            try {
                // DAOを使ってユーザーIDとメールアドレスが一致するレコードがあるか確認
                boolean exists = usersDao.checkUserIdAndEmail(userId, email);
                if (!exists) {
                    // 照合失敗時
                    errors.put("auth", "ユーザーIDまたはメールアドレスが正しくありません");
                }
            } catch (SQLException e) {
                // DBアクセス時に例外が発生した場合の処理
                errors.put("auth", "認証中にエラーが発生しました");
            }
        }

        return errors;
    }
}