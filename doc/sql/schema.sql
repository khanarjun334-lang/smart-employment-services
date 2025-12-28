-- ============================================
-- 智慧就业服务 - 数据库建表脚本
-- 文件: schema.sql
-- 说明: 仅包含表结构定义，不含初始化数据
-- 使用: 首次部署时执行此脚本创建表结构
-- ============================================
-- drop database smart_emp_db;

SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS smart_emp_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE smart_emp_db;

-- 用户基础表（统一用户表）
CREATE TABLE `sys_user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(加密)',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `avatar` VARCHAR(500) COMMENT '头像URL',
    `user_type` TINYINT NOT NULL COMMENT '用户类型:1-求职者,2-企业,3-高校,4-管理员',
    `university_id` BIGINT NULL COMMENT '所属高校ID（学生账号绑定）',
    `student_no` VARCHAR(50) NULL COMMENT '学号',
    `major` VARCHAR(100) NULL COMMENT '专业',
    `grade` VARCHAR(20) NULL COMMENT '年级/届（如：2024届）',
    `class_name` VARCHAR(50) NULL COMMENT '班级',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-正常,2-待审核',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    INDEX `idx_user_type` (`user_type`),
    INDEX `idx_phone` (`phone`),
    INDEX `idx_status` (`status`),
    INDEX `idx_university_id` (`university_id`)
) COMMENT '用户基础表';


-- 求职者信息表
CREATE TABLE `job_seeker` (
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
    `work_years` VARCHAR(20) DEFAULT 0 COMMENT '工作年限',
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
CREATE TABLE `company` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '企业ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID（企业账号）',
    `company_name` VARCHAR(200) NOT NULL COMMENT '企业名称',
    `company_logo` VARCHAR(500) COMMENT '企业Logo',
    `company_type` VARCHAR(50) COMMENT '企业类型:国企/私企/外企/合资',
    `industry` VARCHAR(100) COMMENT '所属行业',
    `scale` VARCHAR(50) COMMENT '企业规模（展示用）',
    `company_size` VARCHAR(50) COMMENT '企业规模（管理后台用）',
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
    `status` TINYINT DEFAULT 0 COMMENT '企业状态:0-未认证,1-已认证',
    `contact_person` VARCHAR(50) COMMENT '联系人',
    `contact_phone` VARCHAR(20) COMMENT '联系电话',
    `contact_email` VARCHAR(100) COMMENT '联系邮箱',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP 
        ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX `idx_user_id` (`user_id`),
    INDEX `idx_company_name` (`company_name`),
    INDEX `idx_industry` (`industry`),
    INDEX `idx_city` (`city`),
    INDEX `idx_verify_status` (`verify_status`),
    INDEX `idx_status` (`status`)
) COMMENT '企业信息表';


-- 高校信息表
CREATE TABLE `university` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '高校ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID（高校账号）',
    `university_name` VARCHAR(200) NOT NULL COMMENT '学校名称',
    `university_code` VARCHAR(20) COMMENT '学校代码',
    `university_type` VARCHAR(50) COMMENT '学校类型:985/211/普通本科/专科',
    `province` VARCHAR(50) COMMENT '所在省份',
    `city` VARCHAR(50) COMMENT '所在城市',
    `address` VARCHAR(300) COMMENT '学校地址',
    `website` VARCHAR(200) COMMENT '学校官网',
    `logo` VARCHAR(500) COMMENT '学校Logo',
    `contact_person` VARCHAR(50) COMMENT '联系人',
    `contact_phone` VARCHAR(20) COMMENT '联系电话',
    `description` TEXT COMMENT '学校简介',
    `license_cert` VARCHAR(500) COMMENT '办学许可证/资质证明',
    `verify_status` TINYINT DEFAULT 0 COMMENT '认证状态:0-未认证,1-认证中,2-已认证,3-认证失败',
    `verify_time` DATETIME COMMENT '认证时间',
    `verify_remark` VARCHAR(500) COMMENT '审核备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX `idx_user_id` (`user_id`),
    INDEX `idx_university_name` (`university_name`),
    INDEX `idx_verify_status` (`verify_status`)
) COMMENT '高校信息表';


-- 简历主表
CREATE TABLE `resume` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '简历ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `resume_name` VARCHAR(100) COMMENT '简历名称',
    `template_id` BIGINT COMMENT '模板ID',
    `avatar` VARCHAR(255) COMMENT '头像',
    `real_name` VARCHAR(50) COMMENT '姓名',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '电话',
    `expected_position` VARCHAR(100) COMMENT '期望职位',
    `expected_salary` VARCHAR(50) COMMENT '期望薪资',
    `expected_city` VARCHAR(50) COMMENT '期望城市',
    `address` VARCHAR(200) COMMENT '现居地址',
    `summary` TEXT COMMENT '自我评价',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认简历',
    `is_public` TINYINT DEFAULT 1 COMMENT '是否公开',
    `hide_avatar` TINYINT DEFAULT 0 COMMENT '是否隐藏头像',
    `view_count` INT DEFAULT 0 COMMENT '被查看次数',
    `download_count` INT DEFAULT 0 COMMENT '下载次数',
    `completeness` INT DEFAULT 0 COMMENT '完整度百分比',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP 
        ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_is_public` (`is_public`)
) COMMENT '简历主表';


