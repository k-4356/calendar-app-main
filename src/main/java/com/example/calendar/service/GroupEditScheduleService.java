package com.example.calendar.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.example.calendar.dao.EventsDAO;
import com.example.calendar.model.Event;
import com.example.calendar.util.DatabaseUtil;

/**
 * グループ用：予定編集（Service）
 * 役割：
 *  - Controllerから受け取ったイベント情報を検証・更新
 *  - グループ所属メンバー全員が編集できるよう認可処理を実装
 */
public class GroupEditScheduleService {

    private final EventsDAO eventsDAO = new EventsDAO();

    /**
     * グループイベントを更新する。
     * @param event 編集対象のイベント
     * @param userId 実行ユーザーID
     * @param groupId 現在選択中のグループID
     * @return 更新成功なら true
     * @throws ForbiddenException グループメンバーでない、または不正アクセス時
     */
    public boolean updateEvent(Event event, String userId, int groupId)
            throws ForbiddenException {

        if (event == null) throw new IllegalArgumentException("イベント情報が指定されていません。");
        if (userId == null || userId.isEmpty()) throw new IllegalArgumentException("ユーザーIDが不正です。");
        if (groupId <= 0) throw new IllegalArgumentException("グループIDが不正です。");

        try {
            // ① イベントが該当グループのものか確認
            Integer eventGroupId = findEventGroupId(event.getEventId());
            if (eventGroupId == null) {
                throw new ForbiddenException("指定されたイベントが存在しません。");
            }
            if (!eventGroupId.equals(groupId)) {
                throw new ForbiddenException("このイベントは指定されたグループに属していません。");
            }

            // ② 実行ユーザーがそのグループのメンバーか確認
            if (!isGroupMember(userId, groupId)) {
                throw new ForbiddenException("このグループのメンバーではありません。");
            }

            // ③ 権限OKならイベントを更新
            return eventsDAO.updateEvent(event);

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("DB更新中にエラーが発生しました。", e);
        }
    }

    /** イベントIDからグループIDを取得する（DB直参照） */
    private Integer findEventGroupId(int eventId) throws SQLException {
        final String sql = "SELECT group_id FROM events WHERE event_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return (Integer) rs.getObject("group_id");
                }
                return null;
            }
        }
    }

    /** 指定ユーザーがそのグループに所属しているか確認 */
    private boolean isGroupMember(String userId, int groupId) throws SQLException {
        final String sql = "SELECT 1 FROM group_members WHERE user_id = ? AND group_id = ? LIMIT 1";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setInt(2, groupId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** 認可エラー用の例外クラス */
    public static class ForbiddenException extends Exception {
        public ForbiddenException(String message) {
            super(message);
        }
    }
}
