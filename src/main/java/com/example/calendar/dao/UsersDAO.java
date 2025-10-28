package com.example.calendar.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.example.calendar.util.DatabaseUtil;
import com.example.calendar.model.User;

public class UsersDAO {

    //ここから下は「アカウント作成」で使用する処理

    // ユーザーIDの重複チェック
    public boolean checkUserIdExists(String userId)
            throws SQLException {
        String userIdSql = "SELECT COUNT(*) FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(userIdSql)) {

            // 受け取った user_id を ? にセット
            pstmt.setString(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            // 「UsersDAO: ID重複チェック中にエラーが発生した」という意図
            DatabaseUtil.logSQLError("UsersDAO: ID重複チェック", e);
            throw e;
        }
        return false; // 重複無し
    }

    // email の重複チェック
    public boolean checkEmailExists(String email)
            throws SQLException {
        String emailSql = "SELECT COUNT(*) FROM users WHERE email = ?";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(emailSql)) {

            // 受け取った email を ? にセット
            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("UsersDAO: email重複チェック", e);
            throw e;
        }
        return false;
    }

    // ユーザーデータをデータベースに保存
    public boolean insertUser(User user)
            throws SQLException {
        // user_id, hashed_password, email をデータベースに保存
        String sql = "INSERT INTO users (user_id, hashed_password, email) VALUES (?, ?, ?)";
        int rowAffected = 0;

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // User オブジェクトから値を取得してセット
            pstmt.setString(1, user.getUserId());
            pstmt.setString(2, user.getHashedPassword());
            pstmt.setString(3, user.getEmail());

            rowAffected = pstmt.executeUpdate();
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("UsersDAO: ユーザー登録", e);
            throw e;
        }
        return rowAffected == 1;
    }


    //ここから下は「ログイン」で使用する処理

    // ユーザーIDを基にユーザーID,パスワードを取得するメソッド
    public User findByUserId(String userId)
            throws SQLException {
        String sql = "SELECT user_id, hashed_password FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // 識別子として true を返す
                    User user = new User(
                        rs.getString("user_id"),
                        rs.getString("hashed_password"),
                        true
                    );
                    return user;
                }
            }
            return null;
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("UsersDAO: ログイン", e);
            throw e;
        }
    }


    // ここから下は「パスワード認証」で使用する処理

    // IDとEmailの一致確認
public boolean checkUserIdAndEmail(String userId, String email) throws SQLException {
    String sql = "SELECT COUNT(*) FROM users WHERE user_id = ? AND email = ?";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, userId);
        pstmt.setString(2, email);
        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
    }
    return false;
}

// パスワード更新
public boolean updatePassword(String userId, String hashedPw) throws SQLException {
    String sql = "UPDATE users SET hashed_password = ?, updated_at = NOW() WHERE user_id = ?";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, hashedPw);
        pstmt.setString(2, userId);
        return pstmt.executeUpdate() == 1;
    }
}


    // ここから下は「アカウント編集」で使用する処理

    // 現在ログイン中のユーザーのメールアドレスを取得
    public String findEmailByUserId(String userId) throws SQLException {
        final String sql = "SELECT email FROM users WHERE user_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // user_idを指定して現在のemailを取得
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("email") : null;
            }

        } catch (SQLException e) {
            DatabaseUtil.logSQLError("UsersDAO: 現在メール取得", e);
            throw e;
        }
    }

    // パスワード照合用：現在のハッシュを取得
    public String findPasswordHashByUserId(String userId) throws SQLException {
        final String sql = "SELECT hashed_password FROM users WHERE user_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // user_idを指定して現在のハッシュ化されたパスワードを取得
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("hashed_password") : null;
            }

        } catch (SQLException e) {
            DatabaseUtil.logSQLError("UsersDAO: パスワードハッシュ取得", e);
            throw e;
        }
    }

    // 他のユーザーが同じメールを使っていないかチェック（本人は除外）
    public boolean isEmailUsedByOther(String email, String selfUserId) throws SQLException {
        final String sql = "SELECT 1 FROM users WHERE email = ? AND user_id <> ? LIMIT 1";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // 自分以外のユーザーで同じメールが存在するか確認
            ps.setString(1, email);
            ps.setString(2, selfUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // 存在すれば true（他人が使用中）
            }

        } catch (SQLException e) {
            DatabaseUtil.logSQLError("UsersDAO: 他者メール重複チェック", e);
            throw e;
        }
    }

    // メールまたはパスワードを更新（パスワードは null なら更新しない）
    public void updateUser(String userId, String email, String newPwHash) throws SQLException {
        final String sqlWithPw = """
            UPDATE users
               SET email = ?, hashed_password = ?, updated_at = NOW()
             WHERE user_id = ?
            """;
        final String sqlNoPw = """
            UPDATE users
               SET email = ?, updated_at = NOW()
             WHERE user_id = ?
            """;

        try (Connection conn = DatabaseUtil.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(newPwHash != null ? sqlWithPw : sqlNoPw)) {
                // パスワードがある場合と無い場合でSQLが変わる
                ps.setString(1, email);
                if (newPwHash != null) {
                    ps.setString(2, newPwHash);
                    ps.setString(3, userId);
                } else {
                    ps.setString(2, userId);
                }
                ps.executeUpdate();
                conn.commit();

            } catch (SQLException e) {
                conn.rollback(); // 失敗時はロールバック
                DatabaseUtil.logSQLError("UsersDAO: アカウント更新", e);
                throw e;

            } finally {
                conn.setAutoCommit(originalAutoCommit);
            }
        }
    }
}