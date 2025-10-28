package com.example.calendar.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseUtil {
    private static Properties properties = new Properties();

    // 最初にプロパティファイルからDBのドライバーを読み込む
    static {
        try (InputStream input = DatabaseUtil.class.getClassLoader()
                .getResourceAsStream("database.properties")) {
            if (input != null) {
                properties.load(input);
                Class.forName(properties.getProperty("db.driver"));
                System.out.println("データベース設定が正常に読み込まれました");
            } else {
                throw new RuntimeException("database.properties ファイルが見つかりません");
            }

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("データベース設定の初期化に失敗しました:" + e.getMessage());
            throw new RuntimeException("データベース設定の初期化に失敗しました", e);
        }
    }

    /**
     * DB接続を取得するメソッド
     * 
     * @return Connectionを返す
     * @throws SQLException
     */
    public static Connection getConnection() throws SQLException {
        String url = properties.getProperty("db.url");
        String user = properties.getProperty("db.user");
        String password = properties.getProperty("db.password");

        try {
            Connection connection = DriverManager.getConnection(url, user, password);
            return connection;
        } catch (SQLException e) {
            System.err.println("データベース接続に失敗しました: " + e.getMessage());
            throw e;
        }
    }

    /**
     * SQLエラーをログに出力します
     */
    public static void logSQLError(String operation, SQLException e) {
        System.err.println("=== SQLエラー ===");
        System.err.println("操作: " + operation);
        System.err.println("エラーコード: " + e.getErrorCode());
        System.err.println("SQLState: " + e.getSQLState());
        System.err.println("メッセージ: " + e.getMessage());
        System.err.println("================");
    }

    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            logSQLError("接続テスト", e);
            return false;
        }
    }
}
