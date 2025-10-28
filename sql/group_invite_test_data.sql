-- テストデータ挿入: グループ招待機能

-- 新しいグループを追加
INSERT INTO groups(group_name) VALUES ('新しいグループA');
INSERT INTO groups(group_name) VALUES ('新しいグループB');
INSERT INTO groups(group_name) VALUES ('新しいグループC');
INSERT INTO groups(group_name) VALUES ('新しいグループD');

-- シナリオ1: 招待待ち (PENDING)
-- testUser2 が testUser1 をグループ '新しいグループA' に招待
INSERT INTO group_invitations(group_id, inviter_user_id, invited_user_id, created_at, status, expires_at)
VALUES (
    (SELECT group_id FROM groups WHERE group_name = '新しいグループA'),
    'testUser2',
    'testUser1',
    NOW(),
    'PENDING',
    NOW() + INTERVAL '7 days'
);
INSERT INTO notifications(user_id, type, message, created_at, sender_user_id, group_invitation_id)
VALUES (
    'testUser1',
    'GROUP_INVITE',
    'testUser2 があなたをグループ「新しいグループA」に招待しました。',
    NOW(),
    'testUser2',
    (SELECT group_invitation_id FROM group_invitations WHERE invited_user_id = 'testUser1' AND group_id = (SELECT group_id FROM groups WHERE group_name = '新しいグループA'))
);

-- シナリオ2: 招待承認済み (ACCEPTED)
-- testUser3 が testUser1 をグループ '新しいグループB' に招待し、testUser1 が承認済み
INSERT INTO group_invitations(group_id, inviter_user_id, invited_user_id, created_at, status, expires_at)
VALUES (
    (SELECT group_id FROM groups WHERE group_name = '新しいグループB'),
    'testUser3',
    'testUser1',
    NOW() - INTERVAL '2 days',
    'ACCEPTED',
    NOW() + INTERVAL '5 days'
);
INSERT INTO group_members(group_id, user_id)
VALUES (
    (SELECT group_id FROM groups WHERE group_name = '新しいグループB'),
    'testUser1'
);
INSERT INTO notifications(user_id, type, message, created_at, sender_user_id, group_invitation_id)
VALUES (
    'testUser1',
    'GROUP_INVITE',
    'testUser3 があなたをグループ「新しいグループB」に招待しました。',
    NOW() - INTERVAL '2 days',
    'testUser3',
    (SELECT group_invitation_id FROM group_invitations WHERE invited_user_id = 'testUser1' AND group_id = (SELECT group_id FROM groups WHERE group_name = '新しいグループB'))
);

-- シナリオ3: 招待拒否 (REJECTED)
-- testUser2 が testUser1 をグループ '新しいグループC' に招待し、testUser1 が拒否済み
INSERT INTO group_invitations(group_id, inviter_user_id, invited_user_id, created_at, status, expires_at)
VALUES (
    (SELECT group_id FROM groups WHERE group_name = '新しいグループC'),
    'testUser2',
    'testUser1',
    NOW() - INTERVAL '3 days',
    'REJECTED',
    NOW() + INTERVAL '4 days'
);
INSERT INTO notifications(user_id, type, message, created_at, sender_user_id, group_invitation_id)
VALUES (
    'testUser1',
    'GROUP_INVITE',
    'testUser2 があなたをグループ「新しいグループC」に招待しました。',
    NOW() - INTERVAL '3 days',
    'testUser2',
    (SELECT group_invitation_id FROM group_invitations WHERE invited_user_id = 'testUser1' AND group_id = (SELECT group_id FROM groups WHERE group_name = '新しいグループC'))
);

-- シナリオ4: 期限切れの招待 (EXPIRED)
-- testUser3 が testUser1 をグループ '新しいグループD' に招待したが、有効期限が切れている
INSERT INTO group_invitations(group_id, inviter_user_id, invited_user_id, created_at, status, expires_at)
VALUES (
    (SELECT group_id FROM groups WHERE group_name = '新しいグループD'),
    'testUser3',
    'testUser1',
    NOW() - INTERVAL '8 days',
    'PENDING', -- 期限切れだがステータスはPENDINGのまま
    NOW() - INTERVAL '1 days' -- 過去の日時
);
INSERT INTO notifications(user_id, type, message, created_at, sender_user_id, group_invitation_id)
VALUES (
    'testUser1',
    'GROUP_INVITE',
    'testUser3 があなたをグループ「新しいグループD」に招待しました。',
    NOW() - INTERVAL '8 days',
    'testUser3',
    (SELECT group_invitation_id FROM group_invitations WHERE invited_user_id = 'testUser1' AND group_id = (SELECT group_id FROM groups WHERE group_name = '新しいグループD'))
);
