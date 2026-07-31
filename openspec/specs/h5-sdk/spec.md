# h5-sdk Specification

## Purpose
为原生 H5 页面提供无框架依赖的埋点采集 SDK，自动匹配后台事件配置、解析属性、缓存接口响应并可靠批量上报。

## Requirements

### Requirement: SDK Initialization and Configuration
SDK SHALL 以 UMD 构建暴露 `TrackSDK`，初始化时加载启用事件和引用接口路径，并支持 serverUrl、debug、autoTrack.pageView 和 autoTrack.click 配置。

#### Scenario: Configuration fallback
- **WHEN** 新路径 `/api/event-manage/all` 不可用
- **THEN** SDK 尝试兼容路径 `/api/track-config/all`，失败时保留空配置并不阻塞页面

### Requirement: Automatic Page and Click Tracking
SDK SHALL 根据启用配置和 URL 正则匹配 page_view，根据 `data-track-id` 或 `track-id` 匹配 click；页面隐藏、离开和返回时处理页面停留事件。

#### Scenario: Matching click
- **WHEN** 用户点击带有可匹配 track-id 的元素或其子元素
- **THEN** SDK 解析点击属性并将事件编码、类型、URL 和参数加入待上报队列

#### Scenario: Page view restriction
- **WHEN** SDK 采集 page_view
- **THEN** 忽略仅适用于点击的 node_content/api_data 属性

### Requirement: Attribute Resolution
SDK SHALL 支持 user、system 和 custom 属性来源，并在解析失败时使用默认值或空值；接口数据从 `track_api_<path>` 本地缓存按点路径读取。

#### Scenario: API response interception
- **WHEN** 页面 XHR 成功返回 JSON 且路径在引用集合中
- **THEN** SDK 缓存响应供后续 api_data 属性解析，并跳过 SDK 自身接口

### Requirement: Reliable Reporting
SDK SHALL 维护本地用户 UUID、会话 ID 和队列，队列达到 20 条或每 5 秒自动批量上报；网络失败时将待上报数据放回队列。

#### Scenario: Flush on unload
- **WHEN** 页面卸载或用户离开页面
- **THEN** SDK 上报页面停留事件并使用 keepalive 尝试刷新队列

#### Scenario: Network failure
- **WHEN** 批量上报请求失败
- **THEN** SDK 恢复该批次到队列，等待下一次刷新而不静默丢弃
