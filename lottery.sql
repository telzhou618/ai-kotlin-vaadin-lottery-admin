CREATE DATABASE IF NOT EXISTS `lottery_activity_db`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

-- 抽奖活动表
CREATE TABLE lottery_activity (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    act_name VARCHAR(100) NOT NULL COMMENT '活动名称',
    act_desc VARCHAR(512) NOT NULL COMMENT '活动描述',
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0-未开始,1-进行中,2-已结束',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 奖品表
CREATE TABLE lottery_prize (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_id BIGINT NOT NULL COMMENT '关联活动ID',
    name VARCHAR(100) NOT NULL COMMENT '奖品名称',
    quantity INT NOT NULL COMMENT '总数量',
    remaining INT NOT NULL COMMENT '剩余数量',
    probability DECIMAL(5,4) NOT NULL COMMENT '中奖概率 (0.0001 ～ 1.0000)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 中奖记录表
CREATE TABLE lottery_winning_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_id BIGINT NOT NULL,
    prize_id BIGINT NOT NULL,
    user_identifier VARCHAR(50) NOT NULL COMMENT '用户唯一标识（手机号/ID等）',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0-待发放,1-已发放,2-已失效',
    drawn_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);