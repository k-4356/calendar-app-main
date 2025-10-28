// グループ一覧の情報を取得するDAOを呼び出し、SQLException→RuntimeExceptionに変換

package com.example.calendar.service;

import java.sql.SQLException;
import java.util.List;

import com.example.calendar.dao.GroupMembersDAO;
import com.example.calendar.model.GroupMember;

public class GroupListService {

    private final GroupMembersDAO groupMembersDAO = new GroupMembersDAO();

    public List<GroupMember> getGroupList(String userId) {
        try {
            // DAOを呼び出して結果を返す
            return groupMembersDAO.findGroupInfoByUserId(userId);
        } catch (SQLException e) {
            // ログを出力し、RuntimeExceptionでラップして再スロー
            throw new RuntimeException("グループ一覧の取得中にDBエラーが発生しました。", e);
        }
    }
}
