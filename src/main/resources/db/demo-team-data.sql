-- =========================================================
-- demo-team-data.sql
-- 演示数据：团队赛申报 + 成员
-- 执行前请确保已执行 init-demo-data.sql
-- =========================================================

-- 团队赛申报（卓越杯 2026，competition_year_id=2）
-- 包含3个成员（1队长+2队员）
INSERT INTO award_submission
(id, competition_year_id, leader_student_user_id, work_name, award_time, award_category, award_level, award_amount,
 guidance_teacher_name, guidance_teacher_college, certificate_file_id, submission_note,
 status, reviewer_user_id, review_comment, reviewed_at, submitted_at, created_at, updated_at) VALUES
(100, 2, 3, '智能数据分析平台（团队演示）', '2026-05-01', '省级', '一等奖', 5000.00,
 '张教授,李教授', '人工智能学院（大数据产业学院）,人工智能学院（大数据产业学院）', NULL, '团队赛演示数据，包含3名成员',
 0, NULL, NULL, NULL, NULL, NOW(), NOW());

-- 团队成员（submission_id=100）
INSERT INTO award_member
(id, submission_id, student_user_id, student_no, name, college, major, is_leader, created_at) VALUES
(100, 100, 3, '20210001', '张三', '人工智能学院（大数据产业学院）', '计算机科学与技术', 1, NOW()),
(101, 100, NULL, '20210010', '王小明', '人工智能学院（大数据产业学院）', '计算机科学与技术', 0, NOW()),
(102, 100, NULL, '20210011', '李小红', '人工智能学院（大数据产业学院）', '数据科学与大数据技术', 0, NOW());

-- 个人赛申报（蓝桥杯 2025，competition_year_id=1）
-- 只有1个成员（队长自己）
INSERT INTO award_submission
(id, competition_year_id, leader_student_user_id, work_name, award_time, award_category, award_level, award_amount,
 guidance_teacher_name, guidance_teacher_college, certificate_file_id, submission_note,
 status, reviewer_user_id, review_comment, reviewed_at, submitted_at, created_at, updated_at) VALUES
(101, 1, 3, '算法优化工具（个人演示）', '2025-06-01', '省级', '二等奖', 1000.00,
 '赵指导', '人工智能学院（大数据产业学院）', NULL, '个人赛演示数据',
 0, NULL, NULL, NULL, NULL, NOW(), NOW());

-- 个人赛成员（submission_id=101，只有队长）
INSERT INTO award_member
(id, submission_id, student_user_id, student_no, name, college, major, is_leader, created_at) VALUES
(103, 101, 3, '20210001', '张三', '人工智能学院（大数据产业学院）', '计算机科学与技术', 1, NOW());

-- =========================================================
-- 验证查询
-- =========================================================
-- SELECT * FROM award_submission WHERE id IN (100, 101);
-- SELECT * FROM award_member WHERE submission_id IN (100, 101);