-- 工作经历表
CREATE TABLE `resume_work_exp` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `resume_id` BIGINT NOT NULL COMMENT '简历ID',
    `company_name` VARCHAR(200) COMMENT '公司名称',
    `position` VARCHAR(100) COMMENT '职位',
    `department` VARCHAR(100) COMMENT '部门',
    `start_date` DATE COMMENT '开始时间',
    `end_date` DATE COMMENT '结束时间',
    `is_current` TINYINT DEFAULT 0 COMMENT '是否在职',
    `description` TEXT COMMENT '工作描述',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    INDEX `idx_resume_id` (`resume_id`)
) COMMENT '工作经历表';

-- 教育经历表
CREATE TABLE `resume_education` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `resume_id` BIGINT NOT NULL COMMENT '简历ID',
    `school_name` VARCHAR(200) COMMENT '学校名称',
    `major` VARCHAR(100) COMMENT '专业',
    `degree` VARCHAR(50) COMMENT '学历',
    `start_date` DATE COMMENT '开始时间',
    `end_date` DATE COMMENT '结束时间',
    `description` TEXT COMMENT '描述',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    INDEX `idx_resume_id` (`resume_id`)
) COMMENT '教育经历表';

-- 项目经历表
CREATE TABLE `resume_project` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `resume_id` BIGINT NOT NULL COMMENT '简历ID',
    `project_name` VARCHAR(200) COMMENT '项目名称',
    `role` VARCHAR(100) COMMENT '担任角色',
    `start_date` DATE COMMENT '开始时间',
    `end_date` DATE COMMENT '结束时间',
    `description` TEXT COMMENT '项目描述',
    `achievement` TEXT COMMENT '项目成果',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    INDEX `idx_resume_id` (`resume_id`)
) COMMENT '项目经历表';

-- 技能特长表
CREATE TABLE `resume_skill` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '技能ID',
    `resume_id` BIGINT NOT NULL COMMENT '简历ID',
    `skill_name` VARCHAR(100) COMMENT '技能名称',
    `proficiency` TINYINT COMMENT '熟练度:1-了解,2-熟悉,3-精通',
    `level` VARCHAR(20) COMMENT '熟练程度文字',
    `description` TEXT COMMENT '技能描述',
    `sort_order` INT DEFAULT 0 COMMENT '排序值',
    INDEX `idx_resume_id` (`resume_id`)
) COMMENT '技能特长表';


-- 简历模板表
CREATE TABLE `resume_template` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `template_name` VARCHAR(100) COMMENT '模板名称',
    `template_image` VARCHAR(500) COMMENT '模板预览图',
    `template_content` TEXT COMMENT '模板内容(HTML/JSON)',
    `category` VARCHAR(50) COMMENT '模板分类',
    `is_free` TINYINT DEFAULT 1 COMMENT '是否免费',
    `use_count` INT DEFAULT 0 COMMENT '使用次数',
    `status` TINYINT DEFAULT 1 COMMENT '状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '简历模板表';

