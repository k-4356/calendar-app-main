package com.example.calendar.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.calendar.util.DatabaseUtil;
import com.example.calendar.model.Event;

public class EventsDAO {
    // ユーザーの予定を取得するSQL文
    private static final String FIND_ALL_EVENTS_BY_USER_ID_SQL = """
            SELECT E.event_id, E.user_id, P.priority_name, P.priority_level, C.hex_code, E.title, E.description, E.location, E.start_time, E.end_time, E.group_id, G.group_name
                FROM events AS E
                LEFT JOIN priorities AS P ON E.priority_id = P.priority_id
                JOIN colors AS C ON E.color_id = C.color_id
                LEFT JOIN groups AS G ON E.group_id = G.group_id
                WHERE E.user_id = ?
                ORDER BY E.start_time ASC
                """;

    //直近5件の個人とグループの予定を取得するためのSQL文
    private static final String FIND_UPCOMING_EVENTS_SQL = """
             SELECT E.event_id, E.user_id, P.priority_name, P.priority_level, C.hex_code, E.title, E.description, E.location, E.start_time, E.end_time, E.group_id, G.group_name
                FROM events AS E
                JOIN priorities AS P ON E.priority_id = P.priority_id
                JOIN colors AS C ON E.color_id = C.color_id
                LEFT JOIN groups AS G ON E.group_id = G.group_id
                WHERE
                    (
                        E.user_id = ?
                        OR
                        E.group_id IN (
                            SELECT group_id FROM group_members WHERE user_id = ?
                        )
                    ) 
                AND E.start_time >= CURRENT_TIMESTAMP
                ORDER BY E.start_time ASC
                LIMIT 5;
                """;
    //特定のグループの直近5件の予定
    private static final String FIND_UPCOMING_GROUP_EVENTS_SQL = """
             SELECT E.event_id, E.user_id, P.priority_name, P.priority_level, C.hex_code, E.title, E.description, E.location, E.start_time, E.end_time, E.group_id, G.group_name
                FROM events AS E
                JOIN priorities AS P ON E.priority_id = P.priority_id
                JOIN colors AS C ON E.color_id = C.color_id
                LEFT JOIN groups AS G ON E.group_id = G.group_id
                WHERE E.group_id = ?
                AND
                E.start_time >= CURRENT_TIMESTAMP
                ORDER BY E.start_time ASC
                LIMIT 5;
                """;
    // ユーザー(個人)の予定を全件取得するメソッド
    public List<Event> findEventsByUserId(String userId)
            throws SQLException {
        List<Event> eventList = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(FIND_ALL_EVENTS_BY_USER_ID_SQL)) {

            // 受け取った user_id を ? にセット
            pstmt.setString(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int eventId = rs.getInt("event_id");
                    String eventUserId = rs.getString("user_id");
                    String priorityName = rs.getString("priority_name");
                    Integer priorityLevel = rs.getObject("priority_level", Integer.class);
                    String hexCode = rs.getString("hex_code");
                    String title = rs.getString("title");
                    String description = rs.getString("description");
                    String location = rs.getString("location");
                    Timestamp ts = rs.getTimestamp("start_time");
                    LocalDateTime startTime = (ts != null) ? ts.toLocalDateTime() : null;
                    Timestamp ts2 = rs.getTimestamp("end_time");
                    LocalDateTime endTime = (ts2 != null) ? ts2.toLocalDateTime() : null;
                    Integer groupId = rs.getObject("group_id", Integer.class);
                    String groupName = rs.getString("group_name");

                    Event events = new Event(eventId, eventUserId, priorityName, priorityLevel, hexCode,
                            title, description, location, startTime, endTime, groupId, groupName);
                    eventList.add(events);
                }
            }
        } catch (SQLException e) {
            // 「EventsDAOのfindEventsByUserIdメソッドで、ユーザーイベントの取得中にエラーが発生した」という意図
            DatabaseUtil.logSQLError("EventsDAO: ユーザーイベント取得", e);
            throw e; // 再スロー
        }
        return eventList;
    }

    /**
     * グループの予定一覧を取得するメソッド
     * 
     * @param groupId グループID
     * @return 予定一覧を返す
     * @throws SQLException
     */
    public List<Event> findEventsByGroupId(int groupId) throws SQLException {
        List<Event> eventList = new ArrayList<>();
        String sql = """
                SELECT
                    e.event_id,
                    e.user_id,
                    p.priority_name,
                    p.priority_level,
                    c.hex_code,
                    e.title,
                    e.description,
                    e.location,
                    e.start_time,
                    e.end_time,
                    e.group_id,
                    G.group_name
                FROM
                    events e
                    LEFT JOIN priorities p
                        ON e.priority_id = p.priority_id
                    JOIN colors c
                        ON e.color_id = c.color_id
                    LEFT JOIN groups AS G
                        ON e.group_id = G.group_id
                WHERE
                    e.group_id = ?
                ORDER BY
                    e.start_time ASC;
                            """;

        try (Connection connection = DatabaseUtil.getConnection();
                PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, groupId);
            try (ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    int eventId = rs.getInt("event_id");
                    String eventUserId = rs.getString("user_id");
                    String priorityName = rs.getString("priority_name");
                    Integer priorityLevel = rs.getObject("priority_level", Integer.class);
                    String hexCode = rs.getString("hex_code");
                    String title = rs.getString("title");
                    String description = rs.getString("description");
                    String location = rs.getString("location");
                    Timestamp ts = rs.getTimestamp("start_time");
                    LocalDateTime startTime = (ts != null) ? ts.toLocalDateTime() : null;
                    Timestamp ts2 = rs.getTimestamp("end_time");
                    LocalDateTime endTime = (ts2 != null) ? ts2.toLocalDateTime() : null;
                    Integer currentGroupId = rs.getObject("group_id", Integer.class); // null許容
                    String groupName = rs.getString("group_name"); // null許容

                    // イベントクラスをインスタンス化し、リストに追加
                    Event events = new Event(eventId, currentGroupId, eventUserId, priorityName, priorityLevel, hexCode,
                            title, description, location, startTime, endTime, groupName);
                    eventList.add(events);
                }
            }
            return eventList;
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("EventsDAO: グループイベント取得", e);
            throw e;
        }

    }
    /**
     * ユーザー個人および所属グループの、現在時刻以降の直近5件の予定を取得するメソッド
     * @param userId ユーザーID
     * @return 0件〜5件のEventオブジェクトのリスト
     */
    public List<Event> findUpcomingEvents(String userId) throws SQLException {
        List<Event> eventList = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(FIND_UPCOMING_EVENTS_SQL)) {

            // SQL中の二つの '?' に同じ user_id をセット
            pstmt.setString(1, userId);
            pstmt.setString(2, userId);
            
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    // ResultSetからデータを取得し、Eventモデルにマッピング
                    int eventId = rs.getInt("event_id");
                    String eventUserId = rs.getString("user_id");
                    String priorityName = rs.getString("priority_name");
                    Integer priorityLevel = rs.getObject("priority_level", Integer.class);
                    String hexCode = rs.getString("hex_code");
                    String title = rs.getString("title");
                    String description = rs.getString("description");
                    String location = rs.getString("location");
                    Timestamp ts = rs.getTimestamp("start_time");
                    LocalDateTime startTime = (ts != null) ? ts.toLocalDateTime() : null;
                    Timestamp ts2 = rs.getTimestamp("end_time");
                    LocalDateTime endTime = (ts2 != null) ? ts2.toLocalDateTime() : null;
                    Integer groupId = rs.getObject("group_id", Integer.class);
                    String groupName = rs.getString("group_name");

                    // Eventコンストラクタを使用してオブジェクトを作成
                    Event event = new Event(eventId, eventUserId, priorityName, priorityLevel, hexCode,
                            title, description, location, startTime, endTime, groupId, groupName);
                    eventList.add(event);
                }
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("EventsDAO: 直近5件イベント取得", e);
            throw e;
        }
        return eventList;
    }

    /**
     * 指定されたグループの、現在時刻以降の直近5件の予定を取得するメソッド
     * @param groupId グループID
     * @return 0件〜5件のEventオブジェクトのリスト
     */
    public List<Event> findUpcomingGroupEvents(int groupId) throws SQLException {
        List<Event> eventList = new ArrayList<>();

        // ここでは FIND_UPCOMING_GROUP_EVENTS_SQL が適切に定義されていると仮定
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(FIND_UPCOMING_GROUP_EVENTS_SQL)) {

            // SQL中の '?' にグループIDをセット
            pstmt.setInt(1, groupId); 
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    // ResultSetからデータを取得し、Eventモデルにマッピング
                    int eventId = rs.getInt("event_id");
                    String eventUserId = rs.getString("user_id");
                    String priorityName = rs.getString("priority_name");
                    Integer priorityLevel = rs.getObject("priority_level", Integer.class);
                    String hexCode = rs.getString("hex_code");
                    String title = rs.getString("title");
                    String description = rs.getString("description");
                    String location = rs.getString("location");
                    
                    // 日時データの変換
                    Timestamp ts = rs.getTimestamp("start_time");
                    LocalDateTime startTime = (ts != null) ? ts.toLocalDateTime() : null;
                    Timestamp ts2 = rs.getTimestamp("end_time");
                    LocalDateTime endTime = (ts2 != null) ? ts2.toLocalDateTime() : null;
                    
                    Integer resultGroupId = rs.getObject("group_id", Integer.class);
                    String groupName = rs.getString("group_name");

                    // Eventコンストラクタを使用してオブジェクトを作成
                    // ※ Eventコンストラクタの引数の並び順は、元のメソッドと同じにしています。
                    Event event = new Event(eventId, eventUserId, priorityName, priorityLevel, hexCode,
                            title, description, location, startTime, endTime, resultGroupId, groupName);
                    eventList.add(event);
                }
            }
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("EventsDAO: 直近5件グループイベント取得", e);
            throw e;
        }
        return eventList;
    }

    // 新規予定（イベント）を登録するメソッド
    public boolean insertEvent(Event event) throws SQLException {
        String sql = """
                    INSERT INTO events (
                        user_id, group_id, priority_id, color_id,
                        title, description, location, start_time, end_time
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, event.getUserId());

            // group_id を正式対応（null の場合は NULL を保存）
            if (event.getGroupId() != null) {
                pstmt.setInt(2, event.getGroupId());
            } else {
                pstmt.setNull(2, java.sql.Types.INTEGER);
            }

            if (event.getPriorityId() != null) {
                pstmt.setInt(3, event.getPriorityId());
            } else {
                pstmt.setNull(3, java.sql.Types.INTEGER);
            }

            pstmt.setInt(4, event.getColorId());
            pstmt.setString(5, event.getTitle());

            // description/location は null 可（空文字は NULL にしたい場合はここで制御）
            if (event.getDescription() != null && !event.getDescription().isEmpty()) {
                pstmt.setString(6, event.getDescription());
            } else {
                pstmt.setNull(6, java.sql.Types.VARCHAR);
            }

            if (event.getLocation() != null && !event.getLocation().isEmpty()) {
                pstmt.setString(7, event.getLocation());
            } else {
                pstmt.setNull(7, java.sql.Types.VARCHAR);
            }

            // start_time を null 安全に登録
            if (event.getStartTime() != null) {
                pstmt.setTimestamp(8, Timestamp.valueOf(event.getStartTime()));
            } else {
                pstmt.setNull(8, java.sql.Types.TIMESTAMP);
            }
            // end_time を null 安全に登録
            if (event.getEndTime() != null) {
                pstmt.setTimestamp(9, Timestamp.valueOf(event.getEndTime()));
            } else {
                pstmt.setNull(9, java.sql.Types.TIMESTAMP);
            }

            int rows = pstmt.executeUpdate();
            return rows == 1; // 1件挿入できたら true
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("EventsDAO: insertEvent", e);
            throw e;
        }
    }


    // 指定された event_id のイベントを削除するメソッド
    public boolean deleteEvent(int eventId) throws SQLException {
        String sql = "DELETE FROM events WHERE event_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, eventId); // ? に eventId をセット

            int rowsAffected = pstmt.executeUpdate(); // 実行して影響を受けた行数を取得

            return rowsAffected == 1; // 1件削除できたら true
        } catch (SQLException e) {
            DatabaseUtil.logSQLError("EventsDAO: deleteEvent", e); // エラーログ出力（任意）
            throw e; // 例外を呼び出し元にスロー
        }
    }

    // 予定の詳細を取得するためのSQL文 (event_idで検索)
    private static final String FIND_EVENT_BY_ID_SQL = """
            SELECT E.event_id, E.user_id, P.priority_name, P.priority_level, C.hex_code, E.title, E.description, E.location, E.start_time, E.end_time,
                   E.priority_id, E.color_id, E.group_id, G.group_name
                FROM events AS E
                LEFT JOIN priorities AS P ON E.priority_id = P.priority_id
                JOIN colors AS C ON E.color_id = C.color_id
                LEFT JOIN groups AS G ON E.group_id = G.group_id
                WHERE E.event_id = ?
                """;
    // 予定を更新するためのSQL文
    private static final String UPDATE_EVENT_SQL = """
            UPDATE events
            SET
                priority_id = ?,
                color_id = ?,
                title = ?,
                description = ?,
                location = ?,
                start_time = ?,
                end_time = ?
            WHERE event_id = ?
            """;

    // 指定された event_id の予定の詳細を取得するメソッド
    public Optional<Event> findEventById(int eventId) throws SQLException {
        // 戻り値のEventオブジェクト
        Event event = null;

        // DB接続とプリペアドステートメントの準備
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(FIND_EVENT_BY_ID_SQL)) {

            // 1. event_id を ? にセット
            pstmt.setInt(1, eventId);

            // SQLの実行
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // DBからの取得結果をEventオブジェクトにマッピング
                    event = new Event(
                            rs.getInt("event_id"), // eventId
                            rs.getString("user_id"), // userId
                            rs.getInt("priority_id"), // priorityId (編集用)
                            rs.getInt("color_id"), // colorId (編集用)
                            rs.getString("title"), // title
                            rs.getString("description"), // description
                            rs.getString("location"), // location
                            rs.getTimestamp("start_time") != null ? rs.getTimestamp("start_time").toLocalDateTime() : null, // startTime
                            rs.getTimestamp("end_time") != null ? rs.getTimestamp("end_time").toLocalDateTime() : null // endTime
                    );
                    // 外部テーブルからの情報もセット (JSPでの詳細表示用)
                    event.setPriorityName(rs.getString("priority_name"));
                    event.setPriorityLevel(rs.getObject("priority_level", Integer.class));
                    event.setHexCode(rs.getString("hex_code"));

                    // group_id / group_name も保持（グループ詳細・認可チェックなどで利用可）
                    event.setGroupId(rs.getObject("group_id", Integer.class));
                    event.setGroupName(rs.getString("group_name"));
                }
            }
        } catch (SQLException e) {
            // エラーログ出力
            DatabaseUtil.logSQLError("EventsDAO: findEventById", e);
            throw e;
        }
        // 予定が見つかれば Optional.of(event)、見つからなければ Optional.empty() を返す
        return Optional.ofNullable(event);
    }

    // イベント情報を更新するメソッド
    public boolean updateEvent(Event event) throws SQLException {
        // DB接続とプリペアドステートメントの準備
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(UPDATE_EVENT_SQL)) {

            // パラメータのセット
            // priority_id
            if (event.getPriorityId() != null) {
                pstmt.setInt(1, event.getPriorityId());
            } else {
                pstmt.setNull(1, java.sql.Types.INTEGER);
            }
            // color_id
            pstmt.setInt(2, event.getColorId());
            // title
            pstmt.setString(3, event.getTitle());
            // description
            pstmt.setString(4, event.getDescription());
            // location
            pstmt.setString(5, event.getLocation());

            // start_time
            if (event.getStartTime() != null) {
                pstmt.setTimestamp(6, Timestamp.valueOf(event.getStartTime()));
            } else {
                pstmt.setNull(6, java.sql.Types.TIMESTAMP);
            }

            // end_time
            if (event.getEndTime() != null) {
                pstmt.setTimestamp(7, Timestamp.valueOf(event.getEndTime()));
            } else {
                pstmt.setNull(7, java.sql.Types.TIMESTAMP);
            }

            // WHERE句の event_id
            pstmt.setInt(8, event.getEventId());

            // SQLの実行と結果の返却
            int rows = pstmt.executeUpdate();
            return rows == 1; // 1件更新できたら true

        } catch (SQLException e) {
            // エラーログ出力
            DatabaseUtil.logSQLError("EventsDAO: updateEvent", e);
            throw e;
        }
    }
}
