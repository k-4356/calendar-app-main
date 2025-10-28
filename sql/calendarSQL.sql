DROP TABLE IF EXISTS notifications CASCADE; 

DROP TABLE IF EXISTS chats CASCADE; 

DROP TABLE IF EXISTS reminders CASCADE; 

DROP TABLE IF EXISTS todos CASCADE; 

DROP TABLE IF EXISTS events CASCADE; 

DROP TABLE IF EXISTS group_invitations CASCADE; 

DROP TABLE IF EXISTS group_members CASCADE; 

DROP TABLE IF EXISTS notification_settings CASCADE; 

DROP TABLE IF EXISTS user_color_themes CASCADE; 

DROP TABLE IF EXISTS groups CASCADE; 

DROP TABLE IF EXISTS priorities CASCADE; 

DROP TABLE IF EXISTS colors CASCADE; 

DROP TABLE IF EXISTS users CASCADE; 

-- 1. users (ユーザー情報)
CREATE TABLE users( 
    user_id VARCHAR (100) PRIMARY KEY, 
    hashed_password VARCHAR (255) NOT NULL, 
    email VARCHAR (50) NOT NULL UNIQUE, 
    active_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(), -- アカウント作成日時 (DB側で管理しやすいため)
    updated_at TIMESTAMP WITH TIME ZONE         -- アカウント更新日時
); 

