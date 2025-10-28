package com.example.calendar.service;

import java.sql.SQLException;

import com.example.calendar.dao.UsersDAO;
import com.example.calendar.model.User;
import org.mindrot.jbcrypt.BCrypt;

public class LoginService {
    
    // UsersDAO のインスタンス化
    private final UsersDAO usersDAO = new UsersDAO();

    // ログイン認証処理を行うメソッド
    public User authenticate(String userId, String plainPassword) {
        
        try {
            User user = usersDAO.findByUserId(userId);
        if (user == null) {
            return null;
        }
        // パスワード照合
        String hashedPassword = user.getHashedPassword();
        boolean passwordAuth = BCrypt.checkpw(plainPassword, hashedPassword);

        if (passwordAuth) {
            // 照合成功
            user.setHashedPassword(null);
            return user;
        } else {
            // 照合失敗
            return null;
        }

        } catch (SQLException e) {
            // 業務例外（非チェック例外）に変換して再スロー
            throw new RuntimeException("ユーザー情報取得中にDBエラーが発生しました。", e);
        }
    }
}
