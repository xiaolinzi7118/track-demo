# api-interface-management Specification

## Purpose
维护事件个性化属性使用的接口来源元数据，并向 SDK 提供需要缓存的响应路径集合。

## Requirements

### Requirement: Interface Source CRUD
系统 SHALL 提供接口来源分页、详情、全量、新增、编辑、删除和 Excel 导入能力，并在有效数据中保证接口名称或路径的业务唯一性。

#### Scenario: Save interface
- **WHEN** 用户提交接口名称、请求路径及必要描述
- **THEN** 系统保存接口来源并返回统一字段结构

#### Scenario: Delete referenced interface
- **WHEN** 接口仍被属性引用
- **THEN** 系统拒绝删除或要求先解除引用，避免 SDK 配置失效

### Requirement: Referenced Paths
系统 SHALL 提供 `/api/api-interface/referenced-paths` 返回当前有效属性引用的接口路径集合。

#### Scenario: SDK path refresh
- **WHEN** SDK 启动或刷新配置后请求引用路径
- **THEN** SDK 仅缓存集合中的成功 JSON 响应，不缓存自身埋点请求
