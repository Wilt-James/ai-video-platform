-- HiFly AI 数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS ai_video_platform 
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE ai_video_platform;

-- 用户表
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    email VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    phone VARCHAR(20) COMMENT '手机号',
    avatar_url VARCHAR(500) COMMENT '头像URL',
    credits DECIMAL(10,2) DEFAULT 0.00 COMMENT '算力余额',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '现金余额',
    referral_code VARCHAR(20) UNIQUE COMMENT '推荐码',
    referred_by VARCHAR(20) COMMENT '被谁推荐',
    total_earnings DECIMAL(10,2) DEFAULT 0.00 COMMENT '总收益',
    status ENUM('ACTIVE', 'INACTIVE', 'BANNED') DEFAULT 'ACTIVE' COMMENT '状态',
    role ENUM('USER', 'VIP', 'ADMIN') DEFAULT 'USER' COMMENT '角色',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(45) COMMENT '最后登录IP',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted BOOLEAN DEFAULT FALSE COMMENT '是否删除',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_referral_code (referral_code),
    INDEX idx_referred_by (referred_by)
) COMMENT='用户表';

-- 文案表
CREATE TABLE video_scripts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    original_url TEXT COMMENT '原始视频链接',
    original_content TEXT COMMENT '提取的原始文案',
    rewritten_content TEXT COMMENT 'AI改写后的文案',
    prompt_template TEXT COMMENT '使用的提示词模板',
    type ENUM('DOUYIN', 'KUAISHOU', 'XIAOHONGSHU', 'BILIBILI', 'CUSTOM') NOT NULL COMMENT '文案类型',
    status ENUM('DRAFT', 'PUBLISHED', 'ARCHIVED') DEFAULT 'DRAFT' COMMENT '状态',
    credits_used INT DEFAULT 0 COMMENT '消耗的算力',
    tags TEXT COMMENT '标签',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted BOOLEAN DEFAULT FALSE COMMENT '是否删除',
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_status (status),
    FOREIGN KEY (user_id) REFERENCES users(id)
) COMMENT='视频文案表';

-- 订单表
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    credits_amount INT NOT NULL COMMENT '购买的算力数量',
    payment_method ENUM('ALIPAY', 'WECHAT', 'BANK_CARD') NOT NULL COMMENT '支付方式',
    status ENUM('PENDING', 'PAID', 'CANCELLED', 'REFUNDED') DEFAULT 'PENDING' COMMENT '状态',
    payment_time DATETIME COMMENT '支付时间',
    transaction_id VARCHAR(100) COMMENT '第三方支付交易号',
    referrer_id BIGINT COMMENT '推荐人ID',
    commission_amount DECIMAL(10,2) COMMENT '佣金金额',
    remark TEXT COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted BOOLEAN DEFAULT FALSE COMMENT '是否删除',
    INDEX idx_order_no (order_no),
    INDEX idx_user_id (user_id),
    INDEX idx_referrer_id (referrer_id),
    INDEX idx_status (status),
    FOREIGN KEY (user_id) REFERENCES users(id)
) COMMENT='订单表';

-- 提现表
CREATE TABLE withdrawals (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    withdrawal_no VARCHAR(32) NOT NULL UNIQUE COMMENT '提现单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '提现金额',
    withdrawal_method ENUM('ALIPAY', 'WECHAT', 'BANK_CARD') NOT NULL COMMENT '提现方式',
    account_info VARCHAR(200) NOT NULL COMMENT '提现账户信息',
    status ENUM('PENDING', 'APPROVED', 'REJECTED', 'COMPLETED') DEFAULT 'PENDING' COMMENT '状态',
    processed_time DATETIME COMMENT '处理时间',
    processed_by BIGINT COMMENT '处理人ID',
    remark TEXT COMMENT '备注/拒绝原因',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted BOOLEAN DEFAULT FALSE COMMENT '是否删除',
    INDEX idx_withdrawal_no (withdrawal_no),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    FOREIGN KEY (user_id) REFERENCES users(id)
) COMMENT='提现表';