-- 职位信息表
CREATE TABLE `job_position` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '职位ID',
    `company_id` BIGINT NOT NULL COMMENT '企业ID',
    `publisher_id` BIGINT NOT NULL COMMENT '发布者用户ID',
    `title` VARCHAR(200) NOT NULL COMMENT '职位名称',
    `category_id` BIGINT COMMENT '职位分类ID',
    `job_type` TINYINT COMMENT '职位类型:1-全职,2-兼职,3-实习',
    `education` VARCHAR(20) COMMENT '学历要求',
    `experience` VARCHAR(50) COMMENT '经验要求',
    `salary_min` DECIMAL(10,2) COMMENT '薪资下限',
    `salary_max` DECIMAL(10,2) COMMENT '薪资上限',
    `salary_unit` VARCHAR(10) DEFAULT '月' COMMENT '薪资单位:月/年/日',
    `city` VARCHAR(50) COMMENT '工作城市',
    `district` VARCHAR(50) COMMENT '工作区域',
    `address` VARCHAR(300) COMMENT '工作地址',
    `recruit_num` INT COMMENT '招聘人数',
    `description` TEXT COMMENT '职位描述',
    `requirement` TEXT COMMENT '任职要求',
    `welfare` VARCHAR(500) COMMENT '职位福利',
    `keywords` VARCHAR(300) COMMENT '关键词',
    `view_count` INT DEFAULT 0 COMMENT '浏览次数',
    `apply_count` INT DEFAULT 0 COMMENT '投递次数',
    `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶',
    `is_urgent` TINYINT DEFAULT 0 COMMENT '是否急聘',
    `status` TINYINT DEFAULT 0 COMMENT '状态:0-待审核,1-已发布,2-已下架,3-审核未通过',
    `audit_remark` VARCHAR(500) COMMENT '审核备注',
    `publish_time` DATETIME COMMENT '发布时间',
    `expire_time` DATETIME COMMENT '到期时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_company_id` (`company_id`),
    INDEX `idx_category_id` (`category_id`),
    INDEX `idx_city` (`city`),
    INDEX `idx_status` (`status`),
    INDEX `idx_publish_time` (`publish_time`),
    FULLTEXT INDEX `ft_title_desc` (`title`, `description`, `keywords`)
) COMMENT '职位信息表';

-- 职位分类表
CREATE TABLE `job_category` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态',
    INDEX `idx_parent_id` (`parent_id`)
) COMMENT '职位分类表';

-- 简历投递记录表
CREATE TABLE `job_application` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '投递记录ID',
    `job_id` BIGINT NOT NULL COMMENT '职位ID',
    `user_id` BIGINT NOT NULL COMMENT '求职者用户ID',
    `resume_id` BIGINT NOT NULL COMMENT '简历ID',
    `company_id` BIGINT NOT NULL COMMENT '企业ID',
    `status` TINYINT DEFAULT 1 COMMENT '投递状态:1-已投递,2-已查看,3-邀请面试,4-不合适,5-已录用',
    `apply_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '投递时间',
    `view_time` DATETIME COMMENT '查看时间',
    `feedback` VARCHAR(500) COMMENT '企业反馈',
    `interview_time` DATETIME COMMENT '面试时间',
    `interview_address` VARCHAR(300) COMMENT '面试地址',
    `interview_remark` TEXT COMMENT '面试备注',
    `interview_status` TINYINT DEFAULT 0 COMMENT '面试状态:0-无面试,1-待确认,2-已接受,3-已拒绝,4-已完成,5-已取消',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX `idx_job_user` (`job_id`, `user_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_company_id` (`company_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_interview_status` (`interview_status`)
) COMMENT '简历投递记录表';


-- 职位收藏表
CREATE TABLE `job_collection` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `job_id` BIGINT NOT NULL COMMENT '职位ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE INDEX `idx_user_job` (`user_id`, `job_id`)
) COMMENT '职位收藏表';

-- 即时消息会话表
CREATE TABLE `chat_session` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `session_type` TINYINT DEFAULT 1 COMMENT '会话类型:1-单聊,2-群聊',
    `user_id_a` BIGINT NOT NULL COMMENT '用户A(求职者)',
    `user_id_b` BIGINT NOT NULL COMMENT '用户B(企业)',
    `job_id` BIGINT COMMENT '关联职位ID',
    `last_message` VARCHAR(500) COMMENT '最后一条消息',
    `last_message_time` DATETIME COMMENT '最后消息时间',
    `unread_count_a` INT DEFAULT 0 COMMENT 'A的未读数',
    `unread_count_b` INT DEFAULT 0 COMMENT 'B的未读数',
    `status` TINYINT DEFAULT 1 COMMENT '状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE INDEX `idx_users` (`user_id_a`, `user_id_b`),
    INDEX `idx_last_time` (`last_message_time`)
) COMMENT '即时消息会话表';

-- 即时消息记录表
CREATE TABLE `chat_message` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `session_id` BIGINT NOT NULL COMMENT '会话ID',
    `sender_id` BIGINT NOT NULL COMMENT '发送者ID',
    `receiver_id` BIGINT NOT NULL COMMENT '接收者ID',
    `content` TEXT COMMENT '消息内容',
    `msg_type` TINYINT DEFAULT 1 COMMENT '消息类型:1-文字,2-图片,3-文件,4-语音,5-视频',
    `file_url` VARCHAR(500) COMMENT '文件URL',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读',
    `read_time` DATETIME COMMENT '阅读时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_session_id` (`session_id`),
    INDEX `idx_sender_id` (`sender_id`),
    INDEX `idx_create_time` (`create_time`)
) COMMENT '即时消息记录表';

