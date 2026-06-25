-- =====================================================
-- 创新创业学院学科竞赛获奖管理系统 - 初始化数据
-- =====================================================
-- 密码说明：所有初始密码均为 123456
-- BCrypt Hash: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH
-- 生成方式：使用 BCryptPasswordEncoder.encode("123456")

-- 清空现有数据（可选，生产环境慎用）
-- DELETE FROM review_record;
-- DELETE FROM award_member;
-- DELETE FROM award_submission;
-- DELETE FROM competition_year;
-- DELETE FROM competition;
-- DELETE FROM sys_file;
-- DELETE FROM teacher_profile;
-- DELETE FROM student_profile;
-- DELETE FROM sys_user;

-- =====================================================
-- 1. 插入管理员账号
-- =====================================================
INSERT INTO sys_user (username, password_hash, role, enabled, created_at, updated_at)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKhvKm7y', 'ADMIN', 1, NOW(), NOW());

-- =====================================================
-- 2. 插入审核教师账号
-- =====================================================
INSERT INTO sys_user (username, password_hash, role, enabled, created_at, updated_at)
VALUES ('teacher001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKhvKm7y', 'REVIEWER', 1, NOW(), NOW());

SET @teacher_user_id = LAST_INSERT_ID();

INSERT INTO teacher_profile (user_id, teacher_no, name, college, title, major, created_at, updated_at)
VALUES (@teacher_user_id, 'T20200001', '张教授', '人工智能学院（大数据产业学院）', '教授', '计算机科学与技术', NOW(), NOW());

INSERT IGNORE INTO sys_guidance_teacher (teacher_name, college, sort, enabled, created_at, updated_at) VALUES
('张教授', '人工智能学院（大数据产业学院）', 1, 1, NOW(), NOW()),
('王教授', '数学学院', 2, 1, NOW(), NOW()),
('刘教授', '人工智能学院（大数据产业学院）', 3, 1, NOW(), NOW()),
('陈教授', '人文与传播学院', 4, 1, NOW(), NOW());

-- =====================================================
-- 3. 插入学生账号
-- =====================================================
INSERT INTO sys_user (username, password_hash, role, enabled, created_at, updated_at)
VALUES ('student001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKhvKm7y', 'STUDENT', 1, NOW(), NOW());

SET @student_user_id = LAST_INSERT_ID();

INSERT INTO student_profile (user_id, student_no, name, college, major, enrollment_year, id_card_no, bank_card_no, created_at, updated_at)
VALUES (@student_user_id, '2021001001', '李明', '人工智能学院（大数据产业学院）', '计算机科学与技术', 2021, '110101200001011234', '6222021234567890123', NOW(), NOW());

-- =====================================================
-- 字典基础数据
-- =====================================================
INSERT IGNORE INTO sys_dict_type (type_code, type_name, enabled, created_at, updated_at) VALUES
('AWARD_LEVEL', '获奖等级', 1, NOW(), NOW()),
('AWARD_CATEGORY', '获奖类别', 1, NOW(), NOW()),
('FORM_TYPE', '竞赛形式', 1, NOW(), NOW()),
('SUBMISSION_STATUS', '申报状态', 1, NOW(), NOW());

INSERT IGNORE INTO sys_dict_item (type_code, item_code, item_name, sort, enabled, created_at, updated_at) VALUES
('AWARD_LEVEL', 'SPECIAL', '特等奖', 1, 1, NOW(), NOW()),
('AWARD_LEVEL', 'FIRST', '一等奖', 2, 1, NOW(), NOW()),
('AWARD_LEVEL', 'SECOND', '二等奖', 3, 1, NOW(), NOW()),
('AWARD_LEVEL', 'THIRD', '三等奖', 4, 1, NOW(), NOW()),
('AWARD_LEVEL', 'EXCELLENT', '优秀奖', 5, 1, NOW(), NOW()),
('AWARD_CATEGORY', 'NATIONAL', '国家级', 1, 1, NOW(), NOW()),
('AWARD_CATEGORY', 'PROVINCIAL', '省级', 2, 1, NOW(), NOW()),
('AWARD_CATEGORY', 'SCHOOL', '校级', 3, 1, NOW(), NOW()),
('FORM_TYPE', 'PERSONAL', '个人赛', 1, 1, NOW(), NOW()),
('FORM_TYPE', 'TEAM', '团队赛', 2, 1, NOW(), NOW()),
('SUBMISSION_STATUS', '0', '草稿', 1, 1, NOW(), NOW()),
('SUBMISSION_STATUS', '1', '已提交', 2, 1, NOW(), NOW()),
('SUBMISSION_STATUS', '2', '已通过', 3, 1, NOW(), NOW()),
('SUBMISSION_STATUS', '3', '已驳回', 4, 1, NOW(), NOW());

