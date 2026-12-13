# TaCZinTetra 第一人称副手渲染恢复记录

记录日期：2026-10-28（北京时间）
性质：公开的脱敏技术断点；原始 Session、日志、截图与运行目录仍保存在本机私有证据区。

## 状态

- Minecraft 1.20.1 / Forge 47.4.23 / Java 17。
- 枪械使用 TaCZ 的原生第一人称模型渲染 API；本 Mod 仅调整双持条件下的副手路由。
- 诊断版 JAR SHA-256：`E7777C84A514060B1FEB0925A87706B9DBDA2B630457F02B0C355B664F300D7C`。
- 源码与定向合同测试、`reobfJar` 曾通过；这些结果不代表游戏内副手渲染通过。

## 已有实机结果

四次隔离客户端尝试均成功进入世界，但截图只显示主手枪，副手枪未显示。最近一次运行包含 TaCZ 原生 `renderFirstPerson()` Invoker 路由；仍未观察到副手渲染入口日志，因此副手第一人称显示保持 **未通过**。

原始 Session 标识：

- `20261028T061824Z_forge-control_9b005f94`
- `20261028T062804Z_forge-control_39ce71a6`
- `20261028T064028Z_forge-control_116ff617`
- `20261028T064930Z_forge-control_32490c53`

四轮结果和失败证据均保留在本机私有证据区；本文件不包含本机目录路径或截图。

## 渲染调用链判断

TaCZ 的 `AnimateGeoItemRenderer` 会拦截副手手部渲染；其通用 `renderByItem()` 对第一人称上下文直接返回。当前实现尝试在双手均持有单手模块枪时放行副手事件，并在原生渲染器上调用 TaCZ 第一人称渲染入口。最近的运行未证明该入口实际执行。

## 下一步

1. 检查现有 Mixin 是否实际命中 `blockOffhandRender()`，并记录双枪条件判定。
2. 检查副手第一人称是否进入 `AnimateGeoItemRenderer.renderByItem()`。
3. 若没有入口，核查 Forge 事件分派、Mixin 目标和运行 JAR；若入口出现但画面缺枪，再查 TaCZ 模型资源路由。
4. 只有获得入口日志与真实截图一致的证据后，才能把副手渲染标记为通过。

## 2026-12-13 源码复核与代码修正

对当前 TaCZ 1.20.1-1.1.8-hotfix 及其 SimpleBedrockModel 接口源码复核后，确认原先检查的 `renderByItem()` 不是第一人称副手的入口：SBM 的 `FirstPersonRenderHandler` 会直接调用 `IFPGeoItemRenderer.renderFirstPerson()` 并取消原版手部事件。

副手在调用渲染器前还要通过 `IFPGeoItemRenderer.canRenderInHand(stack, OFF_HAND)`。该接口默认只允许主手；此外，`IFPAnimationInstance.occupiesView()` 默认返回 `true`，SBM 因而会认为主手枪械占满视野并拦截副手 pass。修正代码现已在 TiT 施工分支加入这两个门控的双手单手枪适配，并移除了无效的第一人称 `renderByItem()` 转发尝试。

这只是基于调用链源码的代码级修正，尚未启动游戏确认 Mixin 命中或画面结果。双枪截图、运行日志和真实游戏验收仍标记为 **NOT RUN / 未验收**。

## 同一修复清单中的其他已报告问题

- 主手剩余 1 发时仍可射击，计数停留在 1。
- 主、副手均无预期偏移/后坐力，且换弹按键无效。
- 副手枪械及两把枪的物品栏图标缺失。
- 主手射击动作中的摆臂可能是物品栏切换的放下/举起动画连续触发，需追踪触发源，不先归因于后坐力。

优先复用 TaCZ 现有的射击、弹药、换弹、动画与模型 API；逐项通过真实游戏证据验证。不得将源码或构建通过替代实机通过。
