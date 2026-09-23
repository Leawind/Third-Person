# Third-Person 2.x Agent 指南

## 最高约束

“最高约束”这一二级标题下的内容由用户（人类开发者）亲自编写，Agent 不得擅动。

本项目是一个 Minecraft: Java Edition 的模组，实现更好的第三人称视角。

### 项目版本和维护现状

- v3 (3.x.x)：持续维护，目前仅发布 beta 版本，可进行破坏性更改；使用 stonecutter + modstitch 构建，全部mc版本和加载器逻辑都位于 `main` 分支。
- v2 (2.x.x)：持续维护。自 2.6.0 起与 v3 相同，使用 stonecutter + modstitch 单分支多版本构建，代码与文档都位于 `v2` 分支。旧的按 Minecraft 版本命名的版本分支（`1.20.1`、`26.2` 等）已冻结，仅作历史存档与紧急 hotfix 备用；1.18/1.19 时代的分支不再维护。
- v1：不再维护

v3 已经引入 Perspective API 依赖，v2 未曾引入，将来也不该引入或关心该依赖。

本文件所在分支应当是 `v2`，`v2` 分支是 2.x 唯一的开发分支，包含模组代码、Agent 指南与内部设计文档；在本地开发环境中本分支对应的 worktree 是 v2 版本唯一的 Vibe Coding 工作区。

### 文档管理

- Agent 指南
  - AGENTS.md（本文件）包含 Agent 应当遵循的规则和应知晓的经验
  - AGENTS-*.md 不纳入版本管理
    - AGENTS-LOCAL.md：因与本地开发环境相关而不适合放在 AGENTS.md 的内容，应当阅读
    - AGENTS-NOTES.md：有时效性的调查快照，通常应忽略，仅当用户明确要求时才访问
- 设计文档
  - 设计文档位于 docs/design.md 单个文件中，它应包含 v2 版本的功能、架构设计细节
  - 文档用简体中文编写，标点符号使用中国大陆规范
  - 文档代表目标，可超前于代码实现，不可滞后
  - 如果执行任务时发现现有文档存在错误、矛盾、过时、缺失等问题而应当修改，但用户没预料到，应向用户请示，不能编写超前于文档的实现或擅自修改文档

## 其他约束

### 任务执行

- 执行任务时应适时提交更改，而非完成全部任务后一次性提交
- 若踩到值得记录的坑，可在任务完成后报告

### 提交规范

- 提交信息遵循 Conventional Commits，用英语编写。
- 未经用户明确允许不要推送远端
- 未经用户明确允许不得修改已推送到远端的历史提交
- 意义不大的本地提交可以 squash

### 项目约束

- 尽量不要重新实现复杂的 Minecraft 原版逻辑；应在原调用路径上进行最小、可组合的注入。
- 2.x 是 stonecutter + modstitch 单分支多版本项目：共享源码在 `src/main`（以最新 MC 版本形态编写），加载器入口在 `platform/{fabric,forge,neoforge}`，版本节点在 `versions/<mc>-<loader>/gradle.properties`，包根为 `com.github.leawind.thirdperson`。详见 docs/design.md。
- 2.x 主开发线是 `v2` 分支；新功能与修复落在共享源码，所有版本节点随 `buildAndCollect` 一起构建验证。
- 1.20.4 不支持 LexForge（有意决策，ModDevGradle legacyforge 仅支持 LexForge ≤1.20.1），1.20.4 只有 fabric 和 neoforge 节点；不要尝试注册 `1.20.4-forge`。

### Mixin 兼容性

- 不要使用 `@Redirect`。它会排他地占用调用点，容易与其他模组冲突；优先使用可组合的 Mixin 或 MixinExtras 注入器。
- 需要支持 Forge 1.20.1 的共享 Mixin 不要使用 `@ModifyArgs`。Mixin 0.8.5 会在 `org.spongepowered.asm.synthetic.args` 动态生成 `Args$N`，而 Forge 1.20.1 的 ModLauncher 10 无法加载该包，造成目标类链接时的 `NoClassDefFoundError`。
- 出现 `org.spongepowered.asm.synthetic.args.Args$N` 缺失时，优先排查新引入的 `@ModifyArgs`；不要把它当作普通依赖或打包问题，也不要尝试将动态生成类放入模组 JAR。
- 需要改写多个参数时，选择不依赖动态 `Args` 的可组合注入方式，如多个 `@ModifyArg` 或合适的 MixinExtras 注入器。
- 包裹构造器时，使用 `@WrapOperation` 与 `@At(value = "NEW", target = "L目标类;")`，并在所有分支调用 `original`；不要把构造器作为普通 `INVOKE` 目标。

