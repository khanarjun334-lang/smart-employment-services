-- ============================================
-- 智慧就业服务 - 数据库建表脚本
-- 文件: schema.sql
-- 说明: 仅包含表结构定义，不含初始化数据
-- 使用: 首次部署时执行此脚本创建表结构
-- ============================================
drop database smart_emp_db;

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

CREATE TABLE IF NOT EXISTS `batch_operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `task_id` VARCHAR(64) NOT NULL COMMENT '任务ID（UUID）',
    `operation_type` VARCHAR(20) NOT NULL COMMENT '操作类型：INSERT, UPDATE, DELETE, IMPORT, EXPORT',
    `table_name` VARCHAR(100) COMMENT '操作目标表名',
    `description` VARCHAR(255) COMMENT '操作描述',
    `total_count` INT DEFAULT 0 COMMENT '总数据量',
    `success_count` INT DEFAULT 0 COMMENT '成功数量',
    `fail_count` INT DEFAULT 0 COMMENT '失败数量',
    `cost_time` BIGINT DEFAULT 0 COMMENT '耗时（毫秒）',
    `status` VARCHAR(20) NOT NULL COMMENT '操作状态：SUCCESS, PARTIAL_SUCCESS, FAILED, TIMEOUT',
    `fail_reason` VARCHAR(500) COMMENT '失败原因摘要',
    `operator_id` BIGINT COMMENT '操作用户ID',
    `operator_name` VARCHAR(50) COMMENT '操作用户名',
    `operator_ip` VARCHAR(50) COMMENT '操作IP地址',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_task_id` (`task_id`),
    INDEX `idx_operation_type` (`operation_type`),
    INDEX `idx_create_time` (`create_time`),
    INDEX `idx_operator_id` (`operator_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='批量操作日志表';


-- ============================================
-- 智慧就业服务平台 - 测试数据脚本
-- 文件: test_data.sql
-- 说明: 包含各个表的测试数据，覆盖所有业务场景
-- 使用: 在执行schema.sql后执行此脚本
-- 密码: 所有用户密码均为 123456 (BCrypt加密)
-- ============================================

USE smart_emp_db;

-- 清空现有数据（按外键依赖顺序）
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE chat_message;
TRUNCATE TABLE chat_session;
TRUNCATE TABLE job_application;
TRUNCATE TABLE job_collection;
TRUNCATE TABLE job_position;
TRUNCATE TABLE job_category;
TRUNCATE TABLE resume_skill;
TRUNCATE TABLE resume_project;
TRUNCATE TABLE resume_education;
TRUNCATE TABLE resume_work_exp;
TRUNCATE TABLE resume;
TRUNCATE TABLE student_employment;
TRUNCATE TABLE university_company_coop;
TRUNCATE TABLE announcement;
TRUNCATE TABLE assessment_result;
TRUNCATE TABLE assessment_question;
TRUNCATE TABLE assessment_questionnaire;
TRUNCATE TABLE sys_notification;
TRUNCATE TABLE job_seeker;
TRUNCATE TABLE company;
TRUNCATE TABLE university;
TRUNCATE TABLE sys_user;
SET FOREIGN_KEY_CHECKS = 1;

-- ==================== 1. 用户数据 ====================
-- 密码: 123456 的BCrypt加密值
INSERT INTO `sys_user` (`id`, `username`, `password`, `email`, `phone`, `avatar`, `user_type`, `university_id`, `student_no`, `major`, `grade`, `class_name`, `status`, `create_time`) VALUES
-- 管理员
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'admin@smartemp.com', '13800000001', NULL, 4, NULL, NULL, NULL, NULL, NULL, 1, '2024-01-01 00:00:00'),
-- 企业用户
(2, 'comp001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'hr@tengxun.com', '13800000002', NULL, 2, NULL, NULL, NULL, NULL, NULL, 1, '2024-01-15 10:00:00'),
(3, 'comp002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'hr@alibaba.com', '13800000003', NULL, 2, NULL, NULL, NULL, NULL, NULL, 1, '2024-01-20 10:00:00'),
(4, 'comp003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'hr@bytedance.com', '13800000004', NULL, 2, NULL, NULL, NULL, NULL, NULL, 1, '2024-02-01 10:00:00'),
(5, 'comp004', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'hr@huawei.com', '13800000005', NULL, 2, NULL, NULL, NULL, NULL, NULL, 1, '2024-02-10 10:00:00'),
(6, 'comp005', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'hr@xiaomi.com', '13800000006', NULL, 2, NULL, NULL, NULL, NULL, NULL, 1, '2024-02-15 10:00:00'),
-- 高校用户
(7, 'univ001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'job@pku.edu.cn', '13800000007', NULL, 3, NULL, NULL, NULL, NULL, NULL, 1, '2024-01-10 10:00:00'),
(8, 'univ002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'job@tsinghua.edu.cn', '13800000008', NULL, 3, NULL, NULL, NULL, NULL, NULL, 1, '2024-01-12 10:00:00'),
(9, 'univ003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'job@fudan.edu.cn', '13800000009', NULL, 3, NULL, NULL, NULL, NULL, NULL, 1, '2024-01-15 10:00:00'),
-- 求职者用户
(10, 'seeker001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'zhangsan@qq.com', '13900000001', NULL, 1, 1, '2021001001', '计算机科学与技术', '2025届', '计科1班', 1, '2024-03-01 10:00:00'),
(11, 'seeker002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'lisi@qq.com', '13900000002', NULL, 1, 1, '2021001002', '软件工程', '2025届', '软工1班', 1, '2024-03-05 10:00:00'),
(12, 'seeker003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'wangwu@qq.com', '13900000003', NULL, 1, 2, '2021002001', '人工智能', '2025届', 'AI1班', 1, '2024-03-10 10:00:00'),
(13, 'seeker004', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'zhaoliu@qq.com', '13900000004', NULL, 1, 2, '2021002002', '数据科学', '2025届', '数据1班', 1, '2024-03-15 10:00:00'),
(14, 'seeker005', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'sunqi@qq.com', '13900000005', NULL, 1, 3, '2021003001', '电子信息', '2025届', '电信1班', 1, '2024-03-20 10:00:00'),
(15, 'seeker006', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'zhouba@qq.com', '13900000006', NULL, 1, NULL, NULL, NULL, NULL, NULL, 1, '2024-04-01 10:00:00'),
(16, 'seeker007', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'wujiu@qq.com', '13900000007', NULL, 1, NULL, NULL, NULL, NULL, NULL, 1, '2024-04-05 10:00:00'),
(17, 'seeker008', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'zhengshi@qq.com', '13900000008', NULL, 1, NULL, NULL, NULL, NULL, NULL, 1, '2024-04-10 10:00:00');

-- ==================== 2. 企业数据 ====================
INSERT INTO `company` (`id`, `user_id`, `company_name`, `company_logo`, `company_type`, `industry`, `scale`, `company_size`, `registered_capital`, `establish_date`, `legal_person`, `address`, `city`, `website`, `description`, `welfare`, `verify_status`, `verify_time`, `status`, `contact_person`, `contact_phone`, `contact_email`, `create_time`) VALUES
(1, 2, '腾讯科技有限公司', '/logos/tencent.png', '私企', '互联网/IT', '10000人以上', '10000人以上', '5000万', '1998-11-11', '马化腾', '深圳市南山区科技园腾讯大厦', '深圳', 'https://www.tencent.com', '腾讯是一家世界领先的互联网科技公司，致力于用科技丰富人们的生活。', '五险一金,年终奖,股票期权,免费三餐,健身房', 2, '2024-01-20 10:00:00', 1, '张HR', '13800000002', 'hr@tengxun.com', '2024-01-15 10:00:00'),
(2, 3, '阿里巴巴集团', '/logos/alibaba.png', '私企', '互联网/电商', '10000人以上', '10000人以上', '8000万', '1999-09-09', '马云', '杭州市余杭区阿里巴巴西溪园区', '杭州', 'https://www.alibaba.com', '阿里巴巴是全球领先的电子商务和云计算公司。', '五险一金,年终奖,股票期权,免费班车,弹性工作', 2, '2024-01-25 10:00:00', 1, '李HR', '13800000003', 'hr@alibaba.com', '2024-01-20 10:00:00'),
(3, 4, '字节跳动科技有限公司', '/logos/bytedance.png', '私企', '互联网/短视频', '10000人以上', '10000人以上', '3000万', '2012-03-09', '张一鸣', '北京市海淀区中航广场', '北京', 'https://www.bytedance.com', '字节跳动是一家全球化的科技公司，旗下产品包括抖音、今日头条等。', '五险一金,年终奖,免费三餐,租房补贴,健身房', 2, '2024-02-05 10:00:00', 1, '王HR', '13800000004', 'hr@bytedance.com', '2024-02-01 10:00:00'),
(4, 5, '华为技术有限公司', '/logos/huawei.png', '私企', '通信/电子', '10000人以上', '10000人以上', '10000万', '1987-09-15', '任正非', '深圳市龙岗区坂田华为基地', '深圳', 'https://www.huawei.com', '华为是全球领先的ICT基础设施和智能终端提供商。', '五险一金,年终奖,员工持股,免费班车,培训机会', 2, '2024-02-15 10:00:00', 1, '赵HR', '13800000005', 'hr@huawei.com', '2024-02-10 10:00:00'),
(5, 6, '小米科技有限公司', '/logos/xiaomi.png', '私企', '互联网/智能硬件', '5000-10000人', '5000-10000人', '2000万', '2010-04-06', '雷军', '北京市海淀区小米科技园', '北京', 'https://www.mi.com', '小米是一家以手机、智能硬件和IoT平台为核心的互联网公司。', '五险一金,年终奖,股票期权,员工折扣,弹性工作', 1, NULL, 0, '钱HR', '13800000006', 'hr@xiaomi.com', '2024-02-15 10:00:00');

-- ==================== 3. 高校数据 ====================
INSERT INTO `university` (`id`, `user_id`, `university_name`, `university_code`, `university_type`, `province`, `city`, `address`, `website`, `logo`, `contact_person`, `contact_phone`, `description`, `verify_status`, `verify_time`, `create_time`) VALUES
(1, 7, '北京大学', '10001', '985', '北京', '北京', '北京市海淀区颐和园路5号', 'https://www.pku.edu.cn', '/logos/pku.png', '就业指导中心张老师', '13800000007', '北京大学创办于1898年，是中国第一所国立综合性大学。', 2, '2024-01-15 10:00:00', '2024-01-10 10:00:00'),
(2, 8, '清华大学', '10003', '985', '北京', '北京', '北京市海淀区清华园1号', 'https://www.tsinghua.edu.cn', '/logos/tsinghua.png', '就业指导中心李老师', '13800000008', '清华大学是中国著名高等学府，坐落于北京西北郊风景秀丽的清华园。', 2, '2024-01-18 10:00:00', '2024-01-12 10:00:00'),
(3, 9, '复旦大学', '10246', '985', '上海', '上海', '上海市杨浦区邯郸路220号', 'https://www.fudan.edu.cn', '/logos/fudan.png', '就业指导中心王老师', '13800000009', '复旦大学是中国人自主创办的第一所高等院校。', 2, '2024-01-20 10:00:00', '2024-01-15 10:00:00');

-- ==================== 4. 求职者信息数据 ====================
INSERT INTO `job_seeker` (`id`, `user_id`, `real_name`, `gender`, `birthday`, `id_card`, `education`, `graduate_school`, `major`, `graduate_year`, `work_years`, `current_city`, `expected_city`, `expected_salary_min`, `expected_salary_max`, `expected_industry`, `expected_position`, `job_status`, `self_introduction`, `create_time`) VALUES
(1, 10, '张三', 1, '2000-05-15', '110101200005150011', '本科', '北京大学', '计算机科学与技术', 2025, '应届', '北京', '北京,上海,深圳', 15000, 25000, '互联网/IT', 'Java开发工程师', 3, '北京大学计算机专业应届毕业生，熟悉Java、Spring Boot等技术栈，有多个项目实践经验。', '2024-03-01 10:00:00'),
(2, 11, '李四', 1, '2000-08-20', '110101200008200022', '本科', '北京大学', '软件工程', 2025, '应届', '北京', '北京,杭州', 12000, 20000, '互联网/IT', '前端开发工程师', 3, '软件工程专业，擅长Vue.js、React等前端技术，有良好的UI设计感。', '2024-03-05 10:00:00'),
(3, 12, '王五', 1, '2000-03-10', '310101200003100033', '硕士', '清华大学', '人工智能', 2025, '应届', '北京', '北京,深圳', 25000, 40000, '互联网/AI', '算法工程师', 3, '清华大学AI专业硕士，研究方向为深度学习和计算机视觉，发表过多篇论文。', '2024-03-10 10:00:00'),
(4, 13, '赵六', 2, '2000-11-25', '310101200011250044', '本科', '清华大学', '数据科学', 2025, '应届', '北京', '北京,上海,杭州', 18000, 30000, '互联网/大数据', '数据分析师', 3, '数据科学专业，熟悉Python、SQL、机器学习等，有数据分析实习经验。', '2024-03-15 10:00:00'),
(5, 14, '孙七', 1, '2000-07-08', '310101200007080055', '本科', '复旦大学', '电子信息', 2025, '应届', '上海', '上海,深圳', 12000, 18000, '通信/电子', '嵌入式开发工程师', 3, '电子信息专业，熟悉C/C++、嵌入式系统开发，有硬件项目经验。', '2024-03-20 10:00:00'),
(6, 15, '周八', 2, '1998-02-14', '440101199802140066', '本科', '中山大学', '市场营销', 2022, '3年', '广州', '广州,深圳', 10000, 15000, '互联网/电商', '产品运营', 1, '3年产品运营经验，熟悉用户增长和活动策划，有成功案例。', '2024-04-01 10:00:00'),
(7, 16, '吴九', 1, '1997-09-30', '330101199709300077', '硕士', '浙江大学', '计算机科学', 2021, '3年', '杭州', '杭州,上海', 25000, 35000, '互联网/IT', '后端开发工程师', 1, '3年Java开发经验，熟悉微服务架构，有大型项目经验。', '2024-04-05 10:00:00'),
(8, 17, '郑十', 2, '1999-12-01', '320101199912010088', '本科', '南京大学', '软件工程', 2023, '1年', '南京', '南京,上海,杭州', 12000, 18000, '互联网/IT', '测试工程师', 2, '1年软件测试经验，熟悉自动化测试，目前离职找工作中。', '2024-04-10 10:00:00');


-- ==================== 5. 职位分类数据 ====================
INSERT INTO `job_category` (`id`, `parent_id`, `name`, `sort_order`, `status`) VALUES
(1, 0, '技术', 1, 1),
(2, 0, '产品', 2, 1),
(3, 0, '设计', 3, 1),
(4, 0, '运营', 4, 1),
(5, 0, '销售', 5, 1),
(6, 0, '市场', 6, 1),
(7, 0, '人事', 7, 1),
(8, 0, '财务', 8, 1),
(11, 1, 'Java开发', 1, 1),
(12, 1, '前端开发', 2, 1),
(13, 1, 'Python开发', 3, 1),
(14, 1, '算法工程师', 4, 1),
(15, 1, '测试工程师', 5, 1),
(16, 1, '运维工程师', 6, 1),
(21, 2, '产品经理', 1, 1),
(22, 2, '产品助理', 2, 1),
(31, 3, 'UI设计师', 1, 1),
(32, 3, '平面设计师', 2, 1),
(41, 4, '内容运营', 1, 1),
(42, 4, '用户运营', 2, 1),
(51, 5, '销售代表', 1, 1),
(52, 5, '销售经理', 2, 1);

-- ==================== 6. 职位数据 ====================
INSERT INTO `job_position` (`id`, `company_id`, `publisher_id`, `title`, `category_id`, `job_type`, `education`, `experience`, `salary_min`, `salary_max`, `salary_unit`, `city`, `district`, `address`, `recruit_num`, `description`, `requirement`, `welfare`, `keywords`, `view_count`, `apply_count`, `is_top`, `is_urgent`, `status`, `publish_time`, `expire_time`, `create_time`) VALUES
(1, 1, 2, 'Java高级开发工程师', 11, 1, '本科', '3-5年', 25000, 40000, '月', '深圳', '南山区', '科技园腾讯大厦', 5, '负责腾讯核心业务系统的开发和维护，参与系统架构设计，解决技术难题。', '1. 本科及以上学历，计算机相关专业\n2. 3年以上Java开发经验\n3. 熟悉Spring Boot、MyBatis等框架\n4. 熟悉MySQL、Redis等数据库\n5. 有大型项目经验优先', '五险一金,年终奖,股票期权,免费三餐', 'Java,Spring Boot,微服务', 520, 35, 1, 0, 1, '2024-06-01 10:00:00', '2025-06-01 10:00:00', '2024-06-01 10:00:00'),
(2, 1, 2, '前端开发工程师', 12, 1, '本科', '1-3年', 18000, 30000, '月', '深圳', '南山区', '科技园腾讯大厦', 3, '负责腾讯产品的前端开发，与产品、设计紧密配合，打造优秀的用户体验。', '1. 本科及以上学历\n2. 1年以上前端开发经验\n3. 熟悉Vue.js或React\n4. 熟悉HTML5、CSS3、JavaScript\n5. 有良好的代码习惯', '五险一金,年终奖,免费三餐,弹性工作', 'Vue,React,前端', 380, 28, 0, 0, 1, '2024-06-05 10:00:00', '2025-06-05 10:00:00', '2024-06-05 10:00:00'),
(3, 2, 3, '算法工程师', 14, 1, '硕士', '1-3年', 30000, 50000, '月', '杭州', '余杭区', '阿里巴巴西溪园区', 2, '负责推荐算法、搜索算法的研发和优化，提升用户体验和业务指标。', '1. 硕士及以上学历，计算机、数学相关专业\n2. 熟悉机器学习、深度学习算法\n3. 熟悉Python、TensorFlow/PyTorch\n4. 有推荐系统或搜索引擎经验优先', '五险一金,年终奖,股票期权,免费班车', '算法,机器学习,推荐系统', 450, 22, 1, 1, 1, '2024-06-10 10:00:00', '2025-06-10 10:00:00', '2024-06-10 10:00:00'),
(4, 2, 3, '产品经理', 21, 1, '本科', '3-5年', 25000, 40000, '月', '杭州', '余杭区', '阿里巴巴西溪园区', 2, '负责电商产品的规划和设计，推动产品迭代，提升用户体验和商业价值。', '1. 本科及以上学历\n2. 3年以上产品经验\n3. 熟悉电商业务\n4. 有数据分析能力\n5. 良好的沟通协调能力', '五险一金,年终奖,弹性工作,免费班车', '产品经理,电商,用户体验', 320, 18, 0, 0, 1, '2024-06-15 10:00:00', '2025-06-15 10:00:00', '2024-06-15 10:00:00'),
(5, 3, 4, 'Python开发工程师', 13, 1, '本科', '1-3年', 20000, 35000, '月', '北京', '海淀区', '中航广场字节跳动', 4, '负责后端服务开发，支撑抖音、今日头条等产品的业务需求。', '1. 本科及以上学历\n2. 1年以上Python开发经验\n3. 熟悉Django或Flask框架\n4. 熟悉MySQL、Redis\n5. 有高并发系统经验优先', '五险一金,年终奖,免费三餐,租房补贴', 'Python,Django,后端', 410, 30, 0, 1, 1, '2024-06-20 10:00:00', '2025-06-20 10:00:00', '2024-06-20 10:00:00'),
(6, 3, 4, 'UI设计师', 31, 1, '本科', '1-3年', 15000, 25000, '月', '北京', '海淀区', '中航广场字节跳动', 2, '负责产品界面设计，制定设计规范，与产品、开发紧密配合。', '1. 本科及以上学历，设计相关专业\n2. 1年以上UI设计经验\n3. 熟练使用Figma、Sketch等设计工具\n4. 有良好的审美和创意能力', '五险一金,年终奖,免费三餐,健身房', 'UI设计,Figma,视觉设计', 280, 15, 0, 0, 1, '2024-06-25 10:00:00', '2025-06-25 10:00:00', '2024-06-25 10:00:00'),
(7, 4, 5, '嵌入式开发工程师', 16, 1, '本科', '1-3年', 18000, 30000, '月', '深圳', '龙岗区', '坂田华为基地', 5, '负责华为终端产品的嵌入式软件开发，参与产品从设计到量产的全流程。', '1. 本科及以上学历，电子、计算机相关专业\n2. 熟悉C/C++编程\n3. 熟悉嵌入式Linux开发\n4. 有驱动开发经验优先', '五险一金,年终奖,员工持股,培训机会', '嵌入式,C/C++,Linux', 350, 25, 0, 0, 1, '2024-07-01 10:00:00', '2025-07-01 10:00:00', '2024-07-01 10:00:00'),
(8, 4, 5, '测试工程师', 15, 1, '本科', '1-3年', 15000, 25000, '月', '深圳', '龙岗区', '坂田华为基地', 3, '负责产品的测试工作，编写测试用例，执行测试，跟踪缺陷。', '1. 本科及以上学历\n2. 1年以上测试经验\n3. 熟悉测试流程和方法\n4. 有自动化测试经验优先', '五险一金,年终奖,免费班车,培训机会', '测试,自动化测试,质量保证', 220, 12, 0, 0, 1, '2024-07-05 10:00:00', '2025-07-05 10:00:00', '2024-07-05 10:00:00'),
(9, 1, 2, '实习生-Java开发', 11, 3, '本科', '在校生', 200, 300, '日', '深圳', '南山区', '科技园腾讯大厦', 10, '参与腾讯业务系统的开发，在导师指导下完成开发任务，学习企业级开发流程。', '1. 本科及以上在读学生\n2. 计算机相关专业\n3. 熟悉Java基础\n4. 每周至少实习4天\n5. 实习期3个月以上', '免费三餐,实习补贴,转正机会', 'Java,实习,应届生', 680, 55, 1, 0, 1, '2024-07-10 10:00:00', '2025-01-10 10:00:00', '2024-07-10 10:00:00'),
(10, 2, 3, '实习生-数据分析', 14, 3, '本科', '在校生', 180, 250, '日', '杭州', '余杭区', '阿里巴巴西溪园区', 5, '参与数据分析项目，学习数据处理和分析方法，输出数据报告。', '1. 本科及以上在读学生\n2. 数学、统计、计算机相关专业\n3. 熟悉Python或SQL\n4. 每周至少实习3天', '免费班车,实习补贴,转正机会', '数据分析,Python,实习', 420, 38, 0, 0, 1, '2024-07-15 10:00:00', '2025-01-15 10:00:00', '2024-07-15 10:00:00');


-- ==================== 7. 简历数据 ====================
INSERT INTO `resume` (`id`, `user_id`, `resume_name`, `template_id`, `real_name`, `email`, `phone`, `expected_position`, `expected_salary`, `expected_city`, `address`, `summary`, `is_default`, `is_public`, `view_count`, `download_count`, `completeness`, `status`, `create_time`) VALUES
(1, 10, '张三的简历', 1, '张三', 'zhangsan@qq.com', '13900000001', 'Java开发工程师', '15K-25K', '北京,上海,深圳', '北京市海淀区', '北京大学计算机专业应届毕业生，熟悉Java、Spring Boot等技术栈，有多个项目实践经验。学习能力强，对技术充满热情。', 1, 1, 120, 5, 85, 1, '2024-03-01 10:00:00'),
(2, 11, '李四的简历', 1, '李四', 'lisi@qq.com', '13900000002', '前端开发工程师', '12K-20K', '北京,杭州', '北京市海淀区', '软件工程专业，擅长Vue.js、React等前端技术，有良好的UI设计感。注重代码质量和用户体验。', 1, 1, 95, 3, 80, 1, '2024-03-05 10:00:00'),
(3, 12, '王五的简历', 1, '王五', 'wangwu@qq.com', '13900000003', '算法工程师', '25K-40K', '北京,深圳', '北京市海淀区', '清华大学AI专业硕士，研究方向为深度学习和计算机视觉，发表过多篇论文。具备扎实的数学基础和编程能力。', 1, 1, 180, 8, 90, 1, '2024-03-10 10:00:00'),
(4, 13, '赵六的简历', 1, '赵六', 'zhaoliu@qq.com', '13900000004', '数据分析师', '18K-30K', '北京,上海,杭州', '北京市海淀区', '数据科学专业，熟悉Python、SQL、机器学习等，有数据分析实习经验。善于从数据中发现问题和机会。', 1, 1, 85, 2, 75, 1, '2024-03-15 10:00:00'),
(5, 14, '孙七的简历', 1, '孙七', 'sunqi@qq.com', '13900000005', '嵌入式开发工程师', '12K-18K', '上海,深圳', '上海市杨浦区', '电子信息专业，熟悉C/C++、嵌入式系统开发，有硬件项目经验。动手能力强，喜欢钻研技术。', 1, 1, 65, 1, 70, 1, '2024-03-20 10:00:00'),
(6, 15, '周八的简历', 2, '周八', 'zhouba@qq.com', '13900000006', '产品运营', '10K-15K', '广州,深圳', '广州市天河区', '3年产品运营经验，熟悉用户增长和活动策划，有成功案例。数据驱动，注重结果。', 1, 1, 55, 2, 85, 1, '2024-04-01 10:00:00'),
(7, 16, '吴九的简历', 1, '吴九', 'wujiu@qq.com', '13900000007', '后端开发工程师', '25K-35K', '杭州,上海', '杭州市西湖区', '3年Java开发经验，熟悉微服务架构，有大型项目经验。技术扎实，善于解决复杂问题。', 1, 1, 150, 6, 90, 1, '2024-04-05 10:00:00'),
(8, 17, '郑十的简历', 1, '郑十', 'zhengshi@qq.com', '13900000008', '测试工程师', '12K-18K', '南京,上海,杭州', '南京市鼓楼区', '1年软件测试经验，熟悉自动化测试，目前离职找工作中。认真负责，注重细节。', 1, 1, 45, 1, 75, 1, '2024-04-10 10:00:00');

-- ==================== 8. 简历教育经历 ====================
INSERT INTO `resume_education` (`id`, `resume_id`, `school_name`, `major`, `degree`, `start_date`, `end_date`, `description`, `sort_order`) VALUES
(1, 1, '北京大学', '计算机科学与技术', '本科', '2021-09-01', '2025-06-30', 'GPA 3.8/4.0，获得校级奖学金，参与多个科研项目', 1),
(2, 2, '北京大学', '软件工程', '本科', '2021-09-01', '2025-06-30', 'GPA 3.6/4.0，获得优秀学生称号', 1),
(3, 3, '清华大学', '人工智能', '硕士', '2022-09-01', '2025-06-30', '研究方向：深度学习与计算机视觉，发表SCI论文2篇', 1),
(4, 3, '武汉大学', '计算机科学与技术', '本科', '2018-09-01', '2022-06-30', 'GPA 3.9/4.0，保研清华', 2),
(5, 4, '清华大学', '数据科学', '本科', '2021-09-01', '2025-06-30', 'GPA 3.7/4.0，数学建模竞赛省级一等奖', 1),
(6, 5, '复旦大学', '电子信息', '本科', '2021-09-01', '2025-06-30', 'GPA 3.5/4.0，电子设计竞赛国家二等奖', 1),
(7, 6, '中山大学', '市场营销', '本科', '2018-09-01', '2022-06-30', 'GPA 3.4/4.0，学生会宣传部部长', 1),
(8, 7, '浙江大学', '计算机科学', '硕士', '2018-09-01', '2021-06-30', '研究方向：分布式系统', 1),
(9, 7, '浙江大学', '软件工程', '本科', '2014-09-01', '2018-06-30', 'GPA 3.8/4.0，ACM竞赛银奖', 2),
(10, 8, '南京大学', '软件工程', '本科', '2019-09-01', '2023-06-30', 'GPA 3.5/4.0，软件测试课程优秀', 1);

-- ==================== 9. 简历工作经历 ====================
INSERT INTO `resume_work_exp` (`id`, `resume_id`, `company_name`, `position`, `department`, `start_date`, `end_date`, `is_current`, `description`, `sort_order`) VALUES
(1, 6, '网易游戏', '产品运营', '运营部', '2022-07-01', '2024-03-31', 0, '负责游戏产品的日常运营，策划并执行多次活动，用户活跃度提升30%', 1),
(2, 7, '蚂蚁集团', 'Java开发工程师', '技术部', '2021-07-01', '2024-03-31', 0, '负责支付系统核心模块开发，参与系统架构优化，系统性能提升50%', 1),
(3, 8, '苏宁易购', '测试工程师', '质量部', '2023-07-01', '2024-09-30', 0, '负责电商系统测试，编写自动化测试脚本，发现并跟踪缺陷200+', 1);

-- ==================== 10. 简历项目经历 ====================
INSERT INTO `resume_project` (`id`, `resume_id`, `project_name`, `role`, `start_date`, `end_date`, `description`, `achievement`, `sort_order`) VALUES
(1, 1, '智慧校园管理系统', '后端开发', '2024-03-01', '2024-06-30', '基于Spring Boot + Vue的校园管理系统，包含学生管理、课程管理、成绩管理等模块', '独立完成后端开发，系统已在学院试运行', 1),
(2, 1, '在线考试系统', '全栈开发', '2023-09-01', '2023-12-31', '支持在线考试、自动阅卷、成绩统计的考试系统', '获得课程设计优秀奖', 2),
(3, 2, '电商前端重构项目', '前端开发', '2024-01-01', '2024-05-31', '使用Vue3重构电商网站前端，优化用户体验和页面性能', '页面加载速度提升40%', 1),
(4, 3, '图像识别系统', '算法开发', '2023-06-01', '2024-03-31', '基于深度学习的图像分类和目标检测系统', '准确率达到95%以上，发表论文1篇', 1),
(5, 4, '用户行为分析平台', '数据分析', '2024-01-01', '2024-04-30', '分析用户行为数据，构建用户画像，支持精准营销', '帮助业务部门提升转化率15%', 1),
(6, 5, '智能家居控制系统', '嵌入式开发', '2023-09-01', '2024-03-31', '基于STM32的智能家居控制系统，支持手机APP远程控制', '获得电子设计竞赛国家二等奖', 1),
(7, 7, '分布式订单系统', '后端开发', '2022-01-01', '2023-06-30', '高并发分布式订单处理系统，支持百万级QPS', '系统稳定运行，支撑双11大促', 1);

-- ==================== 11. 简历技能 ====================
INSERT INTO `resume_skill` (`id`, `resume_id`, `skill_name`, `proficiency`, `level`, `description`, `sort_order`) VALUES
(1, 1, 'Java', 3, '精通', '熟悉Java核心技术，多线程、集合框架、JVM调优', 1),
(2, 1, 'Spring Boot', 2, '熟练', '熟练使用Spring Boot进行企业级应用开发', 2),
(3, 1, 'MySQL', 2, '熟练', '掌握SQL优化、索引设计、事务处理', 3),
(4, 2, 'Vue.js', 3, '精通', '精通Vue3、Vuex、Vue Router', 1),
(5, 2, 'JavaScript', 3, '精通', '熟悉ES6+、TypeScript', 2),
(6, 2, 'CSS', 2, '熟练', '熟悉CSS3、Sass、响应式设计', 3),
(7, 3, 'Python', 3, '精通', '熟悉Python数据处理和机器学习库', 1),
(8, 3, 'TensorFlow', 2, '熟练', '熟练使用TensorFlow进行深度学习模型开发', 2),
(9, 3, '机器学习', 2, '熟练', '熟悉常用机器学习算法和模型', 3),
(10, 4, 'Python', 2, '熟练', '熟悉Python数据分析库', 1),
(11, 4, 'SQL', 3, '精通', '精通SQL查询和数据处理', 2),
(12, 5, 'C/C++', 3, '精通', '精通C/C++编程', 1),
(13, 5, '嵌入式Linux', 2, '熟练', '熟悉嵌入式Linux开发', 2),
(14, 7, 'Java', 3, '精通', '精通Java核心技术和微服务架构', 1),
(15, 7, 'Spring Cloud', 2, '熟练', '熟练使用Spring Cloud构建微服务', 2),
(16, 8, '自动化测试', 2, '熟练', '熟悉Selenium、JMeter等测试工具', 1);


-- ==================== 12. 简历投递记录 ====================
-- 状态: 1-已投递, 2-已查看, 3-邀请面试, 4-不合适, 5-已录用
-- 面试状态: 0-无面试, 1-待确认, 2-已接受, 3-已拒绝, 4-已完成, 5-已取消
INSERT INTO `job_application` (`id`, `job_id`, `user_id`, `resume_id`, `company_id`, `status`, `apply_time`, `view_time`, `feedback`, `interview_time`, `interview_address`, `interview_remark`, `interview_status`, `create_time`) VALUES
-- 张三的投递记录
(1, 1, 10, 1, 1, 3, '2024-08-01 10:00:00', '2024-08-02 09:00:00', '简历不错，邀请面试', '2024-08-10 14:00:00', '深圳市南山区科技园腾讯大厦3楼', '请携带身份证和学生证', 2, '2024-08-01 10:00:00'),
(2, 9, 10, 1, 1, 5, '2024-07-15 10:00:00', '2024-07-16 09:00:00', '表现优秀，录用', '2024-07-20 10:00:00', '深圳市南山区科技园腾讯大厦3楼', '实习面试', 4, '2024-07-15 10:00:00'),
(3, 5, 10, 1, 3, 2, '2024-08-05 10:00:00', '2024-08-06 09:00:00', NULL, NULL, NULL, NULL, 0, '2024-08-05 10:00:00'),
-- 李四的投递记录
(4, 2, 11, 2, 1, 3, '2024-08-02 10:00:00', '2024-08-03 09:00:00', '技术不错，邀请面试', '2024-08-12 14:00:00', '深圳市南山区科技园腾讯大厦3楼', '前端技术面试', 1, '2024-08-02 10:00:00'),
(5, 6, 11, 2, 3, 4, '2024-08-03 10:00:00', '2024-08-04 09:00:00', '经验不足，暂不合适', NULL, NULL, NULL, 0, '2024-08-03 10:00:00'),
-- 王五的投递记录
(6, 3, 12, 3, 2, 3, '2024-08-10 10:00:00', '2024-08-11 09:00:00', '背景优秀，邀请面试', '2024-08-20 10:00:00', '杭州市余杭区阿里巴巴西溪园区', '算法面试，请准备算法题', 2, '2024-08-10 10:00:00'),
(7, 10, 12, 3, 2, 2, '2024-08-12 10:00:00', '2024-08-13 09:00:00', NULL, NULL, NULL, NULL, 0, '2024-08-12 10:00:00'),
-- 赵六的投递记录
(8, 10, 13, 4, 2, 3, '2024-08-15 10:00:00', '2024-08-16 09:00:00', '数据分析能力不错', '2024-08-25 14:00:00', '杭州市余杭区阿里巴巴西溪园区', '数据分析实习面试', 3, '2024-08-15 10:00:00'),
(9, 4, 13, 4, 2, 1, '2024-08-18 10:00:00', NULL, NULL, NULL, NULL, NULL, 0, '2024-08-18 10:00:00'),
-- 孙七的投递记录
(10, 7, 14, 5, 4, 2, '2024-08-20 10:00:00', '2024-08-21 09:00:00', NULL, NULL, NULL, NULL, 0, '2024-08-20 10:00:00'),
(11, 8, 14, 5, 4, 1, '2024-08-22 10:00:00', NULL, NULL, NULL, NULL, NULL, 0, '2024-08-22 10:00:00'),
-- 周八的投递记录
(12, 4, 15, 6, 2, 4, '2024-08-25 10:00:00', '2024-08-26 09:00:00', '岗位要求不匹配', NULL, NULL, NULL, 0, '2024-08-25 10:00:00'),
-- 吴九的投递记录
(13, 1, 16, 7, 1, 3, '2024-09-01 10:00:00', '2024-09-02 09:00:00', '经验丰富，邀请面试', '2024-09-10 10:00:00', '深圳市南山区科技园腾讯大厦3楼', '技术面试+HR面试', 4, '2024-09-01 10:00:00'),
(14, 5, 16, 7, 3, 5, '2024-09-05 10:00:00', '2024-09-06 09:00:00', '技术能力强，录用', '2024-09-15 10:00:00', '北京市海淀区中航广场', '已发offer', 4, '2024-09-05 10:00:00'),
-- 郑十的投递记录
(15, 8, 17, 8, 4, 2, '2024-09-10 10:00:00', '2024-09-11 09:00:00', NULL, NULL, NULL, NULL, 0, '2024-09-10 10:00:00');

-- ==================== 13. 职位收藏 ====================
INSERT INTO `job_collection` (`id`, `user_id`, `job_id`, `create_time`) VALUES
(1, 10, 1, '2024-07-20 10:00:00'),
(2, 10, 3, '2024-07-22 10:00:00'),
(3, 10, 5, '2024-07-25 10:00:00'),
(4, 11, 2, '2024-07-21 10:00:00'),
(5, 11, 6, '2024-07-23 10:00:00'),
(6, 12, 3, '2024-07-24 10:00:00'),
(7, 12, 10, '2024-07-26 10:00:00'),
(8, 13, 4, '2024-07-27 10:00:00'),
(9, 13, 10, '2024-07-28 10:00:00'),
(10, 14, 7, '2024-07-29 10:00:00'),
(11, 14, 8, '2024-07-30 10:00:00'),
(12, 16, 1, '2024-08-01 10:00:00'),
(13, 16, 5, '2024-08-02 10:00:00'),
(14, 17, 8, '2024-08-03 10:00:00');

-- ==================== 14. 聊天会话 ====================
-- 注意: idx_users 唯一索引在 (user_id_a, user_id_b) 上，同一对用户只能有一个会话
INSERT INTO `chat_session` (`id`, `session_type`, `user_id_a`, `user_id_b`, `job_id`, `last_message`, `last_message_time`, `unread_count_a`, `unread_count_b`, `status`, `create_time`) VALUES
(1, 1, 10, 2, 1, '好的，我会准时参加面试', '2024-08-08 15:30:00', 0, 1, 1, '2024-08-01 10:00:00'),
(2, 1, 11, 2, 2, '请问面试需要准备什么？', '2024-08-10 09:00:00', 1, 0, 1, '2024-08-02 10:00:00'),
(3, 1, 12, 3, 3, '好的，我会准备算法题', '2024-08-18 14:00:00', 0, 0, 1, '2024-08-10 10:00:00'),
(4, 1, 16, 2, 1, '面试已完成，等待结果', '2024-09-10 16:00:00', 0, 0, 1, '2024-09-01 10:00:00'),
(5, 1, 13, 3, 4, '收到，期待面试', '2024-08-20 10:00:00', 0, 0, 1, '2024-08-18 10:00:00');

-- ==================== 15. 聊天消息 ====================
INSERT INTO `chat_message` (`id`, `session_id`, `sender_id`, `receiver_id`, `content`, `msg_type`, `is_read`, `create_time`) VALUES
-- 会话1的消息 (张三与腾讯HR)
(1, 1, 2, 10, '您好，我们已收到您的简历，想邀请您参加面试', 1, 1, '2024-08-02 09:30:00'),
(2, 1, 10, 2, '好的，请问面试时间是什么时候？', 1, 1, '2024-08-02 10:00:00'),
(3, 1, 2, 10, '面试时间是8月10日下午2点，地点在腾讯大厦3楼', 1, 1, '2024-08-02 10:30:00'),
(4, 1, 10, 2, '好的，我会准时参加面试', 1, 0, '2024-08-08 15:30:00'),
-- 会话2的消息 (李四与腾讯HR)
(5, 2, 2, 11, '您好，邀请您参加前端开发岗位面试', 1, 1, '2024-08-03 09:30:00'),
(6, 2, 11, 2, '请问面试需要准备什么？', 1, 0, '2024-08-10 09:00:00'),
-- 会话3的消息 (王五与阿里HR)
(7, 3, 3, 12, '您好，邀请您参加算法工程师面试', 1, 1, '2024-08-11 10:00:00'),
(8, 3, 12, 3, '好的，请问面试形式是什么？', 1, 1, '2024-08-11 14:00:00'),
(9, 3, 3, 12, '线下面试，请准备算法题，可能会有手写代码环节', 1, 1, '2024-08-11 15:00:00'),
(10, 3, 12, 3, '好的，我会准备算法题', 1, 1, '2024-08-18 14:00:00'),
-- 会话4的消息 (吴九与腾讯HR)
(11, 4, 2, 16, '您好，邀请您参加Java高级开发岗位面试', 1, 1, '2024-09-02 10:00:00'),
(12, 4, 16, 2, '好的，我会准时参加', 1, 1, '2024-09-02 14:00:00'),
(13, 4, 16, 2, '面试已完成，等待结果', 1, 1, '2024-09-10 16:00:00'),
-- 会话5的消息 (赵六与阿里HR)
(14, 5, 3, 13, '您好，邀请您参加产品经理岗位面试', 1, 1, '2024-08-19 10:00:00'),
(15, 5, 13, 3, '收到，期待面试', 1, 1, '2024-08-20 10:00:00');


-- ==================== 16. 公告资讯 ====================
-- 类型: 1-就业政策, 2-行业动态, 3-招聘会, 4-就业指导
-- 发布者类型: 1-管理员, 2-高校
INSERT INTO `announcement` (`id`, `title`, `content`, `type`, `cover_image`, `source`, `author`, `publisher_id`, `publisher_type`, `view_count`, `is_top`, `status`, `publish_time`, `create_time`) VALUES
-- 管理员发布的公告
(1, '2025届毕业生就业政策解读', '为帮助2025届毕业生更好地了解就业政策，现将相关政策要点解读如下：\n\n一、就业补贴政策\n应届毕业生到中小微企业就业，可享受一次性就业补贴...\n\n二、创业扶持政策\n毕业生自主创业可申请创业担保贷款，最高额度20万元...\n\n三、基层就业政策\n到基层就业的毕业生可享受学费补偿、国家助学贷款代偿等优惠政策...', 1, '/images/policy.jpg', '人力资源和社会保障部', '管理员', 1, 1, 580, 1, 1, '2024-06-01 10:00:00', '2024-06-01 10:00:00'),
(2, '2024年互联网行业薪资报告', '根据最新调研数据，2024年互联网行业薪资情况如下：\n\n一、整体薪资水平\n互联网行业平均薪资较去年增长8%...\n\n二、热门岗位薪资\n算法工程师平均月薪35K，Java开发平均月薪25K...\n\n三、城市薪资差异\n北京、上海、深圳薪资水平最高，杭州紧随其后...', 2, '/images/salary.jpg', '智联招聘', '管理员', 1, 1, 1250, 0, 1, '2024-06-15 10:00:00', '2024-06-15 10:00:00'),
(3, '2024秋季校园招聘会通知', '为促进高校毕业生就业，现定于2024年9月举办秋季校园招聘会：\n\n时间：2024年9月20日-22日\n地点：北京国际会议中心\n\n参会企业：腾讯、阿里巴巴、字节跳动、华为等500+知名企业\n\n招聘岗位：技术、产品、设计、运营等各类岗位\n\n请有意向的同学提前准备简历，准时参加！', 3, '/images/jobfair.jpg', '智慧就业服务平台', '管理员', 1, 1, 2100, 1, 1, '2024-08-01 10:00:00', '2024-08-01 10:00:00'),
(4, '简历撰写技巧分享', '一份好的简历是求职成功的第一步，以下是简历撰写的几点建议：\n\n一、简历结构\n建议采用"个人信息-教育背景-工作/项目经历-技能特长"的结构...\n\n二、内容要点\n突出与目标岗位相关的经历和技能，用数据量化成果...\n\n三、格式规范\n保持简洁清晰，控制在1-2页，使用PDF格式投递...', 4, '/images/resume.jpg', '智慧就业服务平台', '管理员', 1, 1, 890, 0, 1, '2024-07-01 10:00:00', '2024-07-01 10:00:00'),
-- 北京大学发布的公告
(5, '北京大学2025届毕业生就业动员大会通知', '各位2025届毕业生：\n\n为帮助同学们更好地规划职业发展，学校将举办就业动员大会：\n\n时间：2024年9月5日 14:00\n地点：百周年纪念讲堂\n\n内容：\n1. 就业形势分析\n2. 就业政策解读\n3. 优秀校友经验分享\n\n请各位同学准时参加！', 4, '/images/pku.jpg', '北京大学就业指导中心', '张老师', 7, 2, 320, 0, 1, '2024-08-20 10:00:00', '2024-08-20 10:00:00'),
(6, '北京大学专场招聘会预告', '腾讯、阿里巴巴、字节跳动将于9月来我校举办专场招聘会：\n\n腾讯专场：9月10日\n阿里专场：9月12日\n字节专场：9月15日\n\n地点：就业指导中心多功能厅\n\n请有意向的同学提前投递简历！', 3, '/images/pku_fair.jpg', '北京大学就业指导中心', '张老师', 7, 2, 450, 1, 1, '2024-08-25 10:00:00', '2024-08-25 10:00:00'),
-- 清华大学发布的公告
(7, '清华大学AI人才培养计划启动', '为培养更多AI领域人才，清华大学与多家企业联合启动AI人才培养计划：\n\n合作企业：华为、百度、商汤科技等\n\n培养内容：\n1. AI基础理论课程\n2. 企业实践项目\n3. 导师一对一指导\n\n报名条件：计算机、人工智能相关专业研究生\n\n有意向的同学请联系就业指导中心报名！', 2, '/images/tsinghua_ai.jpg', '清华大学就业指导中心', '李老师', 8, 2, 680, 0, 1, '2024-07-15 10:00:00', '2024-07-15 10:00:00'),
-- 复旦大学发布的公告
(8, '复旦大学长三角企业对接会', '为促进毕业生在长三角地区就业，学校将举办长三角企业对接会：\n\n时间：2024年9月25日\n地点：复旦大学光华楼\n\n参会企业：上海、杭州、苏州、南京等地知名企业50+\n\n欢迎各位同学参加！', 3, '/images/fudan.jpg', '复旦大学就业指导中心', '王老师', 9, 2, 280, 0, 1, '2024-08-30 10:00:00', '2024-08-30 10:00:00');

-- ==================== 17. 测评问卷 ====================
INSERT INTO `assessment_questionnaire` (`id`, `title`, `description`, `type`, `question_count`, `time_limit`, `status`, `create_time`) VALUES
(1, '职业兴趣测评', '通过本测评了解您的职业兴趣类型，帮助您找到适合的职业方向。本测评基于霍兰德职业兴趣理论设计。', 1, 30, 20, 1, '2024-01-01 10:00:00'),
(2, '职业能力测评', '评估您的职业能力水平，包括逻辑思维、语言表达、数据分析等多个维度。', 2, 40, 30, 1, '2024-01-01 10:00:00'),
(3, '性格特质测评', '了解您的性格特点，帮助您在职场中更好地发挥优势，规避劣势。', 3, 25, 15, 1, '2024-01-01 10:00:00');

-- ==================== 18. 测评题目（示例） ====================
INSERT INTO `assessment_question` (`id`, `questionnaire_id`, `question_content`, `question_type`, `options`, `score_rule`, `sort_order`) VALUES
(1, 1, '您更喜欢哪种工作环境？', 1, '[{"key":"A","value":"安静的办公室，独立工作"},{"key":"B","value":"开放的空间，团队协作"},{"key":"C","value":"户外或现场，动手操作"},{"key":"D","value":"灵活的环境，创意工作"}]', '{"A":{"I":2},"B":{"S":2},"C":{"R":2},"D":{"A":2}}', 1),
(2, 1, '面对一个复杂问题，您通常会？', 1, '[{"key":"A","value":"分析数据，寻找规律"},{"key":"B","value":"与他人讨论，集思广益"},{"key":"C","value":"动手尝试，边做边学"},{"key":"D","value":"发挥想象，寻找创新方案"}]', '{"A":{"I":2},"B":{"S":2},"C":{"R":2},"D":{"A":2}}', 2),
(3, 1, '您对以下哪类活动最感兴趣？', 1, '[{"key":"A","value":"科学研究、数据分析"},{"key":"B","value":"组织活动、帮助他人"},{"key":"C","value":"机械操作、手工制作"},{"key":"D","value":"艺术创作、设计策划"}]', '{"A":{"I":2},"B":{"S":2},"C":{"R":2},"D":{"A":2}}', 3),
(4, 2, '请选择正确的数字规律：2, 4, 8, 16, ?', 1, '[{"key":"A","value":"24"},{"key":"B","value":"32"},{"key":"C","value":"30"},{"key":"D","value":"28"}]', '{"A":0,"B":5,"C":0,"D":0}', 1),
(5, 2, '以下哪个词与"创新"意思最接近？', 1, '[{"key":"A","value":"模仿"},{"key":"B","value":"革新"},{"key":"C","value":"保守"},{"key":"D","value":"传统"}]', '{"A":0,"B":5,"C":0,"D":0}', 2),
(6, 3, '在团队中，您通常扮演什么角色？', 1, '[{"key":"A","value":"领导者，带领团队前进"},{"key":"B","value":"协调者，促进团队合作"},{"key":"C","value":"执行者，认真完成任务"},{"key":"D","value":"创意者，提供新想法"}]', '{"A":{"E":2},"B":{"A":2},"C":{"C":2},"D":{"O":2}}', 1);

-- ==================== 19. 测评结果 ====================
INSERT INTO `assessment_result` (`id`, `user_id`, `questionnaire_id`, `answers`, `total_score`, `dimension_scores`, `result_type`, `result_content`, `career_suggestion`, `complete_time`, `create_time`) VALUES
(1, 10, 1, '{"1":"A","2":"A","3":"A"}', 85.00, '{"I":6,"R":0,"A":0,"S":0,"E":0,"C":0}', '研究型(I)', '您属于研究型人格，喜欢思考和分析问题，对科学研究和技术探索有浓厚兴趣。', '建议从事：软件开发、数据分析、科研等工作', 600, '2024-05-01 10:00:00'),
(2, 11, 1, '{"1":"D","2":"D","3":"D"}', 78.00, '{"I":0,"R":0,"A":6,"S":0,"E":0,"C":0}', '艺术型(A)', '您属于艺术型人格，富有创造力和想象力，喜欢自由和创新的工作环境。', '建议从事：UI设计、产品设计、创意策划等工作', 550, '2024-05-05 10:00:00'),
(3, 12, 2, '{"4":"B","5":"B"}', 92.00, '{"logic":10,"language":8,"data":9}', '优秀', '您的职业能力测评结果优秀，逻辑思维能力突出，适合从事技术研发类工作。', '建议从事：算法工程师、数据科学家等工作', 1200, '2024-05-10 10:00:00');


-- ==================== 20. 学生就业记录 ====================
INSERT INTO `student_employment` (`id`, `university_id`, `student_id`, `student_name`, `student_no`, `major`, `grade`, `type`, `company_name`, `position`, `salary`, `city`, `industry`, `start_date`, `end_date`, `status`, `remark`, `create_time`) VALUES
-- 北京大学学生就业记录
(1, 1, 10, '张三', '2021001001', '计算机科学与技术', '2025届', 1, '腾讯科技有限公司', 'Java开发实习生', 8000, '深圳', '互联网/IT', '2024-07-01', '2024-12-31', 1, '暑期实习', '2024-07-01 10:00:00'),
(2, 1, 11, '李四', '2021001002', '软件工程', '2025届', 1, '美团', '前端开发实习生', 7000, '北京', '互联网/O2O', '2024-07-15', '2024-10-15', 1, '暑期实习', '2024-07-15 10:00:00'),
-- 清华大学学生就业记录
(3, 2, 12, '王五', '2021002001', '人工智能', '2025届', 1, '阿里巴巴集团', '算法实习生', 10000, '杭州', '互联网/电商', '2024-06-01', '2024-09-30', 1, '研究实习', '2024-06-01 10:00:00'),
(4, 2, 13, '赵六', '2021002002', '数据科学', '2025届', 1, '字节跳动', '数据分析实习生', 8500, '北京', '互联网/短视频', '2024-07-01', '2024-09-30', 1, '暑期实习', '2024-07-01 10:00:00'),
-- 复旦大学学生就业记录
(5, 3, 14, '孙七', '2021003001', '电子信息', '2025届', 1, '华为技术有限公司', '嵌入式开发实习生', 9000, '深圳', '通信/电子', '2024-07-01', '2024-12-31', 1, '长期实习', '2024-07-01 10:00:00'),
-- 往届毕业生就业记录
(6, 1, 16, '吴九', NULL, '计算机科学', '2021届', 2, '蚂蚁集团', 'Java开发工程师', 30000, '杭州', '互联网/金融', '2021-07-01', NULL, 1, '正式就业', '2021-07-01 10:00:00');

-- ==================== 21. 校企合作 ====================
INSERT INTO `university_company_coop` (`id`, `university_id`, `company_id`, `coop_type`, `coop_content`, `start_date`, `end_date`, `contact_person`, `contact_phone`, `status`, `create_time`) VALUES
(1, 1, 1, '实习基地', '腾讯与北京大学建立实习基地合作，每年接收50名实习生', '2024-01-01', '2026-12-31', '张HR', '13800000002', 2, '2024-01-01 10:00:00'),
(2, 1, 2, '联合培养', '阿里巴巴与北京大学联合培养大数据人才', '2024-03-01', '2025-12-31', '李HR', '13800000003', 2, '2024-03-01 10:00:00'),
(3, 2, 3, '产学研', '字节跳动与清华大学开展AI领域产学研合作', '2024-02-01', '2026-02-01', '王HR', '13800000004', 2, '2024-02-01 10:00:00'),
(4, 2, 4, '实习基地', '华为与清华大学建立实习基地合作', '2024-01-01', '2025-12-31', '赵HR', '13800000005', 2, '2024-01-01 10:00:00'),
(5, 3, 2, '联合培养', '阿里巴巴与复旦大学联合培养电商人才', '2024-04-01', '2025-12-31', '李HR', '13800000003', 2, '2024-04-01 10:00:00'),
(6, 3, 5, '实习基地', '小米与复旦大学洽谈实习基地合作', '2024-06-01', NULL, '钱HR', '13800000006', 1, '2024-06-01 10:00:00');

-- ==================== 22. 系统通知 ====================
INSERT INTO `sys_notification` (`id`, `user_id`, `title`, `content`, `type`, `is_read`, `create_time`) VALUES
-- 系统通知（全体用户）
(1, NULL, '系统升级通知', '智慧就业服务平台将于2024年9月1日凌晨2:00-4:00进行系统升级，届时服务将暂停，请提前做好准备。', 1, 0, '2024-08-28 10:00:00'),
(2, NULL, '秋招季开启通知', '2024秋季校园招聘已正式开启，各大企业陆续发布招聘信息，请同学们关注并积极投递简历！', 1, 0, '2024-08-01 10:00:00'),
-- 个人通知
(3, 10, '简历被查看通知', '您投递的"Java高级开发工程师"职位，简历已被腾讯科技有限公司查看。', 2, 1, '2024-08-02 09:00:00'),
(4, 10, '面试邀请通知', '恭喜您！腾讯科技有限公司邀请您参加"Java高级开发工程师"职位的面试。', 3, 1, '2024-08-02 09:30:00'),
(5, 10, '实习录用通知', '恭喜您！您已被腾讯科技有限公司录用为"Java开发实习生"。', 3, 1, '2024-07-22 10:00:00'),
(6, 11, '简历被查看通知', '您投递的"前端开发工程师"职位，简历已被腾讯科技有限公司查看。', 2, 1, '2024-08-03 09:00:00'),
(7, 11, '面试邀请通知', '恭喜您！腾讯科技有限公司邀请您参加"前端开发工程师"职位的面试。', 3, 0, '2024-08-03 09:30:00'),
(8, 12, '简历被查看通知', '您投递的"算法工程师"职位，简历已被阿里巴巴集团查看。', 2, 1, '2024-08-11 09:00:00'),
(9, 12, '面试邀请通知', '恭喜您！阿里巴巴集团邀请您参加"算法工程师"职位的面试。', 3, 1, '2024-08-11 09:30:00'),
(10, 16, '录用通知', '恭喜您！您已被字节跳动科技有限公司录用为"Python开发工程师"。', 3, 1, '2024-09-20 10:00:00');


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


