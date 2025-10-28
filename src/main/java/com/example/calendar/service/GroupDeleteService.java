package com.example.calendar.service;

import java.sql.Connection;
import java.sql.SQLException;

import com.example.calendar.dao.GroupsDAO;
import com.example.calendar.util.DatabaseUtil;

/**
 * グループ削除用サービス
 */
public class GroupDeleteService {

    private final GroupsDAO groupsDAO = new GroupsDAO();

    /**
     * 指定 groupId のグループを関連レコードごと削除する
     * @return true: 削除成功 / false: グループ未存在
     * @throws RuntimeException DBエラー時
     */
    public boolean deleteGroup(int groupId) {
        if (groupId <= 0) throw new IllegalArgumentException("グループIDが不正です。");

        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 存在チェック
                boolean exists = groupsDAO.exists(conn, groupId);
                if (!exists) {
                    conn.rollback();
                    return false;
                }

                // 依存を含め削除
                groupsDAO.deleteGroupCascade(conn, groupId);

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException("グループ削除中にDBエラーが発生しました。", e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB接続に失敗しました。", e);
        }
    }
}