## 踩坑记录

实现中踩过并确认的坑，供后续任务避让；条目应写清现象与结论，不罗列排查过程。

- **stonecutter 字符串替换是双向的**。`replacements.string(条件) { replace(from, to) }` 在非匹配节点上会把 `to` 形态反向归一化回 `from` 形态。宽泛模式（如 `.yRot()`）会在新版本节点上误改老 API 调用（如 Entity 的 `getYRot()`）。模式必须限定到明确的接收者（`tempCamera.yRot()`），且不同替换对不得共享端点字符串，否则 Gradle 直接报 `Ambiguous replacement`。
- **Fabric 节点的 mixin 注解处理器对无法解析的目标只警告不报错**（`Unable to locate` / `Cannot find target`），编译通过不代表 mixin 能在运行时命中；forge（MDG）节点则硬报错。验证旧版本变体时必须审计构建日志中的这两类警告，并优先用 forge 节点当试金石。
- **非 active 加载器的平台入口类必须以「整块注释」形态存储**（`/*? if loader {*/ /*代码*//*? }*/`）。active 节点直接裸编译共享源码，若非 active 入口按活代码形态存储，active 节点会因缺少对应加载器 API 而编译失败。
- **intermediary 映射的 fabric 构件无法参与 MDG（forge）编译**（报 `无法访问class_2561` 之类）。forge 节点必须使用 SRG/mojmap 映射的原生 `-forge` 构件（如 YACL 3.6.1+1.20.1-forge 实际存在，旧分支"forge 上依赖 yacl-fabric"的做法不可迁移）。
- **改过的字符串替换 / 条件注释在验证旧节点前要删 `versions/<node>/build`**，stonecutter 缓存陈旧时 compileJava 会假性 up-to-date。
- **`versions/*/build` 下的 `stonecutter` 生成源码可直接查看**，折叠旧版本时先用 diff 对比生成物与分支源码，比读共享源码脑补条件展开快得多。
- **modstitch 的 classTweaker 在 loom 平台会以 fabric.mod.json 的 `accessWidener` 键指向 `classTweaker v1` 文件**，而 fabric-loader 自 0.18.0 才解析该格式（旧版报 `Invalid access widener file header`）。所有启用 classTweaker（当前为 <1.21.5）的 fabric 节点必须钉 `deps.fabricLoader >= 0.18.0`，且这同时抬高了发布产物的 loader 门槛，属有意为之。
- **stonecutter 嵌套条件必须用行形式条件 + 升级版注释包装**：外层「整块注释」区域内的内层条件写 `//? if … {` 行形式，其内容包装用 `/^ ^/`（`/*?` 块形式嵌在注释块内会报 `Unmatched scope closer`）。激活分支的 `/^` 会被剥壳，未激活分支在低层级时降级为 `/*`。
- **stonecutter replacements 只改写活跃代码**，条件注释块中的文字保持原样；因此新写共享代码时应统一使用最新版本的 API 形态，靠双向 replacements 在旧节点上自动回退，而不是在非活跃块里手动维护旧形态。
- **MDG（neoforge）节点按 NeoForge 版本选择清单文件**：`<20.5` 用 `META-INF/mods.toml`（与 forge 1.20.1 共用同一模板），`>=20.5` 用 `META-INF/neoforge.mods.toml`。NeoForge 20.4 起硬拒旧 `mandatory` 依赖字段而 Forge 1.20.1 不认识新 `type` 字段，共用模板须经 modstitch 替换属性按加载器展开（见 `dep_required`/`dep_optional`）。
- **NeoForge 21+ 的两条运行期硬约束**：mod 总线事件（如 `RegisterKeyMappingsEvent`）经 `@EventBusSubscriber`（默认 game 总线）注册会直接抛 `IModBusEvent events are not allowed on the common NeoForge bus`，须用注入的 `IEventBus#addListener`；`LANGPROVIDER` mod-type 被移除，YACL neoforge 传递依赖的旧版 KotlinForForge 会让发现阶段崩溃，须 `exclude(group = "thedarkcolour")`。
- **runClient 残留的游戏 JVM 会锁死节点 build 目录和日志文件**（NeoForge dev 启动的进程命令行不含 `KnotClient`/`devlaunch` 关键字，仅按关键字查杀会漏）。重跑前确认没有存活的游戏进程，且上一个任务的日志句柄已释放，否则新日志重定向会静默失败。