-- 提示词模板表
CREATE TABLE prompt_templates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '模板名称',
    content TEXT NOT NULL COMMENT '提示词内容',
    description VARCHAR(500) COMMENT '模板描述',
    category ENUM('DOUYIN', 'KUAISHOU', 'XIAOHONGSHU', 'BILIBILI', 'MARKETING', 'EDUCATION', 'ENTERTAINMENT') NOT NULL COMMENT '模板分类',
    is_system BOOLEAN DEFAULT FALSE COMMENT '是否为系统模板',
    is_public BOOLEAN DEFAULT TRUE COMMENT '是否公开',
    created_by BIGINT COMMENT '创建者ID',
    usage_count INT DEFAULT 0 COMMENT '使用次数',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted BOOLEAN DEFAULT FALSE COMMENT '是否删除',
    INDEX idx_category (category),
    INDEX idx_is_public (is_public),
    INDEX idx_created_by (created_by)
) COMMENT='提示词模板表';

-- 视频任务表
CREATE TABLE video_tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    task_id VARCHAR(100) NOT NULL UNIQUE COMMENT '任务ID',
    script TEXT NOT NULL COMMENT '脚本内容',
    voice_id VARCHAR(50) NOT NULL COMMENT '声音ID',
    avatar_id VARCHAR(50) NOT NULL COMMENT '头像ID',
    status ENUM('PROCESSING', 'COMPLETED', 'FAILED') DEFAULT 'PROCESSING' COMMENT '状态',
    video_url TEXT COMMENT '生成的视频URL',
    error_message TEXT COMMENT '错误信息',
    credits_used INT NOT NULL COMMENT '消耗的算力',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted BOOLEAN DEFAULT FALSE COMMENT '是否删除',
    INDEX idx_user_id (user_id),
    INDEX idx_task_id (task_id),
    INDEX idx_status (status),
    FOREIGN KEY (user_id) REFERENCES users(id)
) COMMENT='视频任务表';

-- 插入系统提示词模板
INSERT INTO prompt_templates (name, content, description, category, is_system, is_public) VALUES
('抖音热门文案', '请将以下内容改写成抖音风格的文案，要求：1. 语言简洁有力 2. 富有感染力 3. 容易引起共鸣 4. 适合短视频形式。原文案：{content}', '适用于抖音平台的文案改写', 'DOUYIN', TRUE, TRUE),
('快手真实文案', '请将以下内容改写成快手风格的文案，要求：1. 真实自然 2. 贴近生活 3. 接地气 4. 容易产生共鸣。原文案：{content}', '适用于快手平台的文案改写', 'KUAISHOU', TRUE, TRUE),
('小红书种草文案', '请将以下内容改写成小红书风格的文案，要求：1. 精致美好 2. 干货分享 3. 种草推荐 4. 有品质感。原文案：{content}', '适用于小红书平台的文案改写', 'XIAOHONGSHU', TRUE, TRUE),
('B站有趣文案', '请将以下内容改写成B站风格的文案，要求：1. 有趣好玩 2. 知识性强 3. 社区感浓厚 4. 富有创意。原文案：{content}', '适用于B站平台的文案改写', 'BILIBILI', TRUE, TRUE),
('营销推广文案', '请将以下内容改写成营销推广文案，要求：1. 突出卖点 2. 激发购买欲 3. 制造紧迫感 4. 号召行动。原文案：{content}', '适用于营销推广的文案改写', 'MARKETING', TRUE, TRUE);

-- 创建管理员账户（密码：123456，需要用BCrypt加密）
INSERT INTO users (username, email, password, role, referral_code, credits, balance) VALUES
('admin', 'admin@hifly.cc', '$2a$10$LqZrDmlDLLw1NFtaO4cjqOeEsCsp8vKXpfJSISsbs1PTCJlY4PqT.', 'ADMIN', 'ADMIN001', 1000.00, 1000.00);