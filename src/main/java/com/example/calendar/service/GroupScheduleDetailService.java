package com.example.calendar.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.example.calendar.dao.EventsDAO;
import com.example.calendar.dao.GroupMembersDAO;
import com.example.calendar.model.Event;

/**
 * グループ予定の詳細取得に関するロジックを扱うサービス
 * 役割：
 *  - 入力検証（eventId / userId / groupId）
 *  - グループ所属チェック（userId が groupId のメンバーであること）
 *  - eventId に紐づく予定を取得
 *  - 取得した予定が指定 groupId のものかを整合チェック
 */
public class GroupScheduleDetailService {

    private final EventsDAO eventsDAO;
    private final GroupMembersDAO groupMembersDAO;

    public GroupScheduleDetailService() {
        this.eventsDAO = new EventsDAO();
        this.groupMembersDAO = new GroupMembersDAO();
    }

    /**
     * グループ用：指定された eventId の予定詳細を取得する。
     * 認可（所属チェック）と整合チェック（そのグループの予定か）込み。
     *
     * @param eventId 表示したい予定ID
     * @param userId  表示要求者のユーザーID（セッション由来）
     * @param groupId 操作対象のグループID（セッション由来）
     * @return Optional<Event>（見つかれば中身あり）
     * @throws ForbiddenException グループ所属でない／該当グループの予定でない場合
     */
    public Optional<Event> getGroupEventDetail(int eventId, String userId, int groupId) {
        // --- 入力バリデーション ---
        if (eventId <= 0) {
            throw new IllegalArgumentException("無効なイベントIDが指定されました。");
        }
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("ユーザーIDが未指定です。");
        }
        if (groupId <= 0) {
            throw new IllegalArgumentException("無効なグループIDが指定されました。");
        }

        try {
            // --- 所属チェック：userId が groupId のメンバーか ---
            List<Integer> joined = groupMembersDAO.getGroupIdsByUserId(userId);
            if (joined == null || joined.stream().noneMatch(id -> id == groupId)) {
                throw new ForbiddenException("このグループに所属していません。");
            }

            // --- 明細を取得 ---
            Optional<Event> opt = eventsDAO.findEventById(eventId);

            // --- 整合チェック：その予定が指定 groupId のものか ---
            if (opt.isPresent()) {
                Event e = opt.get();
                // events.group_id が null の個人予定はグループ画面では参照不可
                if (e.getGroupId() == null || e.getGroupId().intValue() != groupId) {
                    throw new ForbiddenException("この予定は指定したグループのものではありません。");
                }
            }

            return opt;

        } catch (SQLException e) {
            // DBエラーをラップして投げ直す
            System.err.println("イベント詳細取得中にDBエラー: " + e.getMessage());
            throw new RuntimeException("システムリソースへのアクセス中にエラーが発生しました。", e);
        }
    }

    /** 認可／整合エラー用の例外（Controller で 403 に相当） */
    public static class ForbiddenException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        public ForbiddenException(String message) { super(message); }
    }
}
