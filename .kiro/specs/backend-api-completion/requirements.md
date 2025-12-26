# Requirements Document

## Introduction

本文档定义了智慧就业服务平台后端API补充完善的需求。主要包括修复获取当前用户ID的问题、补充认证接口、完善求职者端接口、实现测评业务逻辑、WebSocket即时通讯以及统计模块。

## Glossary

- **System**: 智慧就业服务平台后端系统
- **SecurityUtils**: 安全工具类，用于获取当前登录用户信息
- **JWT**: JSON Web Token，用于用户身份认证
- **Seeker**: 求职者用户
- **Company**: 企业用户
- **University**: 高校用户
- **Assessment**: 职业测评系统
- **WebSocket**: 实时双向通信协议

## Requirements

### Requirement 1: 修复获取当前用户ID (P0)

**User Story:** As a developer, I want to correctly get the current logged-in user's ID from JWT token, so that all API endpoints can properly identify the user.

#### Acceptance Criteria

1. THE System SHALL provide a SecurityUtils utility class that extracts userId from JWT token stored in SecurityContext
2. WHEN a Controller needs the current user ID, THE System SHALL return the actual userId from the JWT token instead of hardcoded value
3. WHEN the user is not authenticated, THE System SHALL throw an appropriate exception with message "未登录"
4. THE System SHALL update all existing Controllers to use the new SecurityUtils.getCurrentUserId() method

### Requirement 2: 补充认证接口 (P1)

**User Story:** As a user, I want complete authentication features including logout, password reset, and token refresh, so that I can manage my account securely.

#### Acceptance Criteria

1. WHEN a user calls POST /api/auth/logout, THE System SHALL invalidate the current session and return success
2. WHEN a user calls GET /api/auth/current-user, THE System SHALL return the current user's basic information including id, username, userType, avatar, email, phone
3. WHEN a user calls POST /api/auth/refresh-token with a valid token, THE System SHALL return a new token with extended expiration
4. WHEN a user calls POST /api/auth/send-code with email or phone, THE System SHALL generate and store a verification code (mock implementation)
5. WHEN a user calls POST /api/auth/reset-password with valid verification code, THE System SHALL update the user's password

### Requirement 3: 补充求职者端接口 (P1)

**User Story:** As a job seeker, I want to manage my profile and view my job application details, so that I can effectively use the platform.

#### Acceptance Criteria

1. WHEN a seeker calls GET /api/seeker/profile, THE System SHALL return the seeker's complete profile information from job_seeker table
2. WHEN a seeker calls PUT /api/seeker/profile, THE System SHALL update the seeker's profile information
3. WHEN a seeker calls POST /api/seeker/profile, THE System SHALL create a new seeker profile if not exists
4. WHEN a seeker calls GET /api/seeker/applications/{id}, THE System SHALL return the detailed application information including job and company details
5. WHEN a seeker calls GET /api/seeker/jobs/collections, THE System SHALL return the list of collected jobs with pagination

### Requirement 4: 测评业务逻辑 (P2)

**User Story:** As a job seeker, I want to take career assessments and view my results, so that I can understand my career preferences.

#### Acceptance Criteria

1. WHEN a seeker calls GET /api/seeker/assessments, THE System SHALL return available assessment questionnaires
2. WHEN a seeker calls GET /api/seeker/assessments/{id}, THE System SHALL return the questionnaire with all questions
3. WHEN a seeker calls POST /api/seeker/assessments/{id}/submit with answers, THE System SHALL calculate scores and save the result
4. WHEN a seeker calls GET /api/seeker/assessments/results, THE System SHALL return the seeker's assessment history
5. WHEN calculating assessment results, THE System SHALL compute dimension scores based on score_rule in questions

### Requirement 5: WebSocket即时通讯 (P2)

**User Story:** As a user, I want to chat with other users in real-time, so that I can communicate efficiently with job seekers or companies.

#### Acceptance Criteria

1. WHEN a user connects to /ws/chat, THE System SHALL establish a WebSocket connection and authenticate via JWT
2. WHEN a user sends a message, THE System SHALL save it to chat_message table and deliver to the recipient in real-time
3. WHEN a user comes online, THE System SHALL deliver any unread messages
4. WHEN a message is read, THE System SHALL update the is_read status and read_time
5. THE System SHALL provide REST APIs for getting chat sessions and message history

### Requirement 6: 统计模块 (P3)

**User Story:** As an admin/company/university user, I want to view statistics and analytics, so that I can make data-driven decisions.

#### Acceptance Criteria

1. WHEN an admin calls GET /api/admin/statistics/overview, THE System SHALL return platform-wide statistics including user counts, job counts, application counts
2. WHEN a company calls GET /api/company/statistics/overview, THE System SHALL return company-specific statistics including position views, applications received
3. WHEN a university calls GET /api/university/statistics/overview, THE System SHALL return employment statistics for their students
4. WHEN a university calls GET /api/university/statistics/employment-rate, THE System SHALL return employment rate by major and year
