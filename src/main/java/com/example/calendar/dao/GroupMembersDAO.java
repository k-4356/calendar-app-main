package com.example.calendar.dao;

import com.example.calendar.util.DatabaseUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.example.calendar.model.GroupMember;

public class GroupMembersDAO {

    public List<Integer> getGroupIdsByUserId(String userId) throws SQLException {
        List<Integer> groupIds = new ArrayList<>();
        String sql = "SELECT group_id FROM group_members WHERE user_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    groupIds.add(rs.getInt("group_id"));
                }
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("GroupMembersDAO: ユーザー所属グループID取得", e);
            throw e; // 再スロー
        }
        return groupIds;
    }

    /**
     * 指定されたイベントIDに関連するグループのメンバー（ユーザーID）のリストを取得します。
     *
     * @param eventId メンバーを取得するイベントのID。
     * @return 指定されたイベントに関連するグループメンバーのユーザーIDのリスト。
     * @throws SQLException データベースアクセスエラーが発生した場合。
     */
    public List<String> findUserIdsByEventId(int eventId) throws SQLException {
        List<String> userIds = new ArrayList<>();
        // イベントIDからgroup_idを取得し、そのgroup_idに属するメンバーのuser_idを取得するSQL
        String sql = """
                SELECT
                        gm.user_id
                    FROM
                        group_members gm
                        JOIN events e
                            ON gm.group_id = e.group_id
                    WHERE
                        e.event_id = ?
                    """;
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, eventId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    userIds.add(rs.getString("user_id"));
                }
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("GroupMembersDAO: イベントIDによるグループメンバーユーザーID取得", e);
            throw e; // 再スロー
        }
        return userIds;
    }

    /**
     * ログインユーザーに関するグループのIDとグループ名のリストを取得します。
     * @param userId グループ情報を取得するためのユーザーID。
     * @return ログインユーザーに関連するグループ情報のリスト。
     * @throws SQLException データベースアクセスエラーが発生した場合。
     */
    public List<GroupMember> findGroupInfoByUserId(String userId) throws SQLException {
        List<GroupMember> groupInfos = new ArrayList<>();
        // user_id から group_id を取得 + 取得した group_id に紐づいた group_name を取得するSQL
        String sql = """
                SELECT
                    gm.group_id, g.group_name
                FROM
                    group_members gm
                JOIN
                    groups g
                ON gm.group_id = g.group_id
                WHERE
                    user_id = ?
                """;
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    groupInfos.add(new GroupMember(
                        rs.getInt("group_id"),
                        rs.getString("group_name"))
                    );    
                } 
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("GroupMembersDAO: ユーザーIDによるグループ一覧取得", e);
            throw e;
        }
        return groupInfos;
    }

    /**
     * グループ作成が行われたとき、グループ作成者がメンバーとして登録されます。
     * @param userId グループを作成したユーザーのID
     * @param groupId 作成されたグループのID
     * @param Connection conn ロールバックをサービスで行うため、引数になっている。
     */
    public int insertGroupMember(Connection conn , String userId, int groupId) throws SQLException {
        String sql = "INSERT INTO group_members (user_id, group_id) VALUES (?, ?)";

        int rowsAffected = 0;
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            pstmt.setInt(2, groupId);

            rowsAffected = pstmt.executeUpdate();
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("GroupMembersDAO: グループ作成者のグループメンバー登録処理", e);
            throw e;
        }
        return rowsAffected;
    }
}
