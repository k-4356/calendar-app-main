package com.example.calendar.service;

import java.sql.SQLException;
import java.util.Optional;

import com.example.calendar.dao.EventsDAO;
import com.example.calendar.model.Event;

// 予定の詳細取得に関するロジックを扱うサービス
public class ScheduleDetailService {

    private final EventsDAO eventsDAO;

    public ScheduleDetailService() {
        this.eventsDAO = new EventsDAO();
    }

    // 指定された event_id の予定の詳細を取得するメソッド
    public Optional<Event> getEventDetail(int eventId) {
        // バリデーションチェック
        if (eventId <= 0) {
            throw new IllegalArgumentException("無効なイベントIDが指定されました。");
        }

        try {
            // DAOを呼び出し、Optional<Event>を受け取る
            return eventsDAO.findEventById(eventId);
        } catch (SQLException e) {
            // DBエラー処理
            System.err.println("イベント詳細取得中にDBエラー: " + e.getMessage());
            throw new RuntimeException("システムリソースへのアクセス中にエラーが発生しました。", e);
        }
    }
}