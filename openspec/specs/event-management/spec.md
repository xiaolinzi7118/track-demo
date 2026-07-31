# event-management Specification

## Purpose
维护可被 SDK 执行的页面曝光和点击事件配置，将每个事件绑定到有效需求及属性来源，并保证启用配置可确定地匹配页面和元素。

## Requirements

### Requirement: Event Configuration CRUD
系统 SHALL 在 `/api/event-manage` 提供事件分页、详情、新增、编辑、删除和统计接口，并兼容旧的 `/api/track-config` 查询别名。

#### Scenario: Create event
- **WHEN** 用户提交事件名称、编码、类型、启用状态和排期中或开发中的可见需求
- **THEN** 系统保存事件及其属性引用、URL 匹配规则和可选页面截图

#### Scenario: Invalid requirement association
- **WHEN** 关联需求不存在、不可见或状态不是 `SCHEDULING/DEVELOPING`
- **THEN** 后端拒绝新增或编辑

#### Scenario: Unique active event
- **WHEN** 启用事件的 `eventCode + urlPattern` 与其他启用事件重复
- **THEN** 系统拒绝保存并说明冲突

### Requirement: Attribute Binding
系统 SHALL 允许事件引用已生效的用户、系统或个性化属性；同一事件不得重复引用属性，个性化属性的来源配置保存在事件 `params` 中而不改写属性定义。

#### Scenario: Page view source restriction
- **WHEN** 当前事件类型为 `page_view`
- **THEN** 属性选择器禁用 `node_content` 和 `api_data` 来源

#### Scenario: Click custom source
- **WHEN** 当前事件类型为 `click` 且选择个性化属性
- **THEN** 用户可配置节点内容、接口数据、全局对象、本地缓存或静态值来源及默认值

### Requirement: SDK Configuration Distribution
系统 SHALL 提供免登录的 `/api/event-manage/all`，仅返回启用事件和完整 `params`，供 H5 SDK 拉取；管理端接口仍须鉴权并执行数据权限过滤。

#### Scenario: Active configuration fetch
- **WHEN** SDK 请求全量配置
- **THEN** 系统返回可用事件配置，包含事件类型、URL 规则、编码和属性解析所需字段
