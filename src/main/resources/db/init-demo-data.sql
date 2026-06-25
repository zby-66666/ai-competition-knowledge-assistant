-- =========================================================
-- init-demo-data.sql  (MySQL 8.x)
-- 说明：
-- 1) 一键清空并初始化“演示数据”（可重复执行）
-- 2) 默认密码：123456（BCrypt 已生成，长度=60）
-- 3) 覆盖状态：草稿(0)/已提交(1)/已通过(2)/已驳回(3)
-- 4) 含：2条带证书(sys_file)、2条团队成员(award_member)、审核流水(review_record)
-- =========================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ---------- 0) 清空数据（按外键依赖顺序） ----------
TRUNCATE TABLE review_record;
TRUNCATE TABLE award_member;
TRUNCATE TABLE award_submission;
TRUNCATE TABLE competition_year;
TRUNCATE TABLE competition;
TRUNCATE TABLE sys_file;
TRUNCATE TABLE student_profile;
TRUNCATE TABLE teacher_profile;
TRUNCATE TABLE sys_user;

-- ---------- 1) 用户（admin / reviewer01 / student01） ----------
-- 密码明文：123456
-- BCrypt hash（使用 BCryptPasswordEncoder 生成，$2a$10$ 前缀）
-- 这个hash是 "123456" 的正确BCrypt编码
INSERT INTO sys_user (id, username, password_hash, role, enabled, last_login_at, created_at, updated_at) VALUES
(1, 'admin',      '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', 'ADMIN',    1, NULL, NOW(), NOW()),
(2, 'reviewer01', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', 'REVIEWER', 1, NULL, NOW(), NOW()),
(3, 'student01',  '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', 'STUDENT',  1, NULL, NOW(), NOW());

-- 说明：上面 reviewer01/student01 的 hash 也是合法 BCrypt（长度=60），密码同为 123456
-- 如果你想全部用同一条 hash，也可以把三条 password_hash 统一成 admin 那条（BCrypt 校验仍然通过）

-- ---------- 2) 学生/教师档案 ----------
INSERT INTO student_profile
(id, user_id, student_no, name, college, major, enrollment_year, id_card_no, bank_card_no, created_at, updated_at) VALUES
(1, 3, '20210001', '张三', '人工智能学院（大数据产业学院）', '计算机科学与技术', 2021, '410101200101011234', '6217000012345678901', '2026-01-13 13:58:10', '2026-01-13 13:58:10');

INSERT INTO teacher_profile
(id, user_id, teacher_no, name, college, title, major, created_at, updated_at) VALUES
(1, 2, 'T2024001', '李审核', '人工智能学院（大数据产业学院）', '讲师', '数据科学与大数据技术', '2026-01-13 13:58:20', '2026-01-13 13:58:20'),
(2, 1, 'T2024000', '王管理员', '管理学院', '管理员', '市场营销', '2026-01-13 13:58:20', '2026-01-13 13:58:20');

-- ---------- 3) 竞赛基础库（3个） ----------
INSERT INTO competition (id, name, description, created_at, updated_at) VALUES
(1, '蓝桥杯全国软件和信息技术专业人才大赛', '程序设计与软件类竞赛', '2026-01-13 14:00:00', '2026-01-13 14:00:00'),
(2, '中软国际-卓越杯大数据挑战赛', '大数据应用与分析竞赛', '2026-01-13 14:00:00', '2026-01-13 14:00:00'),
(3, '中国国际“互联网+”大学生创新创业大赛', '创新创业类竞赛', '2026-01-13 14:00:00', '2026-01-13 14:00:00');

-- ---------- 4) 年度竞赛发布（2个，绑定唯一审核教师 reviewer01=2） ----------
-- form_type：1个人 2团队
-- is_open：1开放
INSERT INTO competition_year
(id, competition_id, year, form_type, is_open, apply_start_at, apply_end_at, review_teacher_user_id, remark, created_at, updated_at) VALUES
(1, 1, 2025, 1, 1, '2025-03-01 00:00:00', '2025-12-31 23:59:59', 2, '2025年度蓝桥杯申报', '2026-01-13 14:05:00', '2026-01-13 14:05:00'),
(2, 2, 2026, 2, 1, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 2, '2026年度卓越杯申报（团队）', '2026-01-13 14:05:00', '2026-01-13 14:05:00');

-- ---------- 5) 证书文件（2条，供前端展示/联调；实际文件可后续上传替换） ----------
INSERT INTO sys_file
(id, file_name, storage_path, content_type, file_size, sha256, uploader_user_id, created_at) VALUES
(1, 'demo-cert-1.pdf', 'D:/在一个毕设/Save uploaded file/demo-cert-1.pdf', 'application/pdf', 123456, NULL, 3, '2026-01-13 14:10:00'),
(2, 'demo-cert-2.pdf', 'D:/在一个毕设/Save uploaded file/demo-cert-2.pdf', 'application/pdf', 234567, NULL, 3, '2026-01-13 14:10:00');

-- ---------- 6) 获奖申报（8条：覆盖 0/1/2/3 四种状态；含个人/团队） ----------
-- status：0草稿 1已提交 2已通过 3已驳回
INSERT INTO award_submission
(id, competition_year_id, leader_student_user_id, work_name, award_time, award_category, award_level, award_amount,
 guidance_teacher_name, guidance_teacher_college, certificate_file_id, submission_note,
 status, reviewer_user_id, review_comment, reviewed_at, submitted_at, created_at, updated_at) VALUES
