# attribute-management Specification

## Purpose
统一定义埋点上报属性及其 SDK 取值规则，供事件配置复用，并通过导入和软删除降低重复维护成本。

## Requirements

### Requirement: Attribute Definition CRUD
系统 SHALL 提供属性列表、详情、全量查询、新增、编辑、软删除和 Excel 导入接口；有效数据中同一属性类型的名称不得重复。

#### Scenario: Create built-in attribute
- **WHEN** 用户提交 `user` 或 `system` 属性的名称和字段
- **THEN** 系统生成 `ATTR + yyyyMMdd + 8位序号` 业务 ID 并保存为生效状态

#### Scenario: Create custom attribute
- **WHEN** 用户提交 `custom` 属性
- **THEN** 系统要求合法来源类型；`api_data` 必须绑定接口，除 `node_content` 外的来源必须填写来源值

#### Scenario: Delete referenced attribute
- **WHEN** 属性已被事件的 params 引用时请求删除
- **THEN** 系统拒绝删除并保留原属性

### Requirement: Attribute Value Resolution Contract
系统 SHALL 为 SDK 暴露属性类型和来源字段：用户属性读取 `window.userInfo`，系统属性读取 `window.system`，个性化属性按来源读取节点内容、缓存接口响应、全局对象、本地缓存或静态值。

#### Scenario: Missing value
- **WHEN** 来源不存在、路径无效或解析失败
- **THEN** SDK 使用配置的默认值或空值，不阻塞事件上报

### Requirement: Attribute Import Validation
系统 SHALL 解析 xlsx 第一张工作表，从第二行开始导入，仅接受 user/system 类型，并逐行返回成功数、失败数和错误原因。

#### Scenario: Partially invalid import
- **WHEN** 文件包含重复字段、空必填值或不支持的类型
- **THEN** 系统保留合法行并在 `failList` 标明行号和原因
