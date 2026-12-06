# 烽火攻城 · Flame Siege

Android 横屏单机攻城策略游戏。纯 Java + Canvas 程序化绘制，不依赖外部图片、不联网，安装即可玩。

当前版本：**1.4.0（独立主城版）**

![icon](artwork/icon-512.png)

## 下载

- 最新 APK：[FlameSiege-1.4.0.apk](releases/1.4.0/FlameSiege-1.4.0.apk)
- 最新源码：[FlameSiege-1.4.0-source.zip](releases/1.4.0/FlameSiege-1.4.0-source.zip)
- 可浏览源码：[source/](source/)

## 版本历史

| 版本 | APK | 源码 | 主要内容 |
| --- | --- | --- | --- |
| 1.4.0 | [APK](releases/1.4.0/FlameSiege-1.4.0.apk) | [源码](releases/1.4.0/FlameSiege-1.4.0-source.zip) | 独立主城界面 + 新图标：主菜单只选关出征，建造/升级/税赋/兵器坊移入第二个界面。 |
| 1.3.0 | [APK](releases/1.3.0/FlameSiege-1.3.0.apk) | [源码](releases/1.3.0/FlameSiege-1.3.0-source.zip) | 自动锁敌 + 拖拽部署：士兵跨路线追击，卡牌拖到左侧绿色部署区松手出兵。 |
| 1.2.0 | [APK](releases/1.2.0/FlameSiege-1.2.0.apk) | [源码](releases/1.2.0/FlameSiege-1.2.0-source.zip) | 八关战役 + 主城养成：冷兵器到未来五个时代、建造房屋、升级城池、兵器坊、税赋。 |
| 1.1.0 | [APK](releases/1.1.0/FlameSiege-1.1.0.apk) | [源码](releases/1.1.0/FlameSiege-1.1.0-source.zip) | 横屏改版：战场改为左营右城，重绘天空、远山、城墙、城门、单位与弹道。 |
| 1.0.0 | [APK](releases/1.0.0/FlameSiege-1.0.0.apk) | [源码](releases/1.0.0/FlameSiege-1.0.0-source.zip) | 竖屏初版：上下对攻、三路线、四兵种、城门/大营血量与波次。 |

所有历史版本的 APK 与源码都保留在 `releases/`，不会被新版本覆盖；当前 1.4.0 源码同时放在 `source/` 便于直接浏览。

## 1.4.0 更新

- 主菜单只保留关卡选择、出征和“进入主城建设”入口。
- 建造房屋、升级城池、征收税赋、兵器坊全部移入独立主城界面。
- 主城界面顶部四张状态卡：金币、城池等级、民居、税赋。
- 兵器坊返回主城，再由主城返回主菜单。
- 新桌面图标：深蓝底、金色城堡城门、青蓝火焰；提供五套密度 PNG。

## 玩法

- 我方从左下大营出兵，目标是拆掉右侧敌城城门；敌方从城门出兵，目标是打掉我方大营。
- 按住底部兵种卡，拖到左侧绿色部署区后松手出兵；落点必须在部署区内，合法落点才扣军令。
- 士兵自动锁敌：部署后自动寻找最近敌军，跨路线追击，进入射程后攻击。
- 四类兵种：前排、远程、破门、范围；冲车对城门有约 3.1 倍破坏，投石车有范围伤害。
- 火计：35 军令，城门 -72，并灼烧城门附近敌军，冷却 18 秒。
- 擂鼓：30 军令，我方攻击 +50% 持续 10 秒，冷却 22 秒。
- 主城建设：建造房屋增加税赋与通关奖励；升级城池提升大营、军令恢复和武器上限；兵器坊升级四类兵种武器。

## 构建

需要 JDK 17、Android SDK（compileSdk 33、build-tools 37.0.0）和 Gradle 8.x。

```bash
export ANDROID_HOME=/path/to/android-sdk
export JAVA_HOME=/path/to/jdk-17
gradle assembleRelease
```

归档源码包已移除 keystore 与签名口令，直接构建得到的是未签名 APK。

## 验收说明

云主机没有 Android 真机/模拟器。APK 已完成编译、`aapt2` 清单与图标资源校验、V2/V3 签名校验；主城入口、独立主城布局、拖拽手感、部署区边界和横屏旋转仍需在真机验收。