-- 系统通知表
CREATE TABLE `sys_notification` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT COMMENT '接收用户ID,NULL表示全体',
    `title` VARCHAR(200) COMMENT '通知标题',
    `content` TEXT COMMENT '通知内容',
    `type` TINYINT COMMENT '通知类型:1-系统通知,2-职位更新,3-申请状态',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_type` (`type`)
) COMMENT '系统通知表';

-- 测评问卷表
CREATE TABLE `assessment_questionnaire` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `title` VARCHAR(200) NOT NULL COMMENT '问卷标题',
    `description` TEXT COMMENT '问卷描述',
    `type` TINYINT COMMENT '类型:1-职业兴趣,2-职业能力,3-性格测评',
    `question_count` INT COMMENT '题目数量',
    `time_limit` INT COMMENT '时间限制(分钟)',
    `status` TINYINT DEFAULT 1 COMMENT '状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '测评问卷表';

-- 测评题目表
CREATE TABLE `assessment_question` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `questionnaire_id` BIGINT NOT NULL COMMENT '问卷ID',
    `question_content` TEXT COMMENT '题目内容',
    `question_type` TINYINT COMMENT '题型:1-单选,2-多选,3-量表',
    `options` JSON COMMENT '选项(JSON格式)',
    `score_rule` JSON COMMENT '评分规则',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    INDEX `idx_questionnaire_id` (`questionnaire_id`)
) COMMENT '测评题目表';

-- 测评结果表
CREATE TABLE `assessment_result` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `questionnaire_id` BIGINT NOT NULL COMMENT '问卷ID',
    `answers` JSON COMMENT '答案记录',
    `total_score` DECIMAL(5,2) COMMENT '总分',
    `dimension_scores` JSON COMMENT '各维度得分',
    `result_type` VARCHAR(50) COMMENT '结果类型',
    `result_content` TEXT COMMENT '结果解读',
    `career_suggestion` TEXT COMMENT '职业建议',
    `complete_time` INT COMMENT '完成时间(秒)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_questionnaire_id` (`questionnaire_id`)
) COMMENT '测评结果表';

