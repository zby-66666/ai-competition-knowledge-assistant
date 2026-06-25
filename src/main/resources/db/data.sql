-- =====================================================
-- 字典数据初始化
-- =====================================================

-- 1. 获奖类别
INSERT INTO sys_dict_type (type_code, type_name, enabled, created_at, updated_at) VALUES
('award_category', '获奖类别', 1, NOW(), NOW());

INSERT INTO sys_dict_item (type_code, item_code, item_name, sort, enabled, created_at, updated_at) VALUES
('award_category', 'A', 'A类（政府主办）', 1, 1, NOW(), NOW()),
('award_category', 'B', 'B类（行业协会主办）', 2, 1, NOW(), NOW()),
('award_category', 'C', 'C类（企业/高校主办）', 3, 1, NOW(), NOW());

-- 2. 获奖等级
INSERT INTO sys_dict_type (type_code, type_name, enabled, created_at, updated_at) VALUES
('award_level', '获奖等级', 1, NOW(), NOW());

INSERT INTO sys_dict_item (type_code, item_code, item_name, sort, enabled, created_at, updated_at) VALUES
('award_level', 'special', '特等奖', 1, 1, NOW(), NOW()),
('award_level', 'first', '一等奖', 2, 1, NOW(), NOW()),
('award_level', 'second', '二等奖', 3, 1, NOW(), NOW()),
('award_level', 'third', '三等奖', 4, 1, NOW(), NOW()),
('award_level', 'excellent', '优秀奖', 5, 1, NOW(), NOW());

-- 3. 参赛形式
INSERT INTO sys_dict_type (type_code, type_name, enabled, created_at, updated_at) VALUES
('form_type', '参赛形式', 1, NOW(), NOW());

INSERT INTO sys_dict_item (type_code, item_code, item_name, sort, enabled, created_at, updated_at) VALUES
('form_type', '1', '个人', 1, 1, NOW(), NOW()),
('form_type', '2', '团队', 2, 1, NOW(), NOW());

-- 4. 学院
INSERT INTO sys_dict_type (type_code, type_name, enabled, created_at, updated_at) VALUES
('college', '学院', 1, NOW(), NOW());

INSERT INTO sys_dict_item (type_code, item_code, item_name, sort, enabled, created_at, updated_at) VALUES
('college', 'cs', '计算机学院', 1, 1, NOW(), NOW()),
('college', 'ee', '电子信息学院', 2, 1, NOW(), NOW()),
('college', 'me', '机械工程学院', 3, 1, NOW(), NOW()),
('college', 'eco', '经济管理学院', 4, 1, NOW(), NOW()),
('college', 'art', '艺术设计学院', 5, 1, NOW(), NOW()),
('college', 'sci', '理学院', 6, 1, NOW(), NOW());

-- 5. 审核状态
INSERT INTO sys_dict_type (type_code, type_name, enabled, created_at, updated_at) VALUES
('review_status', '审核状态', 1, NOW(), NOW());

INSERT INTO sys_dict_item (type_code, item_code, item_name, sort, enabled, created_at, updated_at) VALUES
('review_status', '0', '草稿', 1, 1, NOW(), NOW()),
('review_status', '1', '已提交', 2, 1, NOW(), NOW()),
('review_status', '2', '已通过', 3, 1, NOW(), NOW()),
('review_status', '3', '已驳回', 4, 1, NOW(), NOW());
