## Context

当前 `track-admin/src/components/ImageUpload.vue` 同时承担上传、鉴权预览和预览弹窗，需求管理与事件管理共用该组件。预览接口返回 Blob，前端通过 `URL.createObjectURL` 显示；项目没有图片编辑类第三方依赖。本 change 只增加前端状态和交互，坐标不写入后端。

## Goals / Non-Goals

**Goals:**

- 在现有预览弹窗内提供可复用的多点标记编辑层。
- 用归一化坐标保证图片缩放、响应式布局和窗口尺寸变化下的位置稳定。
- 通过受控 props/events 让需求页、事件页或其他父组件决定是否接收和使用坐标。
- 不启用标点时完全保持现有 `ImageUpload` 行为。

**Non-Goals:**

- 不修改图片二进制，不生成带标记的新图片文件。
- 不增加后端接口、数据库字段或坐标持久化。
- 不实现自由绘制、矩形/多边形、缩放旋转、撤销重做等通用图片编辑能力。

## Decisions

### 1. DOM overlay over canvas

使用 `position: relative` 的图片容器叠加绝对定位标点，标点使用 Vue 模板渲染。坐标换算基于图片元素的 `getBoundingClientRect()`，不引入 canvas 或第三方编辑库。

**理由:** 标点数量少、交互简单，DOM 节点更容易实现编号、键盘/鼠标事件、只读状态和 Element Plus 样式；同时避免新增依赖和打包体积。

### 2. Separate marker layer with optional ImageUpload integration

新增 `ImageMarkerEditor.vue` 负责标点状态、坐标换算和编辑工具栏；`ImageUpload.vue` 只增加可选的标点 props/events，并在预览弹窗中挂载编辑层。未传入标点能力相关 props 时不渲染编辑层。

**替代方案:** 直接重写 `ImageUpload.vue` 的所有预览逻辑会扩大回归范围；单独做完整的上传组件会重复现有 Blob、上传和资源清理逻辑。

### 3. Normalized coordinates

对点击位置使用 `(clientX - rect.left) / rect.width` 和 `(clientY - rect.top) / rect.height` 计算 `x/y`，输出时裁剪到 `[0, 1]` 并按固定小数精度序列化。组件内部仍可保留浮点值，展示层只负责映射回当前图片尺寸。

**理由:** 像素坐标会随弹窗尺寸和设备 DPR 变化；归一化坐标适合父组件后续自行持久化或映射到原图。

### 4. Draft state and commit events

打开预览时复制父组件传入的坐标数组作为草稿；编辑操作只修改草稿。点击确认时触发 `update:markers`/`markers-change`，点击取消时丢弃草稿并关闭编辑状态。只读模式直接显示输入值，不创建草稿操作入口。

### 5. Pointer interaction

使用 Pointer Events 处理鼠标和触摸拖动；新增点通过图片内容区点击触发，点位自身阻止冒泡。删除和清空提供明确按钮，拖动结束后统一输出一次变更，避免拖动过程产生大量父组件更新。

## Risks / Trade-offs

- [Risk] 图片使用 `object-fit: contain` 时，元素盒子可能包含上下或左右留白，直接按盒子计算会产生偏移 → 使用图片实际渲染区域的尺寸和偏移计算，或将预览容器固定为图片自然宽高比例并让标记层与图片同尺寸。
- [Risk] 远程 Blob 尚未加载完成时用户打开预览 → 图片加载完成事件前禁用标点交互，并在失败时清空临时 URL。
- [Risk] 父组件传入非法坐标或图片切换后沿用旧点位 → 对输入进行过滤/裁剪；`fileId` 变化时清空不属于当前图片的草稿，除非父组件明确提供新坐标。
- [Risk] 现有 `ImageUpload` 预览逻辑回归 → 保留默认 props 行为，先覆盖无标点、只读和已有图片三条路径，再接入业务页面。

## Migration Plan

1. 新增标点子组件和 ImageUpload 的可选接口。
2. 在需要标点的页面显式传入 `markers` 和编辑开关；不需要的页面保持原调用方式。
3. 前端验证通过后直接随管理后台发布；无需数据库迁移或后端回滚脚本。
4. 如需撤回，只需移除业务页面的标点 props，基础图片上传/预览仍可继续使用。