-- 学生实习就业记录表
CREATE TABLE `student_employment` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `university_id` BIGINT NOT NULL COMMENT '高校ID',
    `student_id` BIGINT NOT NULL COMMENT '学生用户ID',
    `student_name` VARCHAR(50) COMMENT '学生姓名',
    `student_no` VARCHAR(50) COMMENT '学号',
    `major` VARCHAR(100) COMMENT '专业',
    `grade` VARCHAR(20) COMMENT '年级',
    `type` TINYINT COMMENT '类型:1-实习,2-就业',
    `company_name` VARCHAR(200) COMMENT '单位名称',
    `position` VARCHAR(100) COMMENT '职位',
    `salary` DECIMAL(10,2) COMMENT '薪资',
    `city` VARCHAR(50) COMMENT '工作城市',
    `industry` VARCHAR(100) COMMENT '行业',
    `start_date` DATE COMMENT '开始日期',
    `end_date` DATE COMMENT '结束日期',
    `status` TINYINT DEFAULT 1 COMMENT '状态',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_university_id` (`university_id`),
    INDEX `idx_student_id` (`student_id`),
    INDEX `idx_type` (`type`)
) COMMENT '学生实习就业记录表';

-- 校企合作表
CREATE TABLE `university_company_coop` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `university_id` BIGINT NOT NULL COMMENT '高校ID',
    `company_id` BIGINT NOT NULL COMMENT '企业ID',
    `coop_type` VARCHAR(100) COMMENT '合作类型:实习基地/联合培养/产学研',
    `coop_content` TEXT COMMENT '合作内容',
    `start_date` DATE COMMENT '合作开始日期',
    `end_date` DATE COMMENT '合作结束日期',
    `contact_person` VARCHAR(50) COMMENT '对接人',
    `contact_phone` VARCHAR(20) COMMENT '联系电话',
    `agreement_file` VARCHAR(500) COMMENT '合作协议文件',
    `status` TINYINT DEFAULT 1 COMMENT '状态:1-洽谈中,2-合作中,3-已结束',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_university_id` (`university_id`),
    INDEX `idx_company_id` (`company_id`)
) COMMENT '校企合作表';

-- 公告资讯表
CREATE TABLE `announcement` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `title` VARCHAR(300) NOT NULL COMMENT '标题',
    `content` TEXT COMMENT '内容',
    `type` TINYINT COMMENT '类型:1-就业政策,2-行业动态,3-招聘会,4-就业指导',
    `cover_image` VARCHAR(500) COMMENT '封面图',
    `source` VARCHAR(100) COMMENT '来源',
    `author` VARCHAR(50) COMMENT '作者',
    `publisher_id` BIGINT COMMENT '发布者ID',
    `publisher_type` TINYINT COMMENT '发布者类型:1-管理员,2-高校',
    `view_count` INT DEFAULT 0 COMMENT '浏览次数',
    `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0-草稿,1-已发布,2-已下架',
    `publish_time` DATETIME COMMENT '发布时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_type` (`type`),
    INDEX `idx_status` (`status`),
    INDEX `idx_publish_time` (`publish_time`),
    FULLTEXT INDEX `ft_title_content` (`title`, `content`)
) COMMENT '公告资讯表';

-- 资讯订阅表
CREATE TABLE `announcement_subscription` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `subscribe_types` VARCHAR(50) COMMENT '订阅类型(逗号分隔)',
    `subscribe_keywords` VARCHAR(300) COMMENT '订阅关键词',
    `notify_method` TINYINT DEFAULT 1 COMMENT '通知方式:1-站内信,2-邮件,3-短信',
    `status` TINYINT DEFAULT 1 COMMENT '状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE INDEX `idx_user_id` (`user_id`)
) COMMENT '资讯订阅表';

-- 角色表
CREATE TABLE `sys_role` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_code` VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    `description` VARCHAR(200) COMMENT '描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '角色表';

-- 权限表
CREATE TABLE `sys_permission` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `parent_id` BIGINT DEFAULT 0 COMMENT '父权限ID',
    `name` VARCHAR(50) NOT NULL COMMENT '权限名称',
    `code` VARCHAR(100) NOT NULL COMMENT '权限编码',
    `type` TINYINT COMMENT '类型:1-菜单,2-按钮,3-接口',
    `path` VARCHAR(200) COMMENT '路由路径',
    `icon` VARCHAR(100) COMMENT '图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态',
    INDEX `idx_parent_id` (`parent_id`)
) COMMENT '权限表';

-- 用户角色关联表
CREATE TABLE `sys_user_role` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `role_id` BIGINT NOT NULL,
    UNIQUE INDEX `idx_user_role` (`user_id`, `role_id`)
) COMMENT '用户角色关联表';

-- 角色权限关联表
CREATE TABLE `sys_role_permission` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `role_id` BIGINT NOT NULL,
    `permission_id` BIGINT NOT NULL,
    UNIQUE INDEX `idx_role_permission` (`role_id`, `permission_id`)
) COMMENT '角色权限关联表';

-- 操作日志表
CREATE TABLE `sys_operation_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT COMMENT '用户ID',
    `username` VARCHAR(50) COMMENT '用户名',
    `module` VARCHAR(50) COMMENT '操作模块',
    `operation` VARCHAR(50) COMMENT '操作类型',
    `method` VARCHAR(200) COMMENT '请求方法',
    `request_url` VARCHAR(500) COMMENT '请求URL',
    `request_params` TEXT COMMENT '请求参数',
    `response_data` TEXT COMMENT '响应数据',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `user_agent` VARCHAR(500) COMMENT '用户代理',
    `execute_time` BIGINT COMMENT '执行时长(ms)',
    `status` TINYINT COMMENT '状态:0-失败,1-成功',
    `error_msg` TEXT COMMENT '错误信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_create_time` (`create_time`)
) COMMENT '操作日志表';

