// src/main/java/com/example/calendar/service/GroupInviteService.java
package com.example.calendar.service;

import com.example.calendar.dao.GroupInviteDAO;
import com.example.calendar.dao.GroupsDAO;
import com.example.calendar.model.Notification;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * グループ用：招待Service（統合版）
 * 役割：
 * - 招待検索：そのグループに未所属の user_id（完全一致）を探し、0/1件のリストで返す
 * - 招待作成：認可(招待者はメンバー) / 対象未所属 / 重複招待なし を満たす時のみ招待を作成（同一Tx）
 * - 承認/辞退：正当性チェックのうえ状態遷移（同一Tx）
 * - SQLException を Runtime にラップして Controller へ投げる（上位で一括ハンドリング）
 */
public class GroupInviteService {

    private final GroupInviteDAO dao = new GroupInviteDAO();
    private final GroupsDAO groupsDAO = new GroupsDAO();
    private final NotificationService notificationService = new NotificationService();

    /** 検索：完全一致かつ未所属ならその user_id を1件だけ返す（0/1件の List） */
    public List<String> searchByUserIdNotInGroup(int groupId, String userIdExact) {
        if (groupId <= 0)
            throw new IllegalArgumentException("groupId invalid");
        if (userIdExact == null || userIdExact.isBlank())
            throw new IllegalArgumentException("userId required");

        try {
            String hit = dao.findUserIdNotInGroupByExactId(groupId, userIdExact.trim());
            return (hit == null) ? Collections.emptyList() : List.of(hit);
        } catch (SQLException e) {
            throw new RuntimeException("検索中にDBエラー", e);
        }
    }

    /** 招待作成（DAO内Txで一連のチェック＋作成を完結） */
    public void invite(String inviterUserId, int groupId, String invitedUserId) {
        if (inviterUserId == null || inviterUserId.isBlank()) throw new IllegalArgumentException("inviter invalid");
        if (invitedUserId == null || invitedUserId.isBlank()) throw new IllegalArgumentException("invited invalid");
        if (groupId <= 0) throw new IllegalArgumentException("groupId invalid");
        // if (inviterUserId.equals(invitedUserId)) throw new IllegalArgumentException("自分自身は招待できません");

        try {
            int groupInvitationId = dao.inviteTransactional(inviterUserId, groupId, invitedUserId);

            // 通知の作成
            Notification notification = new Notification();
            notification.setUserId(invitedUserId);
            notification.setSenderUserId(inviterUserId);
            notification.setType("GROUP_INVITE");
            String gorupName = groupsDAO.findGroupNameByGroupId(groupId);
            notification.setGroupInvitationId(groupInvitationId); // 取得したIDを設定

            // 通知メッセージの作成
            String notificationMessage = String.format("%sから「%s」への招待が届きました（期限：1週間）", inviterUserId, gorupName);
            notification.setMessage(notificationMessage);
            // 通知登録
            notificationService.createAndSendNotification(notification);
            
        } catch (SQLException e) {
            throw new RuntimeException("招待作成中にDBエラー", e);
        }
    }

    /** 招待承認（DAO内Txで完結） */
    public boolean accept(String invitedUserId, long invitationId) {
        if (invitedUserId == null || invitedUserId.isBlank())
            throw new IllegalArgumentException("user invalid");
        if (invitationId <= 0)
            throw new IllegalArgumentException("invitation invalid");

        try {
            return dao.acceptTransactional(invitedUserId, invitationId);
        } catch (SQLException e) {
            throw new RuntimeException("承認中にDBエラー", e);
        }
    }

    /** 招待辞退（DAO内Txで完結） */
    public boolean reject(String invitedUserId, long invitationId) {
        if (invitedUserId == null || invitedUserId.isBlank())
            throw new IllegalArgumentException("user invalid");
        if (invitationId <= 0)
            throw new IllegalArgumentException("invitation invalid");

        try {
            return dao.rejectTransactional(invitedUserId, invitationId);
        } catch (SQLException e) {
            throw new RuntimeException("辞退中にDBエラー", e);
        }
    }
}
