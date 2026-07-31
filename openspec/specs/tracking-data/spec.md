# tracking-data Specification

## Purpose
接收 H5 SDK 的单条或批量埋点数据，并为有权限的运营人员提供可筛选的明细、统计和趋势回检能力。

## Requirements

### Requirement: Track Data Reporting
系统 SHALL 提供 `/api/track-data/report` 和 `/api/track-data/batch-report`，接受事件编码、类型、页面 URL、属性 JSON、用户标识、会话标识、设备信息、时间和可选停留时长。

#### Scenario: Batch report
- **WHEN** SDK 提交合法批量数据
- **THEN** 系统校验基本字段并持久化每条记录，返回统一成功结果

#### Scenario: Malformed report
- **WHEN** 请求缺少事件编码、属性 JSON 无法解析或批量大小超限
- **THEN** 系统拒绝无效记录并返回错误，不影响其他已成功批次

### Requirement: Data Inspection
系统 SHALL 提供回检列表、详情、统计和趋势接口，列表支持按事件、时间、用户、页面等条件分页查询，并应用统一部门及需求可见性规则。

#### Scenario: Authorized inspection
- **WHEN** 用户访问回检页面
- **THEN** 仅返回其可见事件关联的埋点数据，并显示统计和趋势结果

#### Scenario: Cross-department inspection
- **WHEN** 用户筛选其他部门或不可见需求的事件编码
- **THEN** 查询结果为空或返回无权限错误，不泄露数据
