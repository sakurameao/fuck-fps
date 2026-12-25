# fuck fps (blockcull)

Minecraft 1.20.1 Forge 客户端剔除/性能模组。

## 功能

- 静态 Bedrock 模型（TaCZ 方块实体）内部：剔除同一骨骼内相邻 cube 完全覆盖的面。
- 方块实体：相机到中心的方块射线遮挡剔除 + 最大距离剔除（缓存 200ms）。
- 远处 LOD：TaCZ 装饰方块实体超过距离阈值后用一个贴图 billboard 代替整模型。
- 实体遮挡剔除：相机到实体眼睛被方块挡住则不渲染（非本地玩家）。
- 帧生成（帧混合）：在画面呈现层把上一帧 A 与当前帧 B 按比例混合成 N-1 个中间帧插入 A→B 之间，不重跑渲染管线，因此与 Oculus/Iris 光影、TaCZ 共存；代价是低帧率时可能有重影。`frameGenCount` 2–6。
- 光影兼容：Iris/Oculus 启用光影时，只在阴影 pass（从光源相机渲染）跳过遮挡剔除/LOD；主 pass 仍正常剔除；面剔除始终保留。

## 配置

`config/blockcull-client.toml`：

| 键 | 默认 | 说明 |
|---|---|---|
| cullOccludedBlockEntities | true | 方块实体遮挡/距离剔除 |
| maxBlockEntityDistance | 96.0 | 方块实体最大渲染距离 |
| lodBillboard | true | 远处 billboard LOD |
| lodDistance | 48.0 | LOD 触发距离 |
| cubeFaceCulling | true | cube 面剔除 |
| cullOccludedEntities | true | 实体遮挡剔除 |
| frameInterpolation | true | 帧混合插帧开关 |
| frameGenCount | 2 | 每真实帧输出帧数（2–6） |
| resolutionScale | 1.0 | 内部渲染分辨率缩放（0.25–1.0，1.0 关闭）；低于 1.0 时主渲染目标变小、呈现时放大（GGTU classic 风格），GUI 会变糊/错位，谨慎使用 |
| showFrameStats | true | HUD / F3 显示帧生成统计 |

## 安装

把 `fuck fps-1.0.11.jar` 放进 Forge 1.20.1 实例的 `mods/`，需要 TaCZ 1.2.0+。
