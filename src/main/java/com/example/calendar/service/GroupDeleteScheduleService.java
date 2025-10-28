package com.example.calendar.service;

import com.example.calendar.dao.EventsDAO;

import java.sql.SQLException;

/**
 * グループ用：予定削除（Service）
 * 役割：
 *  - Controller から受け取った eventId / groupId の妥当性を最終チェック（★ groupId を追加）
 *  - DAO に削除依頼（DBアクセス）
 *  - 削除前に「その eventId が groupId に属するイベントか」を確認（★ 整合チェックを追加）
 *  - SQLException を独自の Runtime 例外にラップして上位へ投げる
 *    → Controller 側で一括ハンドリングしやすくするため
 */
public class GroupDeleteScheduleService {

    private final EventsDAO eventsDAO;

    public GroupDeleteScheduleService() {
        this.eventsDAO = new EventsDAO();
    }

    /**
     * 指定されたイベントIDのレコードを削除する（グループ整合チェック付き）。
     *
     * @param eventId 削除対象のイベントID（正の整数）
     * @param groupId 操作中のグループID（正の整数／セッション由来）
     * @return true: 削除件数1（成功） / false: 対象なし（ID不正等）
     * @throws ForbiddenException         そのグループのイベントではない等の認可/整合エラー
     * @throws ScheduleServiceException   DBアクセス中のエラーを内包した非チェック例外
     */
    public boolean deleteEventById(int eventId, int groupId) {
        // --- (1) 最終バリデーション：0や負数は受け付けない ---
        if (eventId <= 0 || groupId <= 0) {
            throw new IllegalArgumentException("event_id / group_id が不正です");
        }

        try {
            // --- 整合チェック ---
            // DAOは変更しない前提のため、既存の「グループIDで予定一覧取得」を使って
            // この groupId に eventId が含まれているかを確認する
            boolean belongsToGroup = eventsDAO.findEventsByGroupId(groupId)
                    .stream()
                    .anyMatch(ev -> ev.getEventId() == eventId);

            if (!belongsToGroup) {
                // そのグループのイベントでない → 403 相当
                throw new ForbiddenException("このグループのイベントではありません");
            }
            // ---------------------------------------------------------

            // --- チェックOKなら削除実行 ---
            // EventsDAO#deleteEvent は「削除件数が1なら true / 0なら false」を返す想定
            return this.eventsDAO.deleteEvent(eventId);

        } catch (SQLException e) {
            // --- チェック例外をラップして上位に投げる ---
            throw new ScheduleServiceException(
                    "予定ID: " + eventId + " の削除中にデータベースエラーが発生しました。", e);
        }
    }

    /** 認可エラー（403）を表す例外。 */
    public static class ForbiddenException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        public ForbiddenException(String msg) { super(msg); }
    }

    /** サービス層のエラーを表す非チェック例外。 */
    public static class ScheduleServiceException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        public ScheduleServiceException(String message, Throwable cause) { super(message, cause); }
    }
}
