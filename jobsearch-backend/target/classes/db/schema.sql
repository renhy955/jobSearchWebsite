-- 求职招聘网站数据库初始化脚本
-- 数据库: jobsearch
-- 字符集: utf8mb4

-- 创建数据库
CREATE DATABASE IF NOT EXISTS jobsearch CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE jobsearch;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    email VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    phone VARCHAR(20) COMMENT '电话',
    real_name VARCHAR(50) COMMENT '真实姓名',
    avatar VARCHAR(255) COMMENT '头像URL',
    role VARCHAR(20) NOT NULL DEFAULT 'JOB_SEEKER' COMMENT '角色: JOB_SEEKER, EMPLOYER, ADMIN',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE, INACTIVE, DELETED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_username (username),
    INDEX idx_role (role),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 求职者资料表
CREATE TABLE IF NOT EXISTS job_seeker_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    education VARCHAR(50) COMMENT '学历',
    school VARCHAR(100) COMMENT '毕业院校',
    major VARCHAR(100) COMMENT '专业',
    work_experience VARCHAR(50) COMMENT '工作经验',
    current_position VARCHAR(100) COMMENT '当前职位',
    expected_salary_min VARCHAR(20) COMMENT '期望薪资下限',
    expected_salary_max VARCHAR(20) COMMENT '期望薪资上限',
    expected_location VARCHAR(100) COMMENT '期望工作地点',
    skills TEXT COMMENT '技能标签,逗号分隔',
    resume_url VARCHAR(255) COMMENT '简历URL',
    self_introduction TEXT COMMENT '自我介绍',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_education (education),
    INDEX idx_experience (work_experience)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='求职者资料表';

