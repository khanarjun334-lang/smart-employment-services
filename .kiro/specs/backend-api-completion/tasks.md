# Implementation Plan: Backend API Completion

## Overview

本实现计划按优先级顺序完成后端API补全工作。从P0（最高优先级）开始，逐步实现所有需求。

## Tasks

- [x] 1. P0: 修复获取当前用户ID
  - [x] 1.1 创建CustomUserDetails类
    - 创建 `com.niit.hht.common.security.CustomUserDetails`
    - 实现UserDetails接口，添加userId和userType字段
    - _Requirements: 1.1_

  - [x] 1.2 更新UserDetailsServiceImpl
    - 修改 `UserDetailsServiceImpl.loadUserByUsername()` 返回CustomUserDetails
    - 从数据库加载用户时填充userId和userType
    - _Requirements: 1.1_

  - [x] 1.3 创建SecurityUtils工具类
    - 创建 `com.niit.hht.common.utils.SecurityUtils`
    - 实现 `getCurrentUserId()`, `getCurrentUsername()`, `getCurrentUserType()` 方法
    - 未登录时抛出BusinessException
    - _Requirements: 1.1, 1.2, 1.3_

  - [x] 1.4 更新所有Controller使用SecurityUtils
    - 更新 `JobPositionSeekerController` 移除私有方法，使用SecurityUtils
    - 更新 `JobApplicationSeekerController` 使用SecurityUtils
    - 更新 `ResumeSeekerController` 使用SecurityUtils
    - 更新 `JobPositionCompanyController` 使用SecurityUtils
    - 更新 `JobApplicationCompanyController` 使用SecurityUtils
    - _Requirements: 1.4_

- [x] 2. Checkpoint - 验证P0完成
  - 确保所有Controller编译通过
  - 确保SecurityUtils正确获取用户ID

- [x] 3. P1: 补充认证接口
  - [x] 3.1 创建认证相关DTO
    - 创建 `CurrentUserDTO` 用于返回当前用户信息
    - 创建 `SendCodeRequest` 用于发送验证码请求
    - 创建 `ResetPasswordRequest` 用于重置密码请求
    - _Requirements: 2.2, 2.4, 2.5_

  - [x] 3.2 扩展AuthService
    - 添加 `getCurrentUser()` 方法
    - 添加 `sendVerificationCode()` 方法（Mock实现）
    - 添加 `resetPassword()` 方法
    - _Requirements: 2.2, 2.4, 2.5_

  - [x] 3.3 扩展AuthController
    - 添加 `POST /api/auth/logout` 端点
    - 添加 `GET /api/auth/current-user` 端点
    - 添加 `POST /api/auth/refresh-token` 端点
    - 添加 `POST /api/auth/send-code` 端点
    - 添加 `POST /api/auth/reset-password` 端点
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5_

- [x] 4. P1: 补充求职者端接口
  - [x] 4.1 创建JobSeekerSeekerController
    - 创建 `com.niit.hht.modules.seeker.controller.JobSeekerSeekerController`
    - 实现 `GET /api/seeker/profile` 获取个人资料
    - 实现 `PUT /api/seeker/profile` 更新个人资料
    - 实现 `POST /api/seeker/profile` 创建个人资料
    - _Requirements: 3.1, 3.2, 3.3_

  - [x] 4.2 完善JobApplicationSeekerController
    - 实现 `GET /api/seeker/applications/{id}` 获取申请详情
    - 关联查询职位和企业信息
    - _Requirements: 3.4_

  - [x] 4.3 完善JobPositionSeekerController收藏列表
    - 实现 `GET /api/seeker/jobs/collections` 收藏列表查询
    - 关联查询job_position表获取职位详情
    - _Requirements: 3.5_

- [x] 5. Checkpoint - 验证P1完成
  - 确保所有认证接口可用
  - 确保求职者端接口可用

- [x] 6. P2: 测评业务逻辑
  - [x] 6.1 创建测评相关DTO
    - 创建 `AssessmentQuestionnaireDTO` 问卷DTO
    - 创建 `AssessmentSubmitDTO` 提交答案DTO
    - 创建 `AssessmentResultDTO` 结果DTO
    - _Requirements: 4.1, 4.2, 4.3, 4.4_

  - [x] 6.2 扩展AssessmentResultService
    - 添加 `calculateAndSaveResult()` 方法实现分数计算
    - 根据score_rule解析计算各维度得分
    - _Requirements: 4.3, 4.5_

  - [x] 6.3 创建AssessmentSeekerController
    - 创建 `com.niit.hht.modules.assessment.controller.AssessmentSeekerController`
    - 实现 `GET /api/seeker/assessments` 获取可用测评
    - 实现 `GET /api/seeker/assessments/{id}` 获取测评详情
    - 实现 `POST /api/seeker/assessments/{id}/submit` 提交测评
    - 实现 `GET /api/seeker/assessments/results` 获取测评历史
    - _Requirements: 4.1, 4.2, 4.3, 4.4_

- [x] 7. P2: WebSocket即时通讯（可选）
  - [x] 7.1 添加WebSocket依赖和配置
    - 在pom.xml添加spring-boot-starter-websocket依赖
    - 创建WebSocketConfig配置类
    - _Requirements: 5.1_

  - [x] 7.2 创建ChatWebSocketHandler
    - 实现WebSocket消息处理器
    - 实现JWT认证
    - 实现消息发送和接收
    - _Requirements: 5.1, 5.2, 5.3_

  - [x] 7.3 扩展ChatMessageService
    - 添加发送消息方法
    - 添加获取未读消息方法
    - 添加标记已读方法
    - _Requirements: 5.2, 5.3, 5.4_

  - [x] 7.4 创建ChatSeekerController
    - 实现REST API获取会话列表
    - 实现REST API获取消息历史
    - _Requirements: 5.5_

- [x] 8. Checkpoint - 验证P2完成
  - 确保测评功能可用
  - 确保WebSocket连接正常（如已实现）

- [x] 9. P3: 统计模块（可选）
  - [x] 9.1 创建统计相关DTO
    - 创建 `AdminStatisticsDTO` 管理员统计DTO
    - 创建 `CompanyStatisticsDTO` 企业统计DTO
    - 创建 `UniversityStatisticsDTO` 高校统计DTO
    - _Requirements: 6.1, 6.2, 6.3_

  - [x] 9.2 创建StatisticsService
    - 实现平台统计查询
    - 实现企业统计查询
    - 实现高校统计查询
    - _Requirements: 6.1, 6.2, 6.3, 6.4_

  - [x] 9.3 创建StatisticsController
    - 创建 `AdminStatisticsController` 实现管理员统计接口
    - 创建 `CompanyStatisticsController` 实现企业统计接口
    - 创建 `UniversityStatisticsController` 实现高校统计接口
    - _Requirements: 6.1, 6.2, 6.3, 6.4_

- [x] 10. Final Checkpoint - 全部完成
  - 确保所有接口编译通过
  - 使用Swagger测试所有新增接口

## Notes

- 任务按优先级P0 > P1 > P2 > P3顺序执行
- P0是最关键的修复，必须首先完成
- P2的WebSocket和P3的统计模块标记为可选，可根据时间决定是否实现
- 每个Checkpoint用于验证阶段性成果
- 所有新增代码应遵循现有项目的代码风格和结构
