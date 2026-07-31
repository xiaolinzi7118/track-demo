# image-marker-editor Specification

## Purpose

为管理后台图片预览提供可复用的多点标记编辑能力，让用户能够按顺序标记图片位置并以稳定的归一化坐标数组交给父组件使用，而不依赖后端持久化。

## Requirements

### Requirement: Multi-point Image Annotation
图片预览组件 SHALL 在图片上提供可选的编辑模式；编辑模式下用户点击图片即可新增一个按顺序编号的标点，并可在同一张图片上维护多个标点。

#### Scenario: Add ordered points
- **WHEN** 用户在已加载的图片上连续点击多个位置
- **THEN** 组件按照点击顺序创建 `1、2、3...` 标点，并通过受控值向父组件返回相同顺序的坐标数组

#### Scenario: Ignore invalid click area
- **WHEN** 用户点击图片容器的空白区域、图片尚未加载或图片处于只读模式
- **THEN** 组件不新增标点，也不改变当前坐标值

### Requirement: Point Editing
编辑模式 SHALL 支持选中、拖动、删除单个标点和清空全部标点；删除后剩余标点 SHALL 按数组顺序重新编号。

#### Scenario: Move an existing point
- **WHEN** 用户拖动已有标点到图片范围内的新位置
- **THEN** 组件更新该点坐标，保持其在数组中的顺序，并限制坐标不超出图片边界

#### Scenario: Remove a point
- **WHEN** 用户删除某个标点
- **THEN** 组件移除对应坐标，剩余标点重新编号并按原相对顺序输出

#### Scenario: Clear all points
- **WHEN** 用户执行清空操作并确认
- **THEN** 组件输出空数组并移除画布上的所有标点

### Requirement: Normalized Coordinate Contract
组件 SHALL 以图片左上角为原点，使用相对于图片实际内容尺寸的归一化坐标输出：`x` 和 `y` 均为 `0` 到 `1` 之间的数字，输出数组顺序即标点顺序。

#### Scenario: Responsive preview
- **WHEN** 图片在不同窗口尺寸或不同预览弹窗尺寸下缩放
- **THEN** 已有标点仍定位在相同图片内容位置，父组件收到的归一化坐标不因显示尺寸变化而改变

#### Scenario: Coordinate precision
- **WHEN** 用户新增或移动标点
- **THEN** 组件输出有限精度的数值坐标，坐标被限制在 `[0, 1]` 范围内，不输出 NaN、Infinity 或负值

### Requirement: Controlled Value and Preview Modes
组件 SHALL 支持父组件传入已有坐标、通过双向绑定或等价事件输出变更，并提供只读预览模式；取消编辑 SHALL 恢复进入编辑前的坐标值。

#### Scenario: Load existing markers
- **WHEN** 父组件传入合法的已有坐标数组并打开图片预览
- **THEN** 组件按数组顺序显示对应编号的标点，并允许在编辑模式下继续修改

#### Scenario: Readonly display
- **WHEN** 父组件启用只读模式
- **THEN** 组件展示已有标点但不响应新增、拖动、删除和清空操作

#### Scenario: Cancel editing
- **WHEN** 用户打开编辑器后新增、移动或删除标点并点击取消
- **THEN** 组件关闭编辑状态，恢复打开前的坐标数组，不向父组件提交未确认结果

### Requirement: Image Loading and Existing Upload Compatibility
标点编辑器 SHALL 复用现有图片预览的 Blob 加载和资源释放逻辑；没有图片或图片加载失败时 SHALL 展示可理解的空状态，并保持现有上传、移除和只读预览行为不变。

#### Scenario: Preview authenticated image
- **WHEN** 父组件提供有效 `fileId`
- **THEN** 组件通过现有鉴权预览接口加载图片，图片成功后才允许编辑标点

#### Scenario: Preserve existing consumers
- **WHEN** 需求管理或事件管理继续以当前方式使用 `ImageUpload` 且未启用标点能力
- **THEN** 上传、预览、移除和表单字段行为与改造前一致