-- =====================================================
-- 学院与专业主数据
-- =====================================================
INSERT INTO sys_college (id, college_name, sort, enabled, created_at, updated_at) VALUES
(1, '马克思主义学院', 1, 1, NOW(), NOW()),
(2, '社会治理学院', 2, 1, NOW(), NOW()),
(3, '人文与传播学院', 3, 1, NOW(), NOW()),
(4, '外国语学院', 4, 1, NOW(), NOW()),
(5, '数学学院', 5, 1, NOW(), NOW()),
(6, '物理学院', 6, 1, NOW(), NOW()),
(7, '化学与生命科学学院', 7, 1, NOW(), NOW()),
(8, '体育科学学院', 8, 1, NOW(), NOW()),
(9, '音乐学院', 9, 1, NOW(), NOW()),
(10, '美术学院', 10, 1, NOW(), NOW()),
(11, '管理学院', 11, 1, NOW(), NOW()),
(12, '人工智能学院（大数据产业学院）', 12, 1, NOW(), NOW()),
(13, '教育科学与技术学院', 13, 1, NOW(), NOW()),
(14, '地理科学系', 14, 1, NOW(), NOW());

INSERT INTO sys_major (college_id, major_name, sort, enabled, created_at, updated_at) VALUES
(1, '思想政治教育', 1, 1, NOW(), NOW()),
(2, '社会工作', 1, 1, NOW(), NOW()),
(3, '汉语言文学', 1, 1, NOW(), NOW()),
(3, '汉语国际教育', 2, 1, NOW(), NOW()),
(3, '网络与新媒体', 3, 1, NOW(), NOW()),
(3, '历史学', 4, 1, NOW(), NOW()),
(3, '新闻学', 5, 1, NOW(), NOW()),
(4, '英语', 1, 1, NOW(), NOW()),
(4, '日语', 2, 1, NOW(), NOW()),
(5, '数学与应用数学', 1, 1, NOW(), NOW()),
(5, '应用统计学', 2, 1, NOW(), NOW()),
(6, '物理学', 1, 1, NOW(), NOW()),
(6, '电子科学与技术', 2, 1, NOW(), NOW()),
(6, '电子信息科学与技术', 3, 1, NOW(), NOW()),
(7, '化学', 1, 1, NOW(), NOW()),
(7, '应用化学', 2, 1, NOW(), NOW()),
(7, '生物科学', 3, 1, NOW(), NOW()),
(7, '食品科学与工程', 4, 1, NOW(), NOW()),
(7, '食品营养与检验教育', 5, 1, NOW(), NOW()),
(8, '体育教育', 1, 1, NOW(), NOW()),
(8, '休闲体育', 2, 1, NOW(), NOW()),
(9, '音乐学', 1, 1, NOW(), NOW()),
(9, '音乐表演', 2, 1, NOW(), NOW()),
(10, '美术学', 1, 1, NOW(), NOW()),
(10, '书法学', 2, 1, NOW(), NOW()),
(10, '摄影', 3, 1, NOW(), NOW()),
(10, '环境设计', 4, 1, NOW(), NOW()),
(10, '产品设计', 5, 1, NOW(), NOW()),
(11, '会计学', 1, 1, NOW(), NOW()),
(11, '旅游管理', 2, 1, NOW(), NOW()),
(11, '酒店管理', 3, 1, NOW(), NOW()),
(11, '市场营销', 4, 1, NOW(), NOW()),
(12, '计算机科学与技术', 1, 1, NOW(), NOW()),
(12, '数据科学与大数据技术', 2, 1, NOW(), NOW()),
(12, '大数据管理与应用', 3, 1, NOW(), NOW()),
(13, '学前教育', 1, 1, NOW(), NOW()),
(13, '小学教育', 2, 1, NOW(), NOW()),
(13, '教育技术学', 3, 1, NOW(), NOW()),
(13, '应用心理学', 4, 1, NOW(), NOW()),
(14, '地理科学', 1, 1, NOW(), NOW());

-- =====================================================
-- 4. 插入示例竞赛数据
-- =====================================================
INSERT INTO competition (name, description, created_at, updated_at)
VALUES 
('全国大学生数学建模竞赛', '全国性数学建模竞赛，培养学生运用数学方法解决实际问题的能力', NOW(), NOW()),
('中国"互联网+"大学生创新创业大赛', '国家级创新创业竞赛，鼓励大学生创新创业', NOW(), NOW()),
('ACM国际大学生程序设计竞赛', '国际性程序设计竞赛，考察算法和编程能力', NOW(), NOW());

-- =====================================================
-- 5. 插入年度竞赛发布数据
-- =====================================================
SET @competition_id = (SELECT id FROM competition WHERE name = '全国大学生数学建模竞赛' LIMIT 1);

INSERT INTO competition_year (competition_id, year, form_type, is_open, apply_start_at, apply_end_at, review_teacher_user_id, remark, created_at, updated_at)
VALUES (@competition_id, 2025, 2, 1, '2025-01-01 00:00:00', '2025-12-31 23:59:59', @teacher_user_id, '2025年度数学建模竞赛申报', NOW(), NOW());

-- =====================================================
-- 账号信息汇总
-- =====================================================
-- | 角色     | 用户名      | 密码   | 说明           |
-- |----------|-------------|--------|----------------|
-- | 管理员   | admin       | 123456 | 系统管理员     |
-- | 审核教师 | teacher001  | 123456 | 张教授         |
-- | 学生     | student001  | 123456 | 李明           |
-- =====================================================