-- 文件上传记录表
CREATE TABLE `sys_file` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `file_name` VARCHAR(200) COMMENT '原文件名',
    `file_path` VARCHAR(500) COMMENT '存储路径',
    `file_url` VARCHAR(500) COMMENT '访问URL',
    `file_size` BIGINT COMMENT '文件大小(字节)',
    `file_type` VARCHAR(50) COMMENT '文件类型',
    `mime_type` VARCHAR(100) COMMENT 'MIME类型',
    `uploader_id` BIGINT COMMENT '上传者ID',
    `module` VARCHAR(50) COMMENT '所属模块',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_uploader_id` (`uploader_id`)
) COMMENT '文件上传记录表';

-- 插入示例模板数据
INSERT INTO `resume_template` (`template_name`, `template_image`, `template_content`, `category`, `is_free`, `use_count`, `status`) VALUES
('技术岗位模板', '/templates/tech.png', '{
  "summary": "具有X年软件开发经验，熟悉主流开发框架和技术栈，具备良好的编码习惯和团队协作能力。擅长后端开发，对系统架构设计有一定理解，能够独立完成模块开发和技术方案设计。",
  "skills": [
    {"skillName": "Java", "level": "熟练", "description": "熟悉Java核心技术，掌握多线程、集合框架、IO等"},
    {"skillName": "Spring Boot", "level": "熟练", "description": "熟练使用Spring Boot进行企业级应用开发"},
    {"skillName": "MySQL", "level": "熟悉", "description": "掌握SQL优化、索引设计、事务处理等"},
    {"skillName": "Vue.js", "level": "熟悉", "description": "能够使用Vue进行前端页面开发"}
  ],
  "educations": [
    {"schoolName": "", "major": "计算机科学与技术", "degree": "本科", "startDate": "", "endDate": ""}
  ],
  "workExperiences": [
    {"companyName": "", "position": "软件开发工程师", "startDate": "", "endDate": "", "isCurrent": false, "description": "负责系统核心模块的设计与开发，参与需求分析和技术方案评审。使用Spring Boot + MyBatis进行后端开发，编写高质量代码并进行单元测试。"}
  ],
  "projects": [
    {"projectName": "", "role": "后端开发", "startDate": "", "endDate": "", "description": "负责后端接口开发，数据库设计，系统性能优化等工作。采用RESTful API设计规范，实现前后端分离架构。"}
  ]
}', '技术类', 1, 0, 1),

('产品经理模板', '/templates/product.png', '{
  "summary": "X年产品经验，擅长用户需求分析和产品规划，具备良好的沟通协调能力和项目管理能力。善于从用户角度思考问题，能够将业务需求转化为产品方案。",
  "skills": [
    {"skillName": "需求分析", "level": "精通", "description": "擅长用户调研、竞品分析，能够准确把握用户需求"},
    {"skillName": "原型设计", "level": "熟练", "description": "熟练使用Axure、Figma等工具进行原型设计"},
    {"skillName": "数据分析", "level": "熟悉", "description": "能够使用数据分析工具进行产品数据分析"},
    {"skillName": "项目管理", "level": "熟悉", "description": "了解敏捷开发流程，能够协调团队推进项目"}
  ],
  "educations": [
    {"schoolName": "", "major": "", "degree": "本科", "startDate": "", "endDate": ""}
  ],
  "workExperiences": [
    {"companyName": "", "position": "产品经理", "startDate": "", "endDate": "", "isCurrent": false, "description": "负责产品规划和需求分析，协调研发团队完成产品迭代。主导产品从需求到上线的全流程，持续优化产品体验。"}
  ],
  "projects": [
    {"projectName": "", "role": "产品负责人", "startDate": "", "endDate": "", "description": "主导产品从0到1的设计和落地，完成用户调研、需求文档撰写、原型设计等工作。"}
  ]
}', '产品类', 1, 0, 1),

('设计师模板', '/templates/design.png', '{
  "summary": "X年设计经验，熟练使用各类设计软件，具备良好的审美能力和创意思维。注重用户体验，能够从用户角度出发进行设计，追求简洁美观的视觉效果。",
  "skills": [
    {"skillName": "Photoshop", "level": "精通", "description": "精通PS图像处理、合成、调色等技能"},
    {"skillName": "Illustrator", "level": "熟练", "description": "熟练使用AI进行矢量图形设计"},
    {"skillName": "Figma", "level": "熟练", "description": "熟练使用Figma进行UI设计和原型制作"},
    {"skillName": "Sketch", "level": "熟悉", "description": "能够使用Sketch进行界面设计"}
  ],
  "educations": [
    {"schoolName": "", "major": "视觉传达设计", "degree": "本科", "startDate": "", "endDate": ""}
  ],
  "workExperiences": [
    {"companyName": "", "position": "UI设计师", "startDate": "", "endDate": "", "isCurrent": false, "description": "负责产品界面设计，制定设计规范，输出高质量设计稿。与产品、开发紧密配合，确保设计方案落地。"}
  ],
  "projects": [
    {"projectName": "", "role": "主设计师", "startDate": "", "endDate": "", "description": "负责项目整体视觉风格定义，完成UI界面设计和设计规范制定。"}
  ]
}', '设计类', 1, 0, 1),

('应届生通用模板', '/templates/graduate.png', '{
  "summary": "应届毕业生，在校期间成绩优异，积极参与各类实践活动，具备良好的学习能力和团队协作精神。对工作充满热情，期待在实践中不断成长。",
  "skills": [
    {"skillName": "Office办公软件", "level": "熟练", "description": "熟练使用Word、Excel、PPT等办公软件"},
    {"skillName": "沟通协调", "level": "熟悉", "description": "具备良好的沟通能力和团队协作精神"}
  ],
  "educations": [
    {"schoolName": "", "major": "", "degree": "本科", "startDate": "", "endDate": ""}
  ],
  "workExperiences": [],
  "projects": [
    {"projectName": "毕业设计项目", "role": "负责人", "startDate": "", "endDate": "", "description": "独立完成毕业设计，获得优秀评价。从需求分析、方案设计到最终实现，全程独立完成。"}
  ]
}', '通用', 1, 0, 1),

('销售岗位模板', '/templates/sales.png', '{
  "summary": "X年销售经验，具备优秀的沟通能力和客户开发能力，业绩突出。善于挖掘客户需求，建立长期合作关系，多次获得销售冠军称号。",
  "skills": [
    {"skillName": "客户开发", "level": "精通", "description": "擅长新客户开发，具备丰富的客户资源积累经验"},
    {"skillName": "商务谈判", "level": "熟练", "description": "具备出色的谈判技巧，能够促成合作达成"},
    {"skillName": "市场分析", "level": "熟悉", "description": "能够进行市场调研和竞争分析"}
  ],
  "educations": [
    {"schoolName": "", "major": "市场营销", "degree": "本科", "startDate": "", "endDate": ""}
  ],
  "workExperiences": [
    {"companyName": "", "position": "销售经理", "startDate": "", "endDate": "", "isCurrent": false, "description": "负责区域市场开拓，完成销售目标，维护客户关系。带领团队完成年度销售任务，业绩增长30%以上。"}
  ],
  "projects": []
}', '销售类', 1, 0, 1);
