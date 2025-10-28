package com.example.calendar.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.example.calendar.dao.EventsDAO;
import com.example.calendar.dao.GroupMembersDAO;
import com.example.calendar.model.Event;
import com.example.calendar.model.EventDTO;

// EventServlet.java から呼び出され EventsDAO を呼び出すサービスファイル
public class EventService {

    // EventsDAO をインスタンス化し、コンストラクタで初期化
    private final EventsDAO eventsDAO;
    private final GroupMembersDAO groupMembersDAO;

    public EventService() {
        this.eventsDAO = new EventsDAO();
        this.groupMembersDAO = new GroupMembersDAO();
    }

    // ユーザーIDに紐づいた全ての予定(個人)を取得するメソッド
    public List<Event> getEventList(String userId) {
        // ユーザーIDが null でないか確認
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("ユーザーIDは必須です。");
        }

        try {
            // EventsDAO のメソッドを呼び出しリストを入手
            List<Event> events = eventsDAO.findEventsByUserId(userId);
            return events;
        } catch (SQLException e) {
            // エラーのログを出力
            System.err.println("=== サービス層エラー ===");
            System.err.println("処理: ユーザー(個人)のイベント取得中にDBエラーが発生しました。");
            System.err.println("詳細: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=====================");
            throw new RuntimeException("システムリソースへのアクセス中にエラーが発生しました。", e);
        }
    }

    public List<Event> getGroupEventList(int groupId) {
        if (groupId <= 0) {
            throw new IllegalArgumentException("グループIDが不正です");
        }

        try {
            List<Event> events = eventsDAO.findEventsByGroupId(groupId);
            return events;
        } catch (SQLException e) {
            // エラーのログを出力
            System.err.println("=== サービス層エラー ===");
            System.err.println("処理: グループのイベント取得中にDBエラーが発生しました。");
            System.err.println("詳細: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=====================");
            throw new RuntimeException("システムリソースへのアクセス中にエラーが発生しました。", e);
        }
    }

    // ユーザーIDに紐づいた全ての予定(個人とグループ)を取得するメソッド
    public List<Event> getAllEventsForUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("ユーザーIDは必須です。");
        }

        Set<Event> allEvents = new HashSet<>();

        try {
            // 個人の予定を取得
            allEvents.addAll(getEventList(userId));

            // ユーザーが所属するグループIDを取得
            List<Integer> groupIds = groupMembersDAO.getGroupIdsByUserId(userId);

            // 各グループの予定を取得
            for (int groupId : groupIds) {
                allEvents.addAll(getGroupEventList(groupId));
            }

            return new ArrayList<>(allEvents);
        } catch (SQLException e) {
            System.err.println("=== サービス層エラー ===");
            System.err.println("処理: ユーザーの全イベント取得中にDBエラーが発生しました。");
            System.err.println("詳細: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=====================");
            throw new RuntimeException("システムリソースへのアクセス中にエラーが発生しました。", e);
        } catch (RuntimeException e) {
            System.err.println("=== サービス層エラー ===");
            System.err.println("処理: ユーザーの全イベント取得中にランタイムエラーが発生しました。");
            System.err.println("詳細: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=====================");
            throw e;
        }
    }

    // 直近5件の予定を取得するメソッド（CalendarHomeServletからの呼び出しに対応）
    /**
     * ユーザーに紐づく全ての予定（個人・グループ）の中から、
     * 現在時刻以降の直近5件をDBから取得して返却する。
     * 
     * @param userId ユーザーID
     * @return 直近5件の予定リスト（0件〜5件）
     */
    public List<Event> getUpcomingSchedules(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("ユーザーIDは必須です。");
        }

        try {
            // DAOで実装した直近5件取得メソッドを直接呼び出す
            return eventsDAO.findUpcomingEvents(userId);
        } catch (SQLException e) {
            System.err.println("=== サービス層エラー ===");
            System.err.println("処理: 直近5件のイベント取得中にDBエラーが発生しました。");
            e.printStackTrace();
            throw new RuntimeException("システムリソースへのアクセス中にエラーが発生しました。", e);
        }
    }

    // 指定されたグループの、現在時刻以降の直近5件の予定を取得するメソッド（CalendarHomeServletからの呼び出しに対応）
    /**
     * 特定のグループに紐づく、
     * 現在時刻以降の直近5件の予定をDBから取得して返却する。
     * 
     * @param groupId ユーザーID
     * @return 直近5件の予定リスト（0件〜5件）
     */
    public List<Event> getUpcomingGroupSchedules(int groupId) {
        // 1. 入力チェック: グループIDが不正でないか確認
        if (groupId <= 0) {
            throw new IllegalArgumentException("グループIDは正の整数である必要があります。");
        }

        try {
            // DAOで実装した直近5件取得メソッドを直接呼び出す
            return eventsDAO.findUpcomingGroupEvents(groupId);
        } catch (SQLException e) {
            System.err.println("=== サービス層エラー ===");
            System.err.println("処理: 直近5件のイベント取得中にDBエラーが発生しました。");
            e.printStackTrace();
            throw new RuntimeException("システムリソースへのアクセス中にエラーが発生しました。", e);
        }
    }

    /**
     * eventクラスをapi送信用のeventDTOに変換するメソッド
     * 
     * @param event
     * @return eventDTO
     */
    public EventDTO eventToDTO(Event event, String contextPath) {
        int eventId = event.getEventId();

        EventDTO eventDTO = new EventDTO();
        eventDTO.setId(eventId);
        eventDTO.setTitle(event.getTitle());
        eventDTO.setStart(event.getStartTime());
        eventDTO.setEnd(event.getEndTime());
        eventDTO.setColor(event.getHexCode());
        if (event.getGroupId() != null) {
            int groupId = event.getGroupId();
            eventDTO.setGroupId(groupId);
            eventDTO.setGroupName(event.getGroupName());
            eventDTO.setUrl(contextPath + "/group/event/detail?eventId=" + eventId + "&groupId="
                    + groupId);
        } else {
            eventDTO.setUrl(contextPath + "/event/detail?eventId=" + eventId);
        }
        eventDTO.setDescription(event.getDescription());
        eventDTO.setLocation(event.getLocation());
        eventDTO.setPriority(event.getPriorityName());
        return eventDTO;
    }

    /**
     * Eventクラスのリストをapi送信用のEventDTOのリストに変換するメソッド
     *
     * @param events
     * @param contextPath
     * @return List<EventDTO>
     */
    public List<EventDTO> convertEventsToDTOs(List<Event> events, String contextPath) {
        List<EventDTO> eventDTOs = new ArrayList<>();
        for (Event event : events) {
            eventDTOs.add(eventToDTO(event, contextPath));
        }
        return eventDTOs;
    }
}
