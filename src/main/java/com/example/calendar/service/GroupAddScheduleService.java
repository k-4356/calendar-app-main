package com.example.calendar.service;

import com.example.calendar.dao.EventsDAO;
import com.example.calendar.model.Event;

import java.sql.SQLException;

/**
 * グループ用：予定追加（Service）
 */
public class GroupAddScheduleService {

    private final EventsDAO eventsDAO = new EventsDAO();

    // 登録処理
    public boolean register(Event event) {
        // 必須項目のバリデーションチェック
        if (event.getGroupId() == null) throw new IllegalArgumentException("group_id が未指定です");
        if (event.getUserId()  == null) throw new IllegalArgumentException("user_id が未指定です");
        if (event.getTitle() == null || event.getTitle().isBlank())
            throw new IllegalArgumentException("タイトルは必須です");
        // 色 (color_id) は、0 を未選択として扱いエラー
        if (event.getColorId() == 0)
            throw new IllegalArgumentException("色は必須です");
        // start_time（スキーマは NOT NULL 想定）
        if (event.getStartTime() == null)
            throw new IllegalArgumentException("開始日時は必須です");

        // DAOへ委譲
        try {
            // DAOを使ってDBへ登録
            return eventsDAO.insertEvent(event);
        } catch (SQLException e) {
            // DBエラー発生時はRuntimeExceptionで上位に通知
            throw new RuntimeException("予定登録中にDBエラーが発生しました", e);
        }
    }
}

