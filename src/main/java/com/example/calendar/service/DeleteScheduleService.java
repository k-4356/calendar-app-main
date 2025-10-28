package com.example.calendar.service;

import com.example.calendar.dao.EventsDAO;
import java.sql.SQLException;

public class DeleteScheduleService {

    // DAOをフィールドとして保持（依存性注入）することで、テスト容易性とリソース管理を改善
    private final EventsDAO eventsDAO; 

    // コンストラクタでDAOを一度だけ初期化
    public DeleteScheduleService() {
        this.eventsDAO = new EventsDAO(); 
    }

    //
    // 指定されたイベントIDに対応するイベントを削除するメソッド
    //
    // @param eventId 削除するイベントのID
    // @return 削除が成功したか (DBエラーは非チェック例外としてスロー)
    // @throws ScheduleServiceException DBエラーなどの実行時エラー
    //
    public boolean deleteEventById(int eventId) {
        // try-catchブロックでSQLExceptionを捕捉し、非チェック例外に変換する
        try {
            // フィールドのDAOインスタンスを使用して削除処理を実行
            return this.eventsDAO.deleteEvent(eventId); 
        } catch (SQLException e) {
            // データベース固有のチェック例外 (SQLException) を捕捉
            
            // ログ出力 (printStackTraceの代わりに、ロギングフレームワークの使用を推奨)
            e.printStackTrace(); 
            
            // 例外を握りつぶさず、非チェック例外でラップして上位層（Servlet）にスロー
            // これにより、ServletはSQLExceptionではなく、サービス固有のエラーを処理できる
            throw new ScheduleServiceException("予定ID: " + eventId + " の削除中にデータベースエラーが発生しました。", e);
        }
    }

    // サービス層のエラーを抽象化するためのカスタム非チェック例外（RuntimeExceptionを継承）
    // 通常は独立したファイルで定義する
    public static class ScheduleServiceException extends RuntimeException {
        public ScheduleServiceException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}