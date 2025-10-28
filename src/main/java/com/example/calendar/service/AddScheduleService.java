package com.example.calendar.service; 

import com.example.calendar.dao.EventsDAO;
import com.example.calendar.model.Event;

import java.sql.SQLException;

// 予定登録処理を担当するサービスクラス
public class AddScheduleService {

    private final EventsDAO eventsDAO;

    // コンストラクタでDAOを初期化
    public AddScheduleService() {
        this.eventsDAO = new EventsDAO();
    }

    // 予定をデータベースに登録する
    public void register(Event event) throws IllegalArgumentException,SQLException {
        // データの整合性チェック (EditScheduleServiceのロジックを移植)
        validateEvent(event);
        
        // DB登録を実行
        eventsDAO.insertEvent(event);
    }
    // @param event 登録する予定
    // @return 登録成功: true / 失敗: false
    // @throws SQLException SQLエラー時にスロー
    //public boolean register(Event event) throws SQLException {
    //    return eventsDAO.insertEvent(event);
    //}
    // 新規登録データの必須項目と整合性を検証する (EditScheduleServiceをベースに修正)
    private void validateEvent(Event event) throws IllegalArgumentException {
        
        // イベントIDは新規登録なのでチェック不要
        
        // タイトルの必須チェック
        if (event.getTitle() == null || event.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("予定名は必須です。");
        }
        
        // 開始日時の必須チェック
        if (event.getStartTime() == null) {
            throw new IllegalArgumentException("開始日時は必須です。");
        }
        
        // ★★★ EditScheduleServiceから移植したロジック ★★★
        // 日時順序のチェック: 開始日時は終了日時よりも前でなければならない
        // EditScheduleServiceのロジック: if (event.getEndTime() != null && event.getStartTime().isAfter(event.getEndTime()))
        if (event.getEndTime() != null && event.getStartTime().isAfter(event.getEndTime())) {
            throw new IllegalArgumentException("開始日時は終了日時よりも前に設定してください。");
        }
        // 備考: 終了日時と開始日時が「等しい」場合を許容するかはビジネス要件によりますが、
        // 編集サービスがisAfter()のみでチェックしているため、ここではisEqual()は除外しています。
        // （つまり、同じ時刻の開始と終了はOK）
    }
}
