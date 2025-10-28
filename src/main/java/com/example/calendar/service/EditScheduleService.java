package com.example.calendar.service;

import java.sql.SQLException;

import com.example.calendar.dao.EventsDAO;
import com.example.calendar.model.Event;

// 予定の編集（更新）に関するビジネスロジックを扱うサービス
public class EditScheduleService {

    private final EventsDAO eventsDAO;

    public EditScheduleService() {
        this.eventsDAO = new EventsDAO();
    }

    // イベント情報を検証し、データベースを更新する
    public boolean updateEvent(Event eventToUpdate) {
        
        // データの整合性チェック
        validateEvent(eventToUpdate);

        try {
            // DAOを呼び出し、DB更新を実行
            boolean success = eventsDAO.updateEvent(eventToUpdate);
            return success;
            
        } catch (SQLException e) {
            // DBエラー処理
            System.err.println("イベント更新中にDBエラー: " + e.getMessage());
            throw new RuntimeException("システムリソースへのアクセス中にエラーが発生しました。", e);
        }
    }
    
    // 更新データの必須項目と整合性を検証する
    private void validateEvent(Event event) {
        // イベントIDの必須チェック
        if (event.getEventId() <= 0) {
            throw new IllegalArgumentException("更新対象の予定IDが不正です。");
        }
        // タイトルの必須チェック
        if (event.getTitle() == null || event.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("予定名は必須です。");
        }
        // 開始日時の必須チェック
        if (event.getStartTime() == null) {
            throw new IllegalArgumentException("開始日時は必須です。");
        }
        // 日時順序のチェック
        if (event.getEndTime() != null && event.getStartTime().isAfter(event.getEndTime())) {
             throw new IllegalArgumentException("開始日時は終了日時よりも前に設定してください。");
        }
    }
}