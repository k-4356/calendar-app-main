-- テストデータ挿入
-- 1. users テーブル
-- userID:testUser1
-- pass: TestUser1
INSERT 
    INTO users(user_id, hashed_password, email) 
    VALUES ('testUser1', '$2a$10$UoMCOLwL6ANLak7he31uJOwiQvhIdVPz8y6wDPoGDKX9ncznJpYNa', 'test@example.com'); 

-- 新しいユーザーを追加
-- userId: testUser2
-- pass: TestUser2
INSERT 
    INTO users(user_id, hashed_password, email) 
    VALUES ('testUser2', '$2a$10$3mnrzKDTYXmGNUHfjA601uPFlkDtF1vs55933GM5oKhVDx5kLvDJS', 'groupMember1@example.com'); 

-- userId: testUser3
-- pass: TestUser3
INSERT 
    INTO users(user_id, hashed_password, email) 
    VALUES ('testUser3', '$2a$10$jygUIebOO5IleP9Rr5.Lv.jptG1k.CKBFJVc6lH07o.o6Yizr4fXq', 'groupMember2@example.com'); 

-- 2. colors テーブル
INSERT 
    INTO colors(hex_code, default_name) 
    VALUES ('#FF0000', 'Red'), 
    ('#00FF00', 'Green'), 
    ('#0000FF', 'Blue'), 
    ('#00FFFF', 'Cyan'), 
    ('#FFFF00', 'Yellow'), 
    ('#FFA500', 'Orange'), 
    ('#FF69B4', 'Pink'), 
    ('#800080', 'Purple'); 

-- 3. priorities テーブル
INSERT 
    INTO priorities(priority_name, priority_level) 
    VALUES ('高', 3), 
    ('中', 2), 
    ('低', 1); 

-- 4. groups テーブル
INSERT 
    INTO groups(group_name) 
    VALUES ('家族'); 

INSERT 
    INTO groups(group_name) 
    VALUES ('友人'); 

-- 5. group_members テーブル
INSERT 
    INTO group_members(group_id, user_id) 
    VALUES ((SELECT group_id FROM groups WHERE group_name = '家族'), 'testUser1'); 

INSERT 
    INTO group_members(group_id, user_id) 
    VALUES ((SELECT group_id FROM groups WHERE group_name = '家族'), 'testUser2'); 

INSERT 
    INTO group_members(group_id, user_id) 
    VALUES ((SELECT group_id FROM groups WHERE group_name = '家族'), 'testUser3'); 

INSERT 
    INTO group_members(group_id, user_id) 
    VALUES ((SELECT group_id FROM groups WHERE group_name = '友人'), 'testUser1'); 

INSERT 
    INTO group_members(group_id, user_id) 
    VALUES ((SELECT group_id FROM groups WHERE group_name = '友人'), 'testUser3');
