-- 智慧就业服务平台初始化脚本
-- 注意：执行前请先创建数据库 smart_emp，并根据需要调整字符集

-- 以下表结构来源于 doc/项目设计.md

-- 用户基础表（统一用户表）
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(加密)',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `avatar` VARCHAR(500) COMMENT '头像URL',
    `user_type` TINYINT NOT NULL COMMENT '用户类型:1-求职者,2-企业,3-高校,4-管理员',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-正常,2-待审核',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    INDEX `idx_user_type` (`user_type`),
    INDEX `idx_phone` (`phone`),
    INDEX `idx_status` (`status`)
) COMMENT '用户基础表';

-- 求职者信息表
CREATE TABLE IF NOT EXISTS `job_seeker` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `real_name` VARCHAR(50) COMMENT '真实姓名',
    `gender` TINYINT COMMENT '性别:1-男,2-女',
    `birthday` DATE COMMENT '出生日期',
    `id_card` VARCHAR(18) COMMENT '身份证号',
    `education` VARCHAR(20) COMMENT '最高学历',
    `graduate_school` VARCHAR(100) COMMENT '毕业院校',
    `major` VARCHAR(100) COMMENT '专业',
    `graduate_year` INT COMMENT '毕业年份',
    `work_years` INT DEFAULT 0 COMMENT '工作年限',
    `current_city` VARCHAR(50) COMMENT '当前城市',
    `expected_city` VARCHAR(100) COMMENT '期望工作城市',
    `expected_salary_min` DECIMAL(10,2) COMMENT '期望薪资下限',
    `expected_salary_max` DECIMAL(10,2) COMMENT '期望薪资上限',
    `expected_industry` VARCHAR(200) COMMENT '期望行业',
    `expected_position` VARCHAR(200) COMMENT '期望职位',
    `job_status` TINYINT DEFAULT 1 COMMENT '求职状态:1-在职看机会,2-离职,3-应届生',
    `self_introduction` TEXT COMMENT '自我介绍',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE INDEX `idx_user_id` (`user_id`),
    INDEX `idx_education` (`education`),
    INDEX `idx_graduate_year` (`graduate_year`)
) COMMENT '求职者信息表';

-- 企业信息表
CREATE TABLE IF NOT EXISTS `company` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '企业ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `company_name` VARCHAR(200) NOT NULL COMMENT '企业名称',
    `company_logo` VARCHAR(500) COMMENT '企业Logo',
    `company_type` VARCHAR(50) COMMENT '企业类型:国企/私企/外企/合资',
    `industry` VARCHAR(100) COMMENT '所属行业',
    `scale` VARCHAR(50) COMMENT '企业规模',
    `registered_capital` VARCHAR(50) COMMENT '注册资本',
    `establish_date` DATE COMMENT '成立日期',
    `legal_person` VARCHAR(50) COMMENT '法人代表',
    `business_license` VARCHAR(500) COMMENT '营业执照',
    `address` VARCHAR(300) COMMENT '企业地址',
    `city` VARCHAR(50) COMMENT '所在城市',
    `website` VARCHAR(200) COMMENT '企业官网',
    `description` TEXT COMMENT '企业简介',
    `welfare` VARCHAR(500) COMMENT '企业福利',
    `verify_status` TINYINT DEFAULT 0 COMMENT '认证状态:0-未认证,1-认证中,2-已认证,3-认证失败',
    `verify_time` DATETIME COMMENT '认证时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE INDEX `idx_user_id` (`user_id`),
    INDEX `idx_company_name` (`company_name`),
    INDEX `idx_industry` (`industry`),
    INDEX `idx_city` (`city`),
    INDEX `idx_verify_status` (`verify_status`)
) COMMENT '企业信息表';

-- 高校信息表
CREATE TABLE IF NOT EXISTS `university` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '高校ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `university_name` VARCHAR(200) NOT NULL COMMENT '学校名称',
    `university_code` VARCHAR(20) COMMENT '学校代码',
    `university_type` VARCHAR(50) COMMENT '学校类型:985/211/普通本科/专科',
    `province` VARCHAR(50) COMMENT '所在省份',
    `city` VARCHAR(50) COMMENT '所在城市',
    `address` VARCHAR(300) COMMENT '学校地址',
    `website` VARCHAR(200) COMMENT '学校官网',
    `contact_person` VARCHAR(50) COMMENT '联系人',
    `contact_phone` VARCHAR(20) COMMENT '联系电话',
    `description` TEXT COMMENT '学校简介',
    `verify_status` TINYINT DEFAULT 0 COMMENT '认证状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE INDEX `idx_user_id` (`user_id`),
    INDEX `idx_university_name` (`university_name`)
) COMMENT '高校信息表';

-- 简历主表
CREATE TABLE IF NOT EXISTS `resume` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '简历ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `resume_name` VARCHAR(100) COMMENT '简历名称',
    `template_id` BIGINT COMMENT '模板ID',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认简历',
    `is_public` TINYINT DEFAULT 1 COMMENT '是否公开',
    `view_count` INT DEFAULT 0 COMMENT '被查看次数',
    `download_count` INT DEFAULT 0 COMMENT '下载次数',
    `completeness` INT DEFAULT 0 COMMENT '完整度百分比',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_is_public` (`is_public`)
) COMMENT '简历主表';

-- 这里可以继续补充其余表（工作经历、教育经历、职位、投递记录、聊天、测评等），
-- 目前先以核心用户/简历/企业/高校表为主，后续按需要从《项目设计.md》中拷贝完善。

