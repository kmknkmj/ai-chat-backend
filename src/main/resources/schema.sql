CREATE TABLE IF NOT EXISTS chat_record (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_message  TEXT         NOT NULL               COMMENT '用户消息',
    ai_reply    TEXT         NOT NULL               COMMENT 'AI回复',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天记录表';
