-- =====================================================
-- 创新创业学院学科竞赛获奖管理系统 - 数据库表结构
-- =====================================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL COMMENT 'STUDENT/REVIEWER/ADMIN',
    enabled TINYINT(1) DEFAULT 1,
    last_login_at DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 学生档案表
CREATE TABLE IF NOT EXISTS student_profile (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    student_no VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    college VARCHAR(100),
    major VARCHAR(100),
    enrollment_year INT,
    id_card_no VARCHAR(18),
    bank_card_no VARCHAR(30),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 教师档案表
CREATE TABLE IF NOT EXISTS teacher_profile (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    teacher_no VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    college VARCHAR(100),
    title VARCHAR(50),
    major VARCHAR(100),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 指导教师基础数据表
CREATE TABLE IF NOT EXISTS sys_guidance_teacher (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_name VARCHAR(50) NOT NULL,
    college VARCHAR(100) NOT NULL,
    sort INT NOT NULL DEFAULT 0,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_guidance_teacher_college (teacher_name, college)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 学院主数据表
CREATE TABLE IF NOT EXISTS sys_college (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    college_name VARCHAR(100) NOT NULL UNIQUE,
    sort INT NOT NULL DEFAULT 0,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 专业主数据表
CREATE TABLE IF NOT EXISTS sys_major (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    college_id BIGINT NOT NULL,
    major_name VARCHAR(100) NOT NULL,
    sort INT NOT NULL DEFAULT 0,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_college_major_name (college_id, major_name),
    CONSTRAINT fk_sys_major_college FOREIGN KEY (college_id) REFERENCES sys_college(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 字典类型表
CREATE TABLE IF NOT EXISTS sys_dict_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type_code VARCHAR(64) NOT NULL UNIQUE COMMENT '类型编码',
    type_name VARCHAR(128) NOT NULL COMMENT '类型名称',
    enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 字典项表
CREATE TABLE IF NOT EXISTS sys_dict_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type_code VARCHAR(64) NOT NULL COMMENT '类型编码',
    item_code VARCHAR(64) NOT NULL COMMENT '项编码',
    item_name VARCHAR(128) NOT NULL COMMENT '项名称',
    sort INT NOT NULL DEFAULT 0 COMMENT '排序',
    enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_type_item (type_code, item_code),
    KEY idx_type_code_sort (type_code, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 文件表
CREATE TABLE IF NOT EXISTS sys_file (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    storage_path VARCHAR(500) NOT NULL,
    content_type VARCHAR(100),
    file_size BIGINT,
    sha256 VARCHAR(64),
    uploader_user_id BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (uploader_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 竞赛库表
CREATE TABLE IF NOT EXISTS competition (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL UNIQUE,
    description TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 年度竞赛发布表
CREATE TABLE IF NOT EXISTS competition_year (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    competition_id BIGINT NOT NULL,
    year INT NOT NULL,
    form_type TINYINT NOT NULL COMMENT '1个人/2团队',
    is_open TINYINT(1) DEFAULT 0,
    apply_start_at DATETIME,
    apply_end_at DATETIME,
    review_teacher_user_id BIGINT,
    remark TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_competition_year (competition_id, year),
    FOREIGN KEY (competition_id) REFERENCES competition(id),
    FOREIGN KEY (review_teacher_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 获奖申报表
CREATE TABLE IF NOT EXISTS award_submission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    competition_year_id BIGINT,
    source_type VARCHAR(20) NOT NULL DEFAULT 'CATALOG' COMMENT 'CATALOG目录内/EXTERNAL系统外',
    external_competition_name VARCHAR(200),
    external_competition_description TEXT,
    external_competition_year INT,
    external_form_type TINYINT COMMENT '1个人/2团队',
    external_audit_status TINYINT DEFAULT 0 COMMENT '0无需/1待审核/2已通过/3已驳回',
    external_audit_comment TEXT,
    external_auditor_user_id BIGINT,
    external_audited_at DATETIME,
    leader_student_user_id BIGINT NOT NULL,
    work_name VARCHAR(200),
    award_time DATE,
    award_category VARCHAR(100),
    award_level VARCHAR(50),
    award_amount DECIMAL(10,2),
    guidance_teacher_name VARCHAR(50),
    guidance_teacher_college VARCHAR(100),
    certificate_file_id BIGINT,
    submission_note TEXT,
    status TINYINT DEFAULT 0 COMMENT '0草稿/1已提交/2已通过/3已驳回',
    reviewer_user_id BIGINT,
    review_comment TEXT,
    reviewed_at DATETIME,
    submitted_at DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (competition_year_id) REFERENCES competition_year(id),
    FOREIGN KEY (leader_student_user_id) REFERENCES sys_user(id),
    FOREIGN KEY (certificate_file_id) REFERENCES sys_file(id),
    FOREIGN KEY (reviewer_user_id) REFERENCES sys_user(id),
    FOREIGN KEY (external_auditor_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 获奖成员表
CREATE TABLE IF NOT EXISTS award_member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    submission_id BIGINT NOT NULL,
    student_user_id BIGINT,
    student_no VARCHAR(50),
    name VARCHAR(50),
    college VARCHAR(100),
    major VARCHAR(100),
    is_leader TINYINT(1) DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (submission_id) REFERENCES award_submission(id),
    FOREIGN KEY (student_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 审核记录表
CREATE TABLE IF NOT EXISTS review_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    submission_id BIGINT NOT NULL,
    reviewer_user_id BIGINT NOT NULL,
    action TINYINT NOT NULL COMMENT '1通过/2驳回',
    comment TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (submission_id) REFERENCES award_submission(id),
    FOREIGN KEY (reviewer_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
