package com.example.calendar.service;

import java.sql.SQLException;

import java.time.LocalDateTime; // LocalDateTimeをインポート

import com.example.calendar.dao.GroupInviteDAO;
import com.example.calendar.model.GroupInvitation;

/**
 * グループ招待の応答に関連するビジネスロジックを提供するサービスです。
 * 招待の取得や有効期限の確認などを行います。
 */
public class GroupInviteResponseService {

    // グループ招待データへのアクセスを提供するDAOインスタンス
    private final GroupInviteDAO groupInviteDAO = new GroupInviteDAO();

    /**
     * 指定された招待IDに基づいてグループ招待を取得します。
     * 招待が見つからない場合はRuntimeExceptionをスローします。
     *
     * @param invitationId 取得するグループ招待のID
     * @return 指定されたIDに対応するGroupInvitationオブジェクト
     * @throws RuntimeException グループ招待が見つからない場合、またはDBエラーが発生した場合
     */
    public GroupInvitation getGroupInvitation(int invitationId) {

        try {
            // 招待IDに基づいてグループ招待を検索し、存在しない場合はRuntimeExceptionをスロー
            return groupInviteDAO.findInvitationByInvitationId(invitationId)
                    .orElseThrow(() -> new RuntimeException("グループ招待のデータが取得できませんでした"));

        } catch (SQLException e) {
            // DBエラーが発生した場合はRuntimeExceptionとして再スロー
            throw new RuntimeException("招待データを取得中にDBエラー", e);
        }
    }

    /**
     * 招待が有効期限内であるかを確認します。
     *
     * @param invitation チェックするGroupInvitationオブジェクト
     * @return 招待が有効期限内であればtrue、期限切れであればfalse
     */
    public boolean isInvitationExpired(GroupInvitation invitation) {
        return invitation.getExpiresAt().isBefore(LocalDateTime.now());
    }
}