-- 雇主/企业资料表
CREATE TABLE IF NOT EXISTS employer_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    company_name VARCHAR(100) NOT NULL COMMENT '公司名称',
    company_size VARCHAR(50) COMMENT '公司规模',
    industry VARCHAR(50) COMMENT '行业领域',
    company_type VARCHAR(50) COMMENT '公司类型',
    company_logo VARCHAR(255) COMMENT '公司Logo',
    website VARCHAR(255) COMMENT '公司官网',
    location VARCHAR(100) COMMENT '所在城市',
    address VARCHAR(255) COMMENT '详细地址',
    company_description TEXT COMMENT '公司介绍',
    contact_name VARCHAR(50) COMMENT '联系人姓名',
    contact_phone VARCHAR(20) COMMENT '联系人电话',
    contact_email VARCHAR(100) COMMENT '联系人邮箱',
    business_license VARCHAR(255) COMMENT '营业执照URL',
    verification_status VARCHAR(20) DEFAULT 'PENDING' COMMENT '认证状态: PENDING, VERIFIED, REJECTED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_company_name (company_name),
    INDEX idx_industry (industry),
    INDEX idx_verification (verification_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='雇主资料表';

-- 职位表
CREATE TABLE IF NOT EXISTS jobs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employer_id BIGINT NOT NULL COMMENT '雇主ID',
    title VARCHAR(100) NOT NULL COMMENT '职位名称',
    company_name VARCHAR(100) COMMENT '公司名称',
    industry VARCHAR(50) COMMENT '行业领域',
    job_type VARCHAR(50) COMMENT '职位类型: 全职,兼职,实习,远程',
    experience_required VARCHAR(50) COMMENT '经验要求',
    education_required VARCHAR(50) COMMENT '学历要求',
    salary_min VARCHAR(20) COMMENT '薪资下限',
    salary_max VARCHAR(20) COMMENT '薪资上限',
    location VARCHAR(100) COMMENT '工作地点',
    address VARCHAR(255) COMMENT '详细地址',
    description TEXT COMMENT '职位描述',
    requirements TEXT COMMENT '任职要求',
    benefits TEXT COMMENT '福利待遇',
    recruit_number INT DEFAULT 1 COMMENT '招聘人数',
    deadline DATE COMMENT '截止日期',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE, PAUSED, CLOSED, DELETED',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    apply_count INT DEFAULT 0 COMMENT '申请次数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (employer_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_title (title),
    INDEX idx_industry (industry),
    INDEX idx_location (location),
    INDEX idx_job_type (job_type),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at),
    FULLTEXT INDEX ft_title_desc (title, description)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='职位表';

-- 职位申请表
CREATE TABLE IF NOT EXISTS job_applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id BIGINT NOT NULL COMMENT '职位ID',
    applicant_id BIGINT NOT NULL COMMENT '申请者ID',
    resume_url VARCHAR(255) COMMENT '简历URL',
    cover_letter TEXT COMMENT '求职信',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING, REVIEWING, INTERVIEW, OFFER, REJECTED, WITHDRAWN',
    employer_feedback TEXT COMMENT '雇主反馈',
    processed_at TIMESTAMP NULL COMMENT '处理时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    FOREIGN KEY (applicant_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_job_id (job_id),
    INDEX idx_applicant_id (applicant_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at),
    UNIQUE KEY uk_job_applicant (job_id, applicant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='职位申请表';

-- 插入默认管理员账号 (密码: admin123)
INSERT INTO users (username, email, password, role, status, real_name) VALUES 
('admin', 'admin@jobsearch.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EG', 'ADMIN', 'ACTIVE', '系统管理员');

-- 插入测试求职者账号 (密码: password)
INSERT INTO users (username, email, password, role, status, real_name, phone) VALUES 
('jobseeker', 'jobseeker@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EG', 'JOB_SEEKER', 'ACTIVE', '张三', '13800138001');

-- 插入测试求职者资料
INSERT INTO job_seeker_profiles (user_id, education, school, major, work_experience, current_position, expected_salary_min, expected_salary_max, expected_location, skills, self_introduction) VALUES 
(2, '本科', '北京大学', '计算机科学', '3-5年', 'Java开发工程师', '15K', '25K', '北京', 'Java,Spring,MySQL,Redis', '有5年Java开发经验，熟悉Spring生态，具备良好的团队协作能力。');

-- 插入测试雇主账号 (密码: password)
INSERT INTO users (username, email, password, role, status, real_name, phone) VALUES 
('employer', 'employer@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EG', 'EMPLOYER', 'ACTIVE', '李四', '13900139001');

-- 插入测试企业资料
INSERT INTO employer_profiles (user_id, company_name, company_size, industry, company_type, location, address, company_description, contact_name, contact_phone, contact_email, verification_status) VALUES 
(3, '阿里巴巴', '10000人以上', '互联网', '上市公司', '杭州', '杭州市余杭区文一西路969号', '阿里巴巴集团是全球领先的电子商务公司，业务涵盖电商、云计算、数字媒体等领域。', '李四', '13900139001', 'employer@example.com', 'VERIFIED');

-- 插入测试职位数据
INSERT INTO jobs (employer_id, title, company_name, industry, job_type, experience_required, education_required, salary_min, salary_max, location, address, description, requirements, benefits, recruit_number, status) VALUES 
(3, 'Java高级开发工程师', '阿里巴巴', '互联网', '全职', '5年以上', '本科及以上', '25K', '40K', '杭州', '杭州市余杭区文一西路969号', '负责阿里巴巴核心电商系统的架构设计与开发，参与高并发系统的设计与优化。', '1. 5年以上Java开发经验\n2. 精通Spring Boot、Spring Cloud\n3. 熟悉MySQL、Redis、Kafka等中间件\n4. 有高并发系统设计经验', '1. 16薪+年终奖\n2. 股票期权\n3. 免费三餐\n4. 健身房', 5, 'ACTIVE'),
(3, '前端开发工程师', '阿里巴巴', '互联网', '全职', '3年以上', '本科及以上', '20K', '35K', '杭州', '杭州市余杭区文一西路969号', '负责阿里巴巴前端页面的开发与维护，参与前端架构设计。', '1. 3年以上前端开发经验\n2. 精通Vue.js或React\n3. 熟悉Webpack、Vite等构建工具\n4. 有大型项目开发经验', '1. 16薪+年终奖\n2. 股票期权\n3. 免费三餐', 3, 'ACTIVE'),
(3, '产品经理', '阿里巴巴', '互联网', '全职', '3年以上', '本科及以上', '25K', '45K', '杭州', '杭州市余杭区文一西路969号', '负责电商产品线的规划与设计，推动产品迭代优化。', '1. 3年以上产品经验\n2. 有电商产品经验优先\n3. 优秀的沟通协调能力\n4. 数据驱动思维', '1. 16薪+年终奖\n2. 股票期权\n3. 免费三餐', 2, 'ACTIVE');