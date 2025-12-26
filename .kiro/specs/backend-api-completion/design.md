# Design Document

## Overview

本设计文档描述智慧就业服务平台后端API补全的技术实现方案。主要包括6个需求的详细设计：
1. P0: 修复获取当前用户ID - 创建SecurityUtils工具类
2. P1: 补充认证接口 - 扩展AuthController
3. P1: 补充求职者端接口 - 创建JobSeekerSeekerController
4. P2: 测评业务逻辑 - 创建AssessmentSeekerController
5. P2: WebSocket即时通讯 - 实现WebSocket配置和处理器
6. P3: 统计模块 - 创建StatisticsController

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      Controller Layer                        │
│  ┌──────────────┐ ┌──────────────┐ ┌──────────────────────┐ │
│  │AuthController│ │SeekerCtrl    │ │AssessmentSeekerCtrl  │ │
│  └──────────────┘ └──────────────┘ └──────────────────────┘ │
│  ┌──────────────┐ ┌──────────────┐ ┌──────────────────────┐ │
│  │StatisticsCtrl│ │ChatWebSocket │ │ All Existing Ctrls   │ │
│  └──────────────┘ └──────────────┘ └──────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                      Common Utils                            │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ SecurityUtils.getCurrentUserId()                      │   │
│  │ - 从SecurityContext获取Authentication                 │   │
│  │ - 从UserDetails获取userId                             │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                      Service Layer                           │
│  ┌──────────────┐ ┌──────────────┐ ┌──────────────────────┐ │
│  │AuthService   │ │JobSeekerSvc  │ │AssessmentResultSvc   │ │
│  └──────────────┘ └──────────────┘ └──────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

## Components and Interfaces

### Component 1: SecurityUtils 工具类

**位置**: `com.niit.hht.common.utils.SecurityUtils`

**职责**: 提供静态方法从Spring Security上下文获取当前登录用户信息

```java
public class SecurityUtils {
    // 获取当前用户ID
    public static Long getCurrentUserId();
    
    // 获取当前用户名
    public static String getCurrentUsername();
    
    // 获取当前用户类型
    public static Integer getCurrentUserType();
    
    // 判断是否已登录
    public static boolean isAuthenticated();
}
```

**实现要点**:
- 从SecurityContextHolder获取Authentication
- 使用自定义的CustomUserDetails存储userId和userType
- 未登录时抛出BusinessException

### Component 2: CustomUserDetails

**位置**: `com.niit.hht.common.security.CustomUserDetails`

**职责**: 扩展Spring Security的UserDetails，存储额外的用户信息

```java
public class CustomUserDetails implements UserDetails {
    private Long userId;
    private String username;
    private String password;
    private Integer userType;
    private Collection<? extends GrantedAuthority> authorities;
    
    // getters and setters
}
```

### Component 3: 扩展AuthController

**新增接口**:

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/auth/logout | 用户登出 |
| GET | /api/auth/current-user | 获取当前用户信息 |
| POST | /api/auth/refresh-token | 刷新Token |
| POST | /api/auth/send-code | 发送验证码(Mock) |
| POST | /api/auth/reset-password | 重置密码 |

### Component 4: JobSeekerSeekerController

**位置**: `com.niit.hht.modules.seeker.controller.JobSeekerSeekerController`

**接口**:

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/seeker/profile | 获取求职者个人资料 |
| PUT | /api/seeker/profile | 更新求职者个人资料 |
| POST | /api/seeker/profile | 创建求职者个人资料 |

### Component 5: AssessmentSeekerController

**位置**: `com.niit.hht.modules.assessment.controller.AssessmentSeekerController`

**接口**:

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/seeker/assessments | 获取可用测评列表 |
| GET | /api/seeker/assessments/{id} | 获取测评详情(含题目) |
| POST | /api/seeker/assessments/{id}/submit | 提交测评答案 |
| GET | /api/seeker/assessments/results | 获取我的测评结果 |

### Component 6: WebSocket配置

**配置类**: `com.niit.hht.common.config.WebSocketConfig`
**处理器**: `com.niit.hht.modules.chat.handler.ChatWebSocketHandler`