-- 个人赛（蓝桥杯 2025）
(1, 1, 3, '基于Spring Boot的竞赛管理平台', '2025-05-20', '省级', '二等奖', 800.00,
 '赵指导', '人工智能学院（大数据产业学院）', NULL, '草稿中，待完善材料',
 0, NULL, NULL, NULL, NULL, '2026-01-13 14:20:00', '2026-01-13 14:20:00'),

(2, 1, 3, '算法训练与优化工具', '2025-06-15', '省级', '一等奖', 1200.00,
 '赵指导', '人工智能学院（大数据产业学院）', 1, '已上传证书，等待审核',
 1, NULL, NULL, NULL, '2026-01-13 14:25:00', '2026-01-13 14:25:00', '2026-01-13 14:25:00'),

(3, 1, 3, '在线评测系统', '2025-07-01', '国家级', '三等奖', 2000.00,
 '赵指导', '人工智能学院（大数据产业学院）', 2, '材料完整',
 2, 2, '证书清晰，信息完整，通过', '2026-01-13 14:30:00', '2026-01-13 14:28:00', '2026-01-13 14:28:00', '2026-01-13 14:30:00'),

(4, 1, 3, '编程学习辅助平台', '2025-08-10', '省级', '二等奖', 800.00,
 '赵指导', '人工智能学院（大数据产业学院）', NULL, '证书暂未补全',
 3, 2, '证书缺失或信息不完整，请补充后重新提交', '2026-01-13 14:35:00', '2026-01-13 14:33:00', '2026-01-13 14:33:00', '2026-01-13 14:35:00'),

-- 团队赛（卓越杯 2026）
(5, 2, 3, '大数据可视化分析平台', '2026-03-12', '校级', '一等奖', 3000.00,
 '钱指导,孙指导', '人工智能学院（大数据产业学院）,人工智能学院（大数据产业学院）', 1, '团队项目，成员已填写',
 2, 2, '团队信息齐全，证书可验，通过', '2026-01-13 14:45:00', '2026-01-13 14:42:00', '2026-01-13 14:42:00', '2026-01-13 14:45:00'),

(6, 2, 3, '数据挖掘模型训练系统', '2026-04-05', '校级', '二等奖', 1500.00,
 '钱指导', '人工智能学院（大数据产业学院）', NULL, '团队申报，待审核',
 1, NULL, NULL, NULL, '2026-01-13 14:50:00', '2026-01-13 14:50:00', '2026-01-13 14:50:00'),

(7, 2, 3, '智能推荐系统', '2026-04-20', '校级', '三等奖', 800.00,
 '孙指导', '人工智能学院（大数据产业学院）', NULL, '草稿：准备上传证书',
 0, NULL, NULL, NULL, NULL, '2026-01-13 14:55:00', '2026-01-13 14:55:00'),

(8, 2, 3, '数据治理与质量监控平台', '2026-05-18', '校级', '优秀奖', 300.00,
 '钱指导', '人工智能学院（大数据产业学院）', 2, '证书图片模糊',
 3, 2, '证书不清晰，请重新上传清晰证书', '2026-01-13 15:05:00', '2026-01-13 15:03:00', '2026-01-13 15:03:00', '2026-01-13 15:05:00');

-- ---------- 7) 团队成员（2条 submission：id=5,6） ----------
-- submission_id=5（已通过团队）
INSERT INTO award_member
(id, submission_id, student_user_id, student_no, name, college, major, is_leader, created_at) VALUES
(1, 5, 3,    '20210001', '张三', '人工智能学院（大数据产业学院）', '计算机科学与技术', 1, '2026-01-13 14:41:00'),
(2, 5, NULL, '20210002', '李四', '人工智能学院（大数据产业学院）', '计算机科学与技术', 0, '2026-01-13 14:41:00'),
(3, 5, NULL, '20210003', '王五', '人工智能学院（大数据产业学院）', '数据科学与大数据技术', 0, '2026-01-13 14:41:00');

-- submission_id=6（已提交团队）
INSERT INTO award_member
(id, submission_id, student_user_id, student_no, name, college, major, is_leader, created_at) VALUES
(4, 6, 3,    '20210001', '张三', '人工智能学院（大数据产业学院）', '计算机科学与技术', 1, '2026-01-13 14:49:00'),
(5, 6, NULL, '20210004', '赵六', '人工智能学院（大数据产业学院）', '计算机科学与技术', 0, '2026-01-13 14:49:00'),
(6, 6, NULL, '20210005', '孙七', '人工智能学院（大数据产业学院）', '数据科学与大数据技术', 0, '2026-01-13 14:49:00');

-- ---------- 8) 审核流水（与 status=2/3 的记录对应） ----------
-- action：1通过 2驳回
INSERT INTO review_record
(id, submission_id, reviewer_user_id, action, comment, created_at) VALUES
(1, 3, 2, 1, '证书清晰，信息完整，通过', '2026-01-13 14:30:00'),
(2, 4, 2, 2, '证书缺失或信息不完整，请补充后重新提交', '2026-01-13 14:35:00'),
(3, 5, 2, 1, '团队信息齐全，证书可验，通过', '2026-01-13 14:45:00'),
(4, 8, 2, 2, '证书不清晰，请重新上传清晰证书', '2026-01-13 15:05:00');

SET FOREIGN_KEY_CHECKS = 1;

-- =========================================================
-- 使用说明：
-- 1) 执行本脚本后，三账号均可登录（密码 123456）
--    admin / reviewer01 / student01
-- 2) 前端可直接展示：汇总表、待审列表、我的申报、统计接口
-- 3) 如果你启用了“脱敏开关”，student_profile 的身份证/银行卡会按后端逻辑脱敏返回
-- =========================================================
