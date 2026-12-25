# [WTF] Why Are There Namesake Fakeplayers

这是一个 Fabric Carpet 附属模组。这个模组只为了解决一件事：玩家召唤与其他玩家同名的假人时，假人会继承该玩家的背包。这会让每个玩家都能随意掏别人包里的物品。

本模组完整保留了假人所有默认行为，仅隔离了假人和真玩家的 uuid，假人头上的名字不会改变，也可以正常显示正版ID的皮肤。

## 版本与安装

- Minecraft **1.21.1**
- Fabric Loader **0.20.1 or Above**
- Carpet **1.4.147**
- 服务端需装，客户端无效

## Build

使用 JDK 21：

```sh
./gradlew build
```

## 本模组的原理

实现原理非常简单，更改了 Carpet 计算假人 UUID 的默认代码

使用 `/player <名字> spawn` 生成普通假人时，在假人名字前添加前缀再计算 UUID。前缀区分大小写，默认是「CarpetBot:」，可在配置文件中修改。这个前缀不会显示在假人头上。

`shadow` 命令仍使用真人 UUID。

## 配置 UUID 前缀

模组配置文件位于 `config/namesake_fakeplayers.json`，默认内容如下：

```json
{"uuidPrefix":"CarpetBot:"}
```

修改前缀后重启生效，同名假人会使用另一套存档，背包、末影箱、经验、统计和进度不会自动迁移。旧前缀的假人 UUID 仍然保存，改回原前缀并重启即可重新读取。

前缀不能为空或全是空白，也不能以 `OfflinePlayer:` 开头，以免与离线玩家的 UUID 冲突。配置无效时服务器会停止启动并提示错误。

MIT License。
