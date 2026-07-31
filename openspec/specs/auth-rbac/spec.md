# auth-rbac Specification

## Purpose
为管理后台提供安全登录、基于角色的菜单权限和按部门隔离的数据访问能力，确保每个用户只能执行并查看被授权的操作。

## Requirements

### Requirement: Session Authentication
系统 SHALL 通过 `/api/auth/login` 建立会话，并在后续受保护请求中校验令牌、账号状态和会话有效性。

#### Scenario: Valid login
- **WHEN** 用户提交正确的用户名和密码
- **THEN** 系统返回令牌和用户基础信息，前端加载用户菜单后进入仪表盘

#### Scenario: Invalid or disabled account
- **WHEN** 用户名密码错误或账号已禁用
- **THEN** 系统拒绝登录并返回业务错误，不创建有效会话

### Requirement: Role and Menu Authorization
系统 SHALL 支持 `admin`、`developer`、`business` 角色以及目录、页面、按钮三级菜单权限。

#### Scenario: User menu projection
- **WHEN** 已登录用户请求 `/api/auth/menus` 或 `/api/menu/user-permissions`
- **THEN** 系统仅返回其角色可用的菜单树和权限标识

#### Scenario: Protected operation
- **WHEN** 用户调用未授予的业务权限接口
- **THEN** 后端拒绝请求，即使前端隐藏了该按钮也不得绕过校验

### Requirement: Built-in Super Administrator
系统 SHALL 将内置超级管理员与普通角色菜单解耦，允许其访问全部功能和数据，且不得出现在普通用户维护列表中。

#### Scenario: Super administrator access
- **WHEN** 内置超级管理员访问任意受保护模块
- **THEN** 系统授予全菜单、全按钮和全数据范围

#### Scenario: Protected account maintenance
- **WHEN** 普通管理员尝试编辑、禁用、删除或重置内置超级管理员
- **THEN** 系统拒绝该操作

### Requirement: Department Data Scope
系统 SHALL 按用户数据授权部门集合过滤需求、事件、接口和回检数据；开发人员还 SHALL 只能查看其主部门负责的需求及关联数据。

#### Scenario: Non-developer visibility
- **WHEN** 非开发角色查询业务数据
- **THEN** 结果仅包含提出人主部门属于其数据授权部门集合的数据

#### Scenario: Developer visibility
- **WHEN** 非管理员开发人员查询需求或关联事件
- **THEN** 结果仅包含 `devTeamDeptId` 等于其主部门的数据

#### Scenario: Direct object access
- **WHEN** 用户直接提交无权访问的 requirementId、eventId 或回检标识
- **THEN** 后端返回无权限错误，不泄露对象详情
