# 埋点管理平台规格索引

本目录是埋点管理平台的 OpenSpec 主规格（source of truth）。规格描述系统对用户、管理后台、后端服务和 H5 SDK 的可观察行为；接口字段、数据库细节和实现规范继续分别维护在 `track-backend/docs`、`track-backend/src/main/resources/db/mysql`、`后端代码规范`。

## 能力域

| 能力 | 主规格 |
| --- | --- |
| 登录、用户、角色、菜单和数据权限 | [`auth-rbac`](specs/auth-rbac/spec.md) |
| 埋点需求生命周期 | [`requirement-management`](specs/requirement-management/spec.md) |
| 事件配置和属性引用 | [`event-management`](specs/event-management/spec.md) |
| 上报属性定义 | [`attribute-management`](specs/attribute-management/spec.md) |
| 接口来源管理 | [`api-interface-management`](specs/api-interface-management/spec.md) |
| 数据回检和上报 | [`tracking-data`](specs/tracking-data/spec.md) |
| 需求仪表盘 | [`dashboard`](specs/dashboard/spec.md) |
| 参数字典和文件资产 | [`system-support`](specs/system-support/spec.md) |
| H5 埋点 SDK | [`h5-sdk`](specs/h5-sdk/spec.md) |

## 约定

- 统一 API 返回 `{ code, message, data }`；需要登录的接口使用当前会话鉴权。
- 状态、角色、权限和数据可见性以规格中的业务规则为准，后端负责最终校验，前端只负责展示可用操作。
- 新功能先在 `openspec/changes/<change-name>/` 以增量规格描述，完成实现后归档并同步到主规格。
