-- 初始化角色和权限数据

-- 1. 初始化角色
INSERT INTO sys_role (role_name, role_code, description, status, create_time) VALUES
('管理员', 'ADMIN', '系统管理员，拥有所有权限', 1, NOW()),
('求职者', 'SEEKER', '求职者角色', 1, NOW()),
('企业', 'COMPANY', '企业角色', 1, NOW()),
('高校', 'UNIVERSITY', '高校角色', 1, NOW())
ON DUPLICATE KEY UPDATE role_name=VALUES(role_name);

-- 2. 初始化权限（菜单和按钮权限）
INSERT INTO sys_permission (parent_id, name, code, type, path, icon, sort_order, status) VALUES
-- 系统管理
(0, '系统管理', 'system', 1, '/system', 'system', 1, 1),
(LAST_INSERT_ID(), '用户管理', 'system:user', 1, '/system/user', 'user', 1, 1),
(LAST_INSERT_ID(), '角色管理', 'system:role', 1, '/system/role', 'role', 2, 1),
(LAST_INSERT_ID(), '权限管理', 'system:permission', 1, '/system/permission', 'permission', 3, 1),

-- 求职者管理
(0, '求职者管理', 'seeker', 1, '/seeker', 'seeker', 2, 1),
(LAST_INSERT_ID(), '求职者列表', 'seeker:list', 1, '/seeker/list', 'list', 1, 1),
(LAST_INSERT_ID(), '简历管理', 'seeker:resume', 1, '/seeker/resume', 'resume', 2, 1),

-- 企业管理
(0, '企业管理', 'company', 1, '/company', 'company', 3, 1),
(LAST_INSERT_ID(), '企业列表', 'company:list', 1, '/company/list', 'list', 1, 1),

-- 职位管理
(0, '职位管理', 'job', 1, '/job', 'job', 4, 1),
(LAST_INSERT_ID(), '职位列表', 'job:position', 1, '/job/position', 'position', 1, 1),
(LAST_INSERT_ID(), '职位分类', 'job:category', 1, '/job/category', 'category', 2, 1),
(LAST_INSERT_ID(), '投递记录', 'job:application', 1, '/job/application', 'application', 3, 1),

-- 高校管理
(0, '高校管理', 'university', 1, '/university', 'university', 5, 1),
(LAST_INSERT_ID(), '高校列表', 'university:list', 1, '/university/list', 'list', 1, 1),
(LAST_INSERT_ID(), '就业统计', 'university:employment', 1, '/university/employment', 'employment', 2, 1)
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- 3. 为管理员角色分配所有权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 
    (SELECT id FROM sys_role WHERE role_code = 'ADMIN'),
    id
FROM sys_permission
WHERE status = 1
ON DUPLICATE KEY UPDATE role_id=VALUES(role_id);

-- 4. 为求职者角色分配权限（求职者相关功能）
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 
    (SELECT id FROM sys_role WHERE role_code = 'SEEKER'),
    id
FROM sys_permission
WHERE code LIKE 'seeker:%' OR code LIKE 'job:%'
ON DUPLICATE KEY UPDATE role_id=VALUES(role_id);

-- 5. 为企业角色分配权限（企业和职位相关功能）
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 
    (SELECT id FROM sys_role WHERE role_code = 'COMPANY'),
    id
FROM sys_permission
WHERE code LIKE 'company:%' OR code LIKE 'job:%'
ON DUPLICATE KEY UPDATE role_id=VALUES(role_id);

-- 6. 为高校角色分配权限（高校相关功能）
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 
    (SELECT id FROM sys_role WHERE role_code = 'UNIVERSITY'),
    id
FROM sys_permission
WHERE code LIKE 'university:%'
ON DUPLICATE KEY UPDATE role_id=VALUES(role_id);

-- 7. 创建默认管理员账号（用户名：admin，密码：admin123）
-- 注意：密码使用BCrypt加密，这里是 'admin123' 的BCrypt哈希值
INSERT INTO sys_user (username, password, email, phone, user_type, status, create_time, update_time, deleted) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'admin@example.com', '13800138000', 4, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE username=VALUES(username);

-- 8. 为管理员分配角色
INSERT INTO sys_user_role (user_id, role_id)
SELECT 
    (SELECT id FROM sys_user WHERE username = 'admin'),
    (SELECT id FROM sys_role WHERE role_code = 'ADMIN')
ON DUPLICATE KEY UPDATE user_id=VALUES(user_id);

-- 执行完成后，系统将拥有：
-- 1. 4个角色：管理员、求职者、企业、高校
-- 2. 完整的菜单权限树
-- 3. 角色与权限的关联
-- 4. 默认管理员账号（admin/admin123）
