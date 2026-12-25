# [WTF] Why Are There Namesake Fakeplayers

Fabric 服务端 Carpet 附属：为普通假人分配独立的确定性 UUID，阻止同名假人加载真实玩家的背包。

## 适用版本与安装

- Minecraft **1.21.1**、Java **21**
- Fabric Loader **0.20.1 或更高**
- Carpet **1.4.147**（官方适用于 1.21 / 1.21.1 的版本）
- 仅在服务端 `mods/` 放入本模组与 Carpet；无需 Fabric API，客户端无需安装。

构建输出为 `build/libs/namesake-fakeplayers-1.0.1.jar`，不要安装 `-sources.jar`。
停止服务器后安装，再启动即可生效；原有 `/player` 指令和 Carpet 设置继续使用。

## 1.0.1：修复重启后皮肤丢失

1.0.0 的普通假人在登录时会被原版 `PlayerList` 写入 `usercache.json`。独立 UUID 因此污染账号名称缓存，重启后 Carpet 会使用假人 UUID 查询账号皮肤，导致失败。

1.0.1 在 `GameProfileCache.safeAdd` 中拒绝名称与 `CarpetBot:` UUID 精确匹配的记录，覆盖登录写入和启动读取两个入口。已有污染项启动时自动忽略，下一次原版缓存保存时从文件中移除；不需要清空整个缓存。真人账号、原版离线 UUID 和 shadow 的缓存逻辑不变。假人 UUID 算法不变，已有 1.0.0 独立存档继续使用。

皮肤查询仍依赖 Mojang 或服务器配置的认证服务可用；此次修复解决的是错误 UUID 查询。

## 行为与存档

普通 `/player <name> spawn` 在原账号 Profile 和皮肤解析结束后、假人实体构造和存档加载前，替换为新 Profile：

```java
UUID.nameUUIDFromBytes(("CarpetBot:" + name.toLowerCase(Locale.ROOT))
        .getBytes(StandardCharsets.UTF_8));
```

大小写统一是为了避免 `Steve` 和 `steve` 产生两份假人存档；显示名保持解析后的原始名称。名称空间、大小写规则一经投入使用，不应再修改。账号改名后按新名字创建独立假人。

新 Profile 完整复制原 Profile 的所有属性，包括每条 `textures` 的原始值及签名。不会重新编码皮肤数据或更改签名，也不会修改真实账号的缓存 Profile。实际皮肤/披风可用性仍取决于原账号资料和原版客户端加载结果；无法解析的皮肤沿用 Carpet 的回退行为。

同一普通假人的实体、登录 cookie 和原版存档流程使用同一个独立 UUID。因此背包、末影箱和经验写入 `world/playerdata/<假人UUID>.dat`，统计写入 `world/stats/<假人UUID>.json`，进度写入 `world/advancements/<假人UUID>.json`（`world` 以服务器 `level-name` 为准）。再次召唤或重启后继续使用同一套数据；死亡掉落与 `keepInventory` 仍遵循原版规则。

安装后第一次召唤会从独立的新存档开始。本模组不自动迁移旧假人数据，因为旧假人 UUID 可能就是某位真人的 UUID。真实玩家现有的 UUID 存档保留原状。

`/player <name> shadow` 是 Carpet 对真实玩家的托管功能，设计上继续使用真人 UUID 与存档。本模组仅隔离普通 `spawn`，不改变 shadow、权限、白名单、封禁、假人重生或 Carpet 指令语义。它不承诺同名真人与假人同时在线；相关检查沿用 Carpet。

## 实现与兼容性

Mixin 修改 Carpet 1.4.147 编译产物 `EntityPlayerMPFake.lambda$createFake$2` 中的 `current` 局部变量，在 `NEW EntityPlayerMPFake` 前进行一次替换。此时异步皮肤查询已完成，之后构造器和 `CommonListenerCookie` 都读取更新后的变量。

另有一个原版 `PlayerList#getPlayerStats` 注入：对普通假人跳过旧版 `stats/<name>.json` 的自动迁移，避免把同名真人的历史统计改名挪用。真人及 shadow 的迁移行为保持原样。

该注入点经过官方发布 JAR 的字节码核对，并强制匹配一次。模组声明精确 Carpet 版本依赖；不兼容版本或注入失效会阻止加载，避免无声回退到不隔离 UUID 的行为。修改同一创建流程的其他 Carpet 附属需单独验证兼容性。

## 构建与验证

使用 JDK 21：

```sh
./gradlew build
```

单元测试覆盖污染缓存身份识别、固定 UUID、大小写和服务器语言环境、与在线/离线身份隔离、带签名且包含多条 textures 的完整复制、原 Profile 不变及无皮肤 Profile。

本次实际验证结果见 [VALIDATION.md](VALIDATION.md)。

可在测试存档中验证：

1. 准备一个有物品、末影箱物品、经验及进度的真人账号，退出。
2. 用 `/player <同名> spawn` 召唤普通假人，确认不会继承真人数据。
3. 给假人发物品和经验，正常退出并重召，确认独立数据恢复；重启服务器后再检查。
4. 关闭 `keepInventory`，杀死假人并收取掉落物，再召唤；确认物品不会重新出现在假人背包中。
5. 检查假人末影箱、统计和进度保存在独立 UUID 路径，并确认真人 UUID 文件未被假人修改。
6. 用原版客户端查看具有皮肤/披风的账号假人；确认纹理显示。另行确认 `shadow` 延续 Carpet 原有托管行为。

## 参考

- [Carpet 1.4.147 发布说明](https://github.com/gnembon/fabric-carpet/releases/tag/1.4.147)
- [对应版本 EntityPlayerMPFake 源码](https://github.com/gnembon/fabric-carpet/blob/1.4.147/src/main/java/carpet/patches/EntityPlayerMPFake.java)
- [Fabric Loader 0.20.1](https://maven.fabricmc.net/net/fabricmc/fabric-loader/0.20.1/)

MIT License。
