-- ============================================
-- 剧本杀门店管理系统数据库初始化脚本
-- 数据库: murder_mystery
-- 字符集: utf8mb4
-- 排序规则: utf8mb4_unicode_ci
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS murder_mystery 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

USE murder_mystery;

-- ============================================
-- 1. 剧本表 (script)
-- ============================================
DROP TABLE IF EXISTS script;
CREATE TABLE script (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(200) NOT NULL COMMENT '剧本名称',
    type VARCHAR(50) NOT NULL COMMENT '剧本类型: MURDER_MYSTERY/EMOTIONAL/HORROR/COMEDY/SUSPENSE/FANTASY/HISTORICAL/SCI_FI',
    theme VARCHAR(100) COMMENT '题材',
    player_count_min INT NOT NULL DEFAULT 4 COMMENT '最少玩家人数',
    player_count_max INT NOT NULL DEFAULT 8 COMMENT '最多玩家人数',
    duration INT NOT NULL COMMENT '时长(小时)',
    difficulty INT NOT NULL COMMENT '难度: 1-5',
    dm_required VARCHAR(10) NOT NULL DEFAULT 'YES' COMMENT '是否需要主持人: YES/NO',
    has_npc VARCHAR(10) NOT NULL DEFAULT 'NO' COMMENT '是否有NPC角色: YES/NO',
    plot_summary TEXT COMMENT '剧情简介(富文本,不含剧透)',
    highlights TEXT COMMENT '亮点',
    tear_index INT DEFAULT 0 COMMENT '催泪指数: 0-5',
    horror_index INT DEFAULT 0 COMMENT '恐怖指数: 0-5',
    reasoning_index INT DEFAULT 0 COMMENT '推理指数: 0-5',
    immersion_index INT DEFAULT 0 COMMENT '沉浸指数: 0-5',
    role_descriptions JSON COMMENT '角色简介(JSON数组,不含剧透)',
    publisher VARCHAR(100) COMMENT '发行方',
    price DECIMAL(10,2) COMMENT '购买价格',
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT '状态: AVAILABLE/RETIRED/UNAVAILABLE',
    images JSON COMMENT '封面和场景图(JSON数组)',
    tags JSON COMMENT '标签(JSON数组)',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_player_count (player_count_min, player_count_max),
    INDEX idx_difficulty (difficulty),
    FULLTEXT INDEX idx_name_search (name, theme)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='剧本表';

-- ============================================
-- 2. 剧本机密内容表 (script_secret)
-- ============================================
DROP TABLE IF EXISTS script_secret;
CREATE TABLE script_secret (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    script_id BIGINT NOT NULL COMMENT '剧本ID',
    content LONGTEXT COMMENT '机密内容(富文本): 完整剧情/真相/线索卡/DM手册等',
    type VARCHAR(50) NOT NULL COMMENT '类型: PLOT_REVEAL/CLUE_CARD/DMASTER_GUIDE/EVIDENCE_CARD/CHARACTER_SECRET',
    access_level VARCHAR(20) NOT NULL DEFAULT 'DMASTER' COMMENT '访问级别: DMASTER/FULL_ACCESS',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_script_id (script_id),
    INDEX idx_type (type),
    INDEX idx_access_level (access_level),
    FOREIGN KEY (script_id) REFERENCES script(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='剧本机密内容表';

-- ============================================
-- 3. 门店表 (store)
-- ============================================
DROP TABLE IF EXISTS store;
CREATE TABLE store (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(200) NOT NULL COMMENT '门店名称',
    address VARCHAR(500) COMMENT '地址',
    phone VARCHAR(20) COMMENT '联系电话',
    business_hours VARCHAR(100) COMMENT '营业时间',
    room_count INT DEFAULT 0 COMMENT '房间数量',
    images JSON COMMENT '门店图片(JSON数组)',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE/INACTIVE',
    latitude DECIMAL(10,7) COMMENT '纬度',
    longitude DECIMAL(10,7) COMMENT '经度',
    rating DECIMAL(3,2) DEFAULT 0.00 COMMENT '评分',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_status (status),
    INDEX idx_location (latitude, longitude)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='门店表';

-- ============================================
-- 4. 房间表 (room)
-- ============================================
DROP TABLE IF EXISTS room;
CREATE TABLE room (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    store_id BIGINT NOT NULL COMMENT '门店ID',
    name VARCHAR(100) NOT NULL COMMENT '房间名称',
    theme VARCHAR(100) COMMENT '房间主题装饰风格',
    capacity INT NOT NULL COMMENT '容纳人数',
    supported_script_types JSON COMMENT '适合的剧本类型(JSON数组)',
    equipment JSON COMMENT '设备(JSON数组: 投影/音响/烟雾机/灯光等)',
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT '状态: AVAILABLE/MAINTENANCE/OCCUPIED',
    images JSON COMMENT '房间图片(JSON数组)',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_store_id (store_id),
    INDEX idx_status (status),
    INDEX idx_capacity (capacity),
    FOREIGN KEY (store_id) REFERENCES store(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='房间表';

-- ============================================
-- 5. 主持人表 (dm)
-- ============================================
DROP TABLE IF EXISTS dm;
CREATE TABLE dm (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    store_id BIGINT NOT NULL COMMENT '门店ID',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) COMMENT '电话',
    specialties JSON COMMENT '擅长剧本类型(JSON数组)',
    experience TEXT COMMENT '经验描述',
    rating DECIMAL(3,2) DEFAULT 0.00 COMMENT '评分',
    total_sessions INT DEFAULT 0 COMMENT '主持场次总数',
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT '状态: AVAILABLE/BUSY/OFF_DUTY',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_store_id (store_id),
    INDEX idx_status (status),
    INDEX idx_rating (rating),
    FOREIGN KEY (store_id) REFERENCES store(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='主持人表';

-- ============================================
-- 6. 游戏场次表 (game_session)
-- ============================================
DROP TABLE IF EXISTS game_session;
CREATE TABLE game_session (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    store_id BIGINT NOT NULL COMMENT '门店ID',
    room_id BIGINT COMMENT '房间ID',
    script_id BIGINT NOT NULL COMMENT '剧本ID',
    session_date DATE NOT NULL COMMENT '场次日期',
    start_time TIME NOT NULL COMMENT '开始时间',
    end_time TIME NOT NULL COMMENT '结束时间',
    dm_id BIGINT COMMENT '主持人ID',
    player_count INT NOT NULL DEFAULT 0 COMMENT '玩家人数',
    price_per_player DECIMAL(10,2) NOT NULL COMMENT '单人价格',
    total_price DECIMAL(10,2) COMMENT '总价',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/CONFIRMED/IN_PROGRESS/COMPLETED/CANCELLED',
    notes TEXT COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_store_id (store_id),
    INDEX idx_room_id (room_id),
    INDEX idx_script_id (script_id),
    INDEX idx_dm_id (dm_id),
    INDEX idx_session_date (session_date),
    INDEX idx_status (status),
    FOREIGN KEY (store_id) REFERENCES store(id),
    FOREIGN KEY (room_id) REFERENCES room(id),
    FOREIGN KEY (script_id) REFERENCES script(id),
    FOREIGN KEY (dm_id) REFERENCES dm(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='游戏场次表';

-- ============================================
-- 7. 玩家预约表 (player_booking)
-- ============================================
DROP TABLE IF EXISTS player_booking;
CREATE TABLE player_booking (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    session_id BIGINT NOT NULL COMMENT '场次ID',
    player_id BIGINT COMMENT '玩家用户ID',
    player_name VARCHAR(100) NOT NULL COMMENT '玩家姓名',
    player_phone VARCHAR(20) NOT NULL COMMENT '玩家电话',
    character_assigned VARCHAR(100) COMMENT '分配的角色',
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED' COMMENT '状态: CONFIRMED/CHECKED_IN/CANCELLED/NO_SHOW',
    paid_amount DECIMAL(10,2) COMMENT '支付金额',
    paid_at DATETIME COMMENT '支付时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_session_id (session_id),
    INDEX idx_player_id (player_id),
    INDEX idx_player_phone (player_phone),
    INDEX idx_status (status),
    FOREIGN KEY (session_id) REFERENCES game_session(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='玩家预约表';

-- ============================================
-- 8. 公开拼场表 (open_table)
-- ============================================
DROP TABLE IF EXISTS open_table;
CREATE TABLE open_table (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    session_id BIGINT COMMENT '关联的场次ID',
    store_id BIGINT NOT NULL COMMENT '门店ID',
    script_id BIGINT NOT NULL COMMENT '剧本ID',
    session_date DATE NOT NULL COMMENT '场次日期',
    start_time TIME NOT NULL COMMENT '计划开始时间',
    current_players INT NOT NULL DEFAULT 0 COMMENT '已拼人数',
    needed_players INT NOT NULL DEFAULT 4 COMMENT '还需人数',
    price_per_player DECIMAL(10,2) NOT NULL COMMENT '单人价格',
    status VARCHAR(20) NOT NULL DEFAULT 'RECRUITING' COMMENT '状态: RECRUITING/FULL/CANCELLED/STARTED',
    description TEXT COMMENT '组局说明',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_session_id (session_id),
    INDEX idx_store_id (store_id),
    INDEX idx_script_id (script_id),
    INDEX idx_session_date (session_date),
    INDEX idx_status (status),
    FOREIGN KEY (session_id) REFERENCES game_session(id),
    FOREIGN KEY (store_id) REFERENCES store(id),
    FOREIGN KEY (script_id) REFERENCES script(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公开拼场表';

-- ============================================
-- 9. 剧本评价表 (script_review)
-- ============================================
DROP TABLE IF EXISTS script_review;
CREATE TABLE script_review (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    script_id BIGINT NOT NULL COMMENT '剧本ID',
    player_id BIGINT NOT NULL COMMENT '玩家ID',
    rating INT NOT NULL COMMENT '总体评分: 1-5',
    dimensions JSON COMMENT '四维度评分(JSON: {plot:5,immersion:4,reasoning:3,fun:5})',
    content TEXT COMMENT '评价内容',
    has_spoiler VARCHAR(10) NOT NULL DEFAULT 'NO' COMMENT '是否含剧透: YES/NO',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_script_id (script_id),
    INDEX idx_player_id (player_id),
    INDEX idx_rating (rating),
    INDEX idx_has_spoiler (has_spoiler),
    FOREIGN KEY (script_id) REFERENCES script(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='剧本评价表';

-- ============================================
-- 10. 门店营收表 (store_revenue)
-- ============================================
DROP TABLE IF EXISTS store_revenue;
CREATE TABLE store_revenue (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    store_id BIGINT NOT NULL COMMENT '门店ID',
    date DATE NOT NULL COMMENT '日期',
    script_sales DECIMAL(12,2) DEFAULT 0.00 COMMENT '剧本收入',
    room_fee DECIMAL(12,2) DEFAULT 0.00 COMMENT '房间费',
    dm_fee DECIMAL(12,2) DEFAULT 0.00 COMMENT '主持费',
    other_income DECIMAL(12,2) DEFAULT 0.00 COMMENT '其他收入',
    total_revenue DECIMAL(12,2) DEFAULT 0.00 COMMENT '总营收',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE INDEX uk_store_date (store_id, date),
    INDEX idx_store_id (store_id),
    INDEX idx_date (date),
    FOREIGN KEY (store_id) REFERENCES store(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='门店营收表';

-- ============================================
-- 初始化数据
-- ============================================

-- 插入示例门店
INSERT INTO store (name, address, phone, business_hours, room_count, status, rating) VALUES
('迷雾探案馆', '北京市朝阳区建国路88号', '010-12345678', '10:00-22:00', 5, 'ACTIVE', 4.8),
('推理空间', '上海市徐汇区淮海中路1288号', '021-87654321', '11:00-23:00', 8, 'ACTIVE', 4.5),
('梦境剧本杀', '广州市天河区天河路385号', '020-11112222', '10:00-24:00', 6, 'ACTIVE', 4.6);

-- 插入示例房间
INSERT INTO room (store_id, name, theme, capacity, status) VALUES
(1, '古风厅', '中国古风', 8, 'AVAILABLE'),
(1, '恐怖间', '暗黑恐怖', 6, 'AVAILABLE'),
(1, '现代房', '简约现代', 5, 'AVAILABLE'),
(2, '民国风', '民国复古', 7, 'AVAILABLE'),
(2, '科幻室', '未来科技', 6, 'MAINTENANCE'),
(3, '童话屋', '梦幻童话', 5, 'AVAILABLE');

-- 插入示例DM
INSERT INTO dm (store_id, name, phone, experience, rating, total_sessions, status) VALUES
(1, '老王', '13800138001', '5年主持经验，擅长恐怖本和情感本', 4.9, 200, 'AVAILABLE'),
(1, '小明', '13800138002', '2年经验，新人友好', 4.5, 80, 'AVAILABLE'),
(2, '阿杰', '13800138003', '3年经验，推理本专家', 4.7, 150, 'BUSY'),
(3, '小李', '13800138004', '4年经验，情感本专业户', 4.8, 180, 'AVAILABLE');

-- 插入示例剧本
INSERT INTO script (name, type, theme, player_count_min, player_count_max, duration, difficulty, 
    dm_required, has_npc, plot_summary, highlights, tear_index, horror_index, reasoning_index, immersion_index,
    publisher, price, status, tags) VALUES
('死者在幻夜中醒来', 'MURDER_MYSTERY', '日式推理', 6, 7, 6, 4, 'YES', 'NO', 
    '一个关于记忆与谎言的故事，玩家需要在幻象中寻找真相...',
    '多重反转,日式恐怖,硬核推理', 2, 4, 5, 4,
    '灰烬工作室', 128.00, 'AVAILABLE', '["硬核","日式","烧脑"]'),

('告别诗', 'EMOTIONAL', '现代校园', 6, 6, 4, 2, 'YES', 'NO',
    '关于青春、遗憾与告别的故事，三个不同的家庭，三段相似的人生...',
    '情感哭哭本,校园题材,BE美学', 5, 0, 2, 5,
    'D&M工作室', 98.00, 'AVAILABLE', '["情感","校园","哭哭"]'),

('病娇男孩的精分日记', 'HORROR', '心理恐怖', 7, 7, 5, 3, 'YES', 'YES',
    '七个我，一个星期。当所有的我开始消失，真相逐渐浮出水面...',
    '心理恐惧,细思极恐,NPC演绎', 2, 5, 3, 5,
    '鑫梦工作室', 138.00, 'AVAILABLE', '["恐怖","心理","演绎"]'),

('来电', 'COMEDY', '现代诈骗', 6, 6, 4, 1, 'YES', 'NO',
    '一群骗子的故事，反转反转再反转...',
    '欢乐机制,反转不断,新手友好', 1, 0, 1, 4,
    '剧堆工作室', 88.00, 'AVAILABLE', '["欢乐","机制","新手"]');

-- 插入示例剧本机密内容
INSERT INTO script_secret (script_id, content, type, access_level) VALUES
(1, '【完整剧情】\n\n其实所有的一切都是一场催眠实验...\n\n【真相】\n\n凶手是XXX，动机是...\n\n【关键线索】\n\n线索卡35号证明了...', 'PLOT_REVEAL', 'FULL_ACCESS'),
(1, '【DM手册】\n\n第一阶段：引导玩家发现XXX\n\n第二阶段：触发关键线索...', 'DMASTER_GUIDE', 'DMASTER'),
(1, '【线索卡1】\n\n内容：XXX的日记本上写着...\n\n【线索卡2】\n\n内容：床头柜上有一杯...', 'CLUE_CARD', 'FULL_ACCESS'),
(2, '【完整剧情】\n\n其实所有人都已经死了，这是一场追悼会...\n\n【真相】\n\n男主角早就知道女主角的病情...', 'PLOT_REVEAL', 'FULL_ACCESS'),
(3, '【完整剧情】\n\n七个我其实是七个人格...\n\n【真相】\n\n真正的操控者是...', 'PLOT_REVEAL', 'FULL_ACCESS'),
(4, '【DM手册】\n\n注意：第一个反转要在XX时间点触发...\n\n第二个反转要隐藏在...', 'DMASTER_GUIDE', 'DMASTER');

-- 插入示例拼场
INSERT INTO open_table (store_id, script_id, session_date, start_time, 
    current_players, needed_players, price_per_player, status, description) VALUES
(1, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '14:00:00', 3, 4, 128.00, 'RECRUITING', '硬核玩家来！不挂机！'),
(1, 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '19:00:00', 2, 4, 98.00, 'RECRUITING', '可以带纸巾的那种'),
(2, 3, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '20:00:00', 5, 2, 138.00, 'RECRUITING', '心理素质好的来，真的很恐怖'),
(3, 4, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '15:00:00', 6, 0, 88.00, 'FULL', '欢乐局已满');

-- 插入示例评价
INSERT INTO script_review (script_id, player_id, rating, dimensions, content, has_spoiler) VALUES
(1, 1001, 5, '{"plot":5,"immersion":4,"reasoning":5,"fun":4}', '太精彩了！多重反转根本想不到，DM控场也很棒。', 'NO'),
(1, 1002, 4, '{"plot":4,"immersion":5,"reasoning":4,"fun":3}', '推理难度适中，就是有点太绕了，不过整体体验很好。', 'NO'),
(2, 1003, 5, '{"plot":5,"immersion":5,"reasoning":2,"fun":3}', '哭死了！建议带两包纸巾，DM很会带动情绪。', 'NO'),
(3, 1004, 4, '{"plot":4,"immersion":5,"reasoning":3,"fun":4}', '真的很恐怖，NPC演绎很到位，吓到我好几次。', 'NO'),
(4, 1005, 5, '{"plot":4,"immersion":4,"reasoning":2,"fun":5}', '太欢乐了！反转一个接一个，全程笑不停，新手友好。', 'NO');