### Component 7: StatisticsController

**位置**: `com.niit.hht.modules.statistics.controller`

**接口**:

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/admin/statistics/overview | 平台统计概览 |
| GET | /api/company/statistics/overview | 企业统计概览 |
| GET | /api/university/statistics/overview | 高校统计概览 |

## Data Models

### CurrentUserDTO

```java
public class CurrentUserDTO {
    private Long id;
    private String username;
    private Integer userType;
    private String avatar;
    private String email;
    private String phone;
    private String realName;
}
```

### SendCodeRequest

```java
public class SendCodeRequest {
    private String target;  // email或phone
    private String type;    // email/phone
}
```

### ResetPasswordRequest

```java
public class ResetPasswordRequest {
    private String target;      // email或phone
    private String code;        // 验证码
    private String newPassword; // 新密码
}
```

### AssessmentSubmitDTO

```java
public class AssessmentSubmitDTO {
    private Long questionnaireId;
    private List<AnswerItem> answers;
    
    public static class AnswerItem {
        private Long questionId;
        private String answer;  // 选项如A/B/C/D
    }
}
```

### StatisticsOverviewDTO

```java
public class StatisticsOverviewDTO {
    private Long totalUsers;
    private Long totalSeekers;
    private Long totalCompanies;
    private Long totalJobs;
    private Long totalApplications;
    private Long todayApplications;
}
```



## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

由于本项目是毕业设计项目，主要关注功能实现的正确性，以下是关键的正确性属性：

### Property 1: SecurityUtils用户ID一致性

*For any* 已认证的请求，SecurityUtils.getCurrentUserId() 返回的用户ID应该与JWT Token中存储的userId一致。

**Validates: Requirements 1.1, 1.2**

### Property 2: 认证状态正确性

*For any* 未携带有效JWT Token的请求，调用SecurityUtils.getCurrentUserId() 应该抛出"未登录"异常。

**Validates: Requirements 1.3**

### Property 3: Token刷新有效性

*For any* 有效的JWT Token，刷新后的新Token应该包含相同的userId和username，但有新的过期时间。

**Validates: Requirements 2.3**

### Property 4: 密码重置安全性

*For any* 密码重置请求，只有当验证码正确且未过期时，密码才会被更新。

**Validates: Requirements 2.5**

### Property 5: 求职者资料所有权

*For any* 求职者资料操作，用户只能访问和修改自己的资料（userId匹配）。

**Validates: Requirements 3.1, 3.2, 3.3**

### Property 6: 测评结果计算正确性

*For any* 测评提交，结果分数应该根据score_rule正确计算各维度得分。

**Validates: Requirements 4.3, 4.5**

## Error Handling

### 认证错误

| 错误场景 | HTTP状态码 | 错误消息 |
|---------|-----------|---------|
| 未登录 | 401 | 未登录 |
| Token过期 | 401 | Token已过期 |
| Token无效 | 401 | Token无效 |
| 无权限 | 403 | 无权限访问 |

### 业务错误

| 错误场景 | HTTP状态码 | 错误消息 |
|---------|-----------|---------|
| 用户不存在 | 400 | 用户不存在 |
| 验证码错误 | 400 | 验证码错误或已过期 |
| 资料不存在 | 404 | 求职者资料不存在 |
| 测评不存在 | 404 | 测评问卷不存在 |

## Testing Strategy

### 单元测试

由于是毕业设计项目，测试策略以手动测试和Swagger接口测试为主：

1. **SecurityUtils测试**: 验证从SecurityContext正确获取用户信息
2. **AuthService测试**: 验证登录、注册、密码重置逻辑
3. **测评计算测试**: 验证分数计算逻辑

### 接口测试

使用Knife4j/Swagger进行接口测试：
- 测试所有新增API端点
- 验证请求参数校验
- 验证响应数据格式

### 集成测试

- 测试完整的认证流程：注册 → 登录 → 获取当前用户 → 刷新Token → 登出
- 测试求职者完整流程：创建资料 → 更新资料 → 查看资料
- 测试测评流程：获取问卷 → 提交答案 → 查看结果
