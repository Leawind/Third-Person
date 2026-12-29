# Leawind's Third Person 设计文档

## 2.x 构建架构（stonecutter + modstitch）

自 2.6.0 起，2.x 从「每个 Minecraft 版本一个分支」迁移为单分支多版本构建，架构与 3.x 对齐。

### 版本节点

- 所有源码位于根 `src/main`，以最新 Minecraft 版本（26.4）的 API 形态编写。
- 每个目标在 `versions/<mcver>-<loader>/gradle.properties` 中声明，git 中仅跟踪该文件，其余均为构建生成物。
- 当前注册的节点（20 个）：

| 节点 | mcVersion | 平台 |
|---|---|---|
| 1.20.1-fabric | 1.20.1 | fabric-loom-remap |
| 1.20.1-forge | 1.20.1 | moddevgradle-legacy |
| 1.20.4-fabric | 1.20.4 | fabric-loom-remap |
| 1.20.4-neoforge | 1.20.4 | moddevgradle |
| 1.21-fabric / 1.21-neoforge | 1.21.1 | fabric-loom-remap / moddevgradle |
| 1.21.4-fabric / 1.21.4-neoforge | 1.21.4 | 同上 |
| 1.21.9-fabric / 1.21.9-neoforge | 1.21.10 | 同上 |
| 1.21.11-fabric / 1.21.11-neoforge | 1.21.11 | 同上 |
| 26.1-fabric / 26.1-neoforge | 26.1.2 | fabric-loom / moddevgradle |
| 26.2-fabric / 26.2-neoforge | 26.2 | fabric-loom / moddevgradle |
| 26.3-fabric / 26.3-neoforge | 26.3 | fabric-loom / moddevgradle |
| 26.4-fabric / 26.4-neoforge | 26.4.1 | fabric-loom / moddevgradle |

- 1.20.4 不支持 LexForge（有意决策）：ModDevGradle legacyforge 仅支持 LexForge ≤1.20.1，1.20.4 的 forge 端由 neoforge（20.4.x）节点补位。
- 1.18/1.19 分支已冻结，不纳入本体系。

### 构建脚本

- `settings.gradle.kts`：stonecutter 插件与全部节点注册，`vcsVersion = 26.4-fabric`。
- `stonecutter.gradle.kts`：活动版本 `26.4-fabric`、插件声明（Modstitch 0.8.5、Fabric Loom 1.20.2、ModDevGradle 2.0.147；Gradle 9.9.2，以兼容 MC 26.4 的 `-mojang` LWJGL 版本后缀）、仓库、`buildAndCollect`、`checkChangelog`。
- `build.gradle.kts`：全部节点共用的中央脚本（`centralScript`），按 `modstitch.platform` 适配底层工具链；为 MDG 节点固定 NeoForm Runtime 2.0.31（modstitch 自带的 2.0.18 无法重编译 MC 26.3 源码）。
- 活动节点直接编译共享源码；非活动节点经 stonecutter 处理后编译 `versions/<node>/build/generated/stonecutter` 下的产物。

### 版本差异的表达方式

1. **注释条件**：`/*? if <cond> {*/ ... /*?} else {*/ /*旧形态*/ /*?}*/`，条件支持版本比较（`>=1.21.5`）、加载器常量（`fabric`/`neoforge`/`forge`）与 `&&`/`||`/`!`。
   - 混入类中的结构性差异（注入目标签名、字段、整段方法）用这种方式表达；
   - 非 active 加载器的平台入口类整体以注释形态存储。
2. **字符串替换**：`stonecutter.replacements.string(<条件>)`，用于纯改名。注意其**双向**语义：非匹配节点会把 `to` 形态反向归一化回 `from` 形态，且不同替换对的端点不得重复，否则 Gradle 报 Ambiguous replacement。
3. **按节点属性**：`versions/*/gradle.properties` 中的依赖版本、pack_format、发布版本列表等。

### 关键版本边界（共享源码 → 旧版本）

- `<26.4`：`Commands` 旧构造器存在并通过 `CommandsMixin` 初始化 `ItemPredicateArgument.itemPredicate(context)`（26.4+ 移除该构造器，`ItemPredicateArgument` 改为单例 `INSTANCE.parse(reader, ParseContext)`，在客户端进世界时基于 `RegistryAccess` 与 `enabledFeatures` 初始化）；26.4 起 `Entity#is(Entity)` 移除，共享代码改用 `!=`。
- `<26.3`：armorTranslucent→entityTranslucent（RenderTypes 移除了盔甲半透明便捷方法）、isViewBlocking 增加 AABB 参数、pack_format 出现次版本号并以 `[major, minor]` 整型数组编码（26.3 为 `[97, 1]`）。
- `<26.2`：mainCamera()→getMainCamera()、Gui→Hud、LevelExtractor→LevelRenderer、mc.gui→mc.screen、视角切换调用 `levelRenderer.needsUpdate()`（26.2+ 移除 `needsUpdate()` 且原版不再手动触发）。
- `<26.1`：renderCrosshair、state.level 包、getFov invoker/modifyFov、submitEntities 透明度批次提交。
- `<1.21.11`：Identifier→ResourceLocation、相机向量访问器、Camera#setup 签名。
- `<1.21.5`：renderEntity 注入、@Inject TAIL 形态的 KeyboardInputMixin（forge 兼容，避免 @ModifyArgs）、cameraEntity 字段、TimeUtil→Util。
- `<1.21.2`：getFov 返回 double、UseAnim、FastColor、KeyboardInput#tick 参数。
- `<1.20.5`：turnPlayer()V、Camera#move(DDD)、isEdible、弩充能谓词 NBT 形态（构建时资源过滤）。
- `<1.20.2`：getFrameTime。

### 依赖策略

- Architectury API 为必需依赖，继续承担加载器差异抹平（事件、按键注册、平台信息）。
- Cloth Config / YACL / ModMenu 为可选运行时依赖，开发环境全量引入以便编译配置界面代码。
- `inventory-java` 中仅用到的 `EventEmitter`、`Lazy` 两个类已按 MIT 协议 vendor 到 `lib.inventory` 包（对应旧 shadow relocate 后的位置），不再依赖 jitpack 与 shadow。
- MixinExtras：fabric/neoforge 运行时自带；forge 节点 compileOnly + annotationProcessor common 构件。
- 1.20.1-forge 使用 YACL 的 `-forge` 构件（intermediary 映射的 `-fabric` 构件无法在 MDG 的 mojmap 环境链接）。

### 发布

- `publishMods` 按节点发布至 Modrinth/CurseForge，项目 ID 在根 `gradle.properties`，令牌走环境变量，`DRY_RUN=false` 时才真正发布。
- 产物命名 `leawind_third_person-<version>+<loader>-<mcver>.jar`；sources jar 一并发布。
- `checkChangelog` 校验 changelog.md 格式，publish 工作流在发布前运行。
- CI：`build.yml`（手动触发）全节点构建并运行单测；`publish.yml`（`v2.*` 标签 / 手动触发）校验更新日志与单测后全节点构建并发布。

### Mixin 兼容性约束（继承）

- 禁止 `@Redirect`；共享 Mixin 禁止 `@ModifyArgs`（Forge 1.20.1 ModLauncher 的 `Args$N` 问题），旧版本一律使用 `@Inject TAIL` 等替代形态。
- Fabric 节点的 mixin 注解处理器对无法解析的目标**只警告不报错**——验证旧版本变体时必须审计构建日志中的 `Unable to locate` / `Cannot find target` 警告。