-- 2. colors (色コード情報)
CREATE TABLE colors(color_id SERIAL PRIMARY KEY, hex_code VARCHAR (7) NOT NULL UNIQUE, -- 実際のカラーコード格納 (例：#FF0000)
default_name VARCHAR (50) NOT NULL -- アプリ側の色名 (例：Red)
); 

-- 3. priorities (優先度)
CREATE TABLE priorities(priority_id SERIAL PRIMARY KEY, priority_name VARCHAR (50) NOT NULL UNIQUE, -- 例: 高, 中, 低
priority_level INTEGER NOT NULL UNIQUE -- 順序付けのため（例: 3:高, 2:中, 1:低）
)
; 

-- 4. groups (グループ情報)
CREATE TABLE groups(group_id SERIAL PRIMARY KEY, group_name VARCHAR (30) NOT NULL); 

-- 5. notification_settings (通知設定)
CREATE TABLE notification_settings( 
    setting_id SERIAL PRIMARY KEY, 
    user_id VARCHAR (100) NOT NULL UNIQUE, 
    repeat_count INTEGER,                       -- 通知回数 (INT)
    pre_time_offsets VARCHAR (255),             -- 通知時間 (例：30分前等)
    FOREIGN KEY (user_id) REFERENCES users(user_id)
); 

-- 6. group_members (中間テーブル)
CREATE TABLE group_members( 
    group_member_id SERIAL PRIMARY KEY, 
    user_id VARCHAR (100) NOT NULL, 
    group_id INTEGER NOT NULL, 
    FOREIGN KEY (user_id) REFERENCES users(user_id), 
    FOREIGN KEY (group_id) REFERENCES groups(group_id), 
    UNIQUE (user_id, group_id)
); 

-- 7. group_invitations (グループ招待管理)
CREATE TABLE group_invitations( 
    group_invitation_id SERIAL PRIMARY KEY, 
    group_id INTEGER NOT NULL, 
    inviter_user_id VARCHAR (100) NOT NULL,     -- 招待を送ったユーザー
    invited_user_id VARCHAR (100) NOT NULL,     -- 招待されたユーザー
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW() NOT NULL, -- 招待された日時
    status VARCHAR (20) DEFAULT 'PENDING' NOT NULL, -- 承認待ち(PENDING),承認済み(ACCEPTED),拒否(REJECTED)を判別する
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL, -- 招待の有効期限
    FOREIGN KEY (group_id) REFERENCES groups(group_id), 
    FOREIGN KEY (inviter_user_id) REFERENCES users(user_id), 
    FOREIGN KEY (invited_user_id) REFERENCES users(user_id), 
    CONSTRAINT chk_distinct_inviter_invited CHECK (inviter_user_id != invited_user_id)
); 

-- 8. events (カレンダーに関するTABLE)
CREATE TABLE events( 
    event_id SERIAL PRIMARY KEY, 
    group_id INTEGER, 
    user_id VARCHAR (100) NOT NULL, 
    priority_id INTEGER,                        -- 予定の優先順位で使用 (FK)
    color_id INTEGER NOT NULL,                  -- 予定の色(分類分け)に使用 (FK)
    title VARCHAR (255) NOT NULL, 
    description TEXT,                           -- 予定の詳細メモ
    location VARCHAR (255),                     -- 予定の場所 (入力任意)
    start_time TIMESTAMP WITH TIME ZONE NOT NULL, -- 予定の開始時間
    end_time TIMESTAMP WITH TIME ZONE,          -- 予定の終了時間
    FOREIGN KEY (user_id) REFERENCES users(user_id), 
    FOREIGN KEY (group_id) REFERENCES groups(group_id), 
    FOREIGN KEY (priority_id) REFERENCES priorities(priority_id), 
    FOREIGN KEY (color_id) REFERENCES colors(color_id)
); 

-- 9. todos (todo管理TABLE)
CREATE TABLE todos( 
    todo_id SERIAL PRIMARY KEY, 
    user_id VARCHAR (100) NOT NULL, 
    group_id INTEGER, 
    priority_id INTEGER,                        -- 予定の優先順位 (FK)
    color_id INTEGER NOT NULL,                  -- 予定の色(分類分け)に使用 (FK)
    title VARCHAR (255) NOT NULL, 
    description TEXT NOT NULL,                  -- タスクの詳細メモ
    due_date_time TIMESTAMP WITH TIME ZONE NOT NULL, -- 期限日時
    completed_at TIMESTAMP WITH TIME ZONE,      -- 完了日時
    is_completed BOOLEAN DEFAULT FALSE NOT NULL, -- 完了したかどうかのフラグ
    FOREIGN KEY (user_id) REFERENCES users(user_id), 
    FOREIGN KEY (group_id) REFERENCES groups(group_id), 
    FOREIGN KEY (priority_id) REFERENCES priorities(priority_id), 
    FOREIGN KEY (color_id) REFERENCES colors(color_id)
); 

-- 10. reminders (リマインダー)
CREATE TABLE reminders( 
    reminder_id SERIAL PRIMARY KEY, 
    user_id VARCHAR (100) NOT NULL, 
    event_id INTEGER, 
    todo_id INTEGER, 
    title VARCHAR (255) NOT NULL, 
    memo TEXT NOT NULL, 
    remind_at TIMESTAMP WITH TIME ZONE NOT NULL, -- 通知予定日時
    is_sent BOOLEAN DEFAULT FALSE NOT NULL,     -- 送信済みフラグ
    is_skipped BOOLEAN DEFAULT FALSE NOT NULL,  -- スキップフラグ
    FOREIGN KEY (user_id) REFERENCES users(user_id), 
    FOREIGN KEY (event_id) REFERENCES events(event_id) 
        ON 
    DELETE CASCADE, 
    FOREIGN KEY (todo_id) REFERENCES todos(todo_id), 
    CONSTRAINT chk_event_or_todo CHECK (event_id IS NOT NULL OR todo_id IS NOT NULL)
); 

-- 11. chats (予定/ToDoごとのメッセージ履歴)
CREATE TABLE chats( 
    message_id SERIAL PRIMARY KEY, 
    event_id INTEGER NOT NULL, 
    user_id VARCHAR (100) NOT NULL, 
    message_text TEXT, 
    sent_at TIMESTAMP WITH TIME ZONE DEFAULT NOW() NOT NULL, -- 送信日時
    -- 外部キー制約を定義
    FOREIGN KEY (event_id) REFERENCES events(event_id) 
        ON 
    DELETE CASCADE, 
    FOREIGN KEY (user_id) REFERENCES users(user_id)
); 

-- 12. notifications (通知)
CREATE TABLE notifications( 
    notification_id SERIAL PRIMARY KEY, 
    user_id VARCHAR (100) NOT NULL, 
    type VARCHAR (50) NOT NULL,                 -- CHAT、GROUP_INVITE、TODOなど
    message TEXT NOT NULL, 
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW() NOT NULL, 
    is_read BOOLEAN DEFAULT FALSE NOT NULL,     -- 既読
    event_id INTEGER, 
    todo_id INTEGER, 
    group_invitation_id INTEGER, 
    sender_user_id VARCHAR (100) NOT NULL,      -- 送信者
    FOREIGN KEY (user_id) REFERENCES users(user_id), 
    FOREIGN KEY (event_id) REFERENCES events(event_id) 
        ON 
    DELETE CASCADE, 
    FOREIGN KEY (todo_id) REFERENCES todos(todo_id), 
    FOREIGN KEY (group_invitation_id) REFERENCES group_invitations(group_invitation_id), 
    FOREIGN KEY (sender_user_id) REFERENCES users(user_id)
);
