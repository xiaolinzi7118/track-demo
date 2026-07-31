# system-support Specification

## Purpose
提供部门字典、参数维护和受鉴权保护的图片文件资产能力，为需求、事件、用户和组织管理提供共享基础数据。

## Requirements

### Requirement: Dictionary Parameters
系统 SHALL 维护参数主表及参数项，支持列表、详情、新增、编辑、软删除和按参数 ID 批量查询；有效参数 ID 按 `DICT + yyyyMMdd + 8位序号` 生成。

#### Scenario: System parameter protection
- **WHEN** 用户尝试重命名或删除 `isSystem=1` 参数
- **THEN** 系统拒绝操作；内置超级管理员可按系统策略维护

#### Scenario: Department options
- **WHEN** 用户请求部门下拉
- **THEN** 系统仅返回 `SYS_DEPT` 中 `status=0` 的参数项，并保留 `extraAttr`

### Requirement: Image File Asset
系统 SHALL 通过 `/api/file/upload-image` 保存 jpg/png 图片（最大 2MB），并通过鉴权的 `/api/file/preview/{fileId}` 以二进制响应预览。

#### Scenario: Secure preview
- **WHEN** 已登录用户请求有权使用的文件 ID
- **THEN** 系统返回正确 MIME 类型的图片二进制，不暴露免登录静态地址

#### Scenario: Unknown file
- **WHEN** 文件不存在、类型不支持或用户未登录
- **THEN** 系统拒绝请求并不返回文件内容

### Requirement: Shared API Contract
系统 SHALL 对所有管理接口使用 `{ code, message, data }` 包装，并使用服务器时区 `Asia/Shanghai` 生成审计和业务时间。

#### Scenario: Consistent response
- **WHEN** 任一管理接口成功或失败返回
- **THEN** 响应包含 `code`、`message` 和 `data` 字段，并使用服务器时间记录业务时间
