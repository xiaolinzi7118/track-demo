# requirement-management Specification

## Purpose
管理埋点需求从提交、审核、排期、开发、测试到上线或下线的完整生命周期，并为事件配置和仪表盘提供可信的需求上下文。

## Requirements

### Requirement: Create and Query Requirements
系统 SHALL 提供分页列表、筛选、详情和新增需求能力；标题、业务线、优先级、期望上线日期和负责开发团队为必填字段，需求描述和截图可选。

#### Scenario: Create requirement
- **WHEN** 有新增权限的用户提交合法表单
- **THEN** 后端生成唯一需求 ID、服务器时间和提出人信息，将状态设为 `PENDING_REVIEW`

#### Scenario: Invalid screenshot
- **WHEN** 上传文件不是 jpg/png 或超过 2MB
- **THEN** 前后端均拒绝文件并返回可理解的校验提示

#### Scenario: Filtered list
- **WHEN** 用户按标题、状态、优先级、提出人、业务线或部门查询
- **THEN** 系统在其数据可见范围内返回分页结果，并支持创建时间、更新时间和优先级排序

### Requirement: Requirement State Machine
系统 SHALL 强制执行 `PENDING_REVIEW -> SCHEDULING -> DEVELOPING -> TESTING -> ONLINE -> OFFLINE` 及规格定义的合法回退路径；管理员拥有全流程权限，开发人员必须同时拥有 `developer` 角色且主部门匹配负责开发团队。

#### Scenario: Valid state transition
- **WHEN** 用户选择当前状态允许的目标状态并通过权限校验
- **THEN** 系统更新状态、更新时间并刷新可用操作

#### Scenario: Invalid state transition
- **WHEN** 用户提交未定义的状态跳转或无权角色
- **THEN** 系统拒绝变更且不修改需求

#### Scenario: Reject with opinion
- **WHEN** 管理员将待审核需求变更为 `REJECTED`
- **THEN** 系统要求填写审核意见并将前后状态、操作人、时间和意见写入操作日志

### Requirement: Re-submit Rejected Requirements
系统 SHALL 允许管理员或原提出人编辑 `REJECTED` 需求并重新提交；至少一个字段（包括截图）发生实质变化时才可提交，提交后状态回到 `PENDING_REVIEW`。

#### Scenario: Resubmit changed requirement
- **WHEN** 有权限的用户修改至少一个字段并提交
- **THEN** 系统保存新值、更新时间和日志，并将状态重置为待审核

#### Scenario: Resubmit without change
- **WHEN** 用户未修改任何字段提交
- **THEN** 系统拒绝提交并提示需要修改内容

### Requirement: Requirement Audit and Visibility
系统 SHALL 为新增、状态变更和重提记录操作日志，并在列表、详情、状态接口、重提接口和仪表盘统计中应用统一数据可见性过滤。

#### Scenario: Audit trail
- **WHEN** 需求发生新增、编辑或状态变更
- **THEN** 详情页按时间展示操作人、操作类型、前后状态和意见

#### Scenario: Unauthorized detail
- **WHEN** 用户请求不在其可见集合内的需求详情
- **THEN** 系统返回无权限错误而不是空的敏感详情
