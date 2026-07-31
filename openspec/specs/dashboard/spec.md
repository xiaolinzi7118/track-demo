# dashboard Specification

## Purpose
以当前用户可见的需求集合为数据源，提供需求提交、待开发、上线和进度告警的概览及趋势，帮助团队快速识别交付风险。

## Requirements

### Requirement: Dashboard Statistics
系统 SHALL 提供 `/api/requirement/dashboard-statistics` 返回本周提交数、待开发数、本月上线数和异常进度告警数。

#### Scenario: Visible-set aggregation
- **WHEN** 用户请求统计
- **THEN** 所有指标仅按其可见需求计算；本月上线按日志中 `toStatus=ONLINE` 的需求去重

#### Scenario: Alert definition
- **WHEN** 需求未上线、未被拒绝或下线且期望上线日期不晚于今天后三天
- **THEN** 该需求计入告警数

### Requirement: Dashboard Trends and Recent Requirements
系统 SHALL 提供最近 7 或 30 天的每日新增/上线趋势，并复用需求列表返回最近创建的三条需求。

#### Scenario: Trend range
- **WHEN** 请求未指定 days 或指定 7/30
- **THEN** 系统返回完整日期序列，缺失日期以零填充

#### Scenario: Invalid range
- **WHEN** 请求 days 不是 7 或 30
- **THEN** 系统拒绝参数或回退到默认 7 天，并保持响应结构稳定
