# 烽火攻城 · Flame Siege

Android 横屏单机攻城策略游戏。纯 Java + Canvas 程序化绘制，不依赖外部图片、不联网，安装即可玩。

当前版本：**1.5.1（十二关 · 弹窗城防版）**

![icon](artwork/icon-512.png)

## 下载

- 最新 APK：[FlameSiege-1.5.1.apk](releases/1.5.1/FlameSiege-1.5.1.apk)
- 最新源码：[FlameSiege-1.5.1-source.zip](releases/1.5.1/FlameSiege-1.5.1-source.zip)
- 可浏览源码：[source/](source/)

## 版本历史

| 版本 | APK | 源码 | 主要内容 |
| --- | --- | --- | --- |
| 1.5.1 | [APK](releases/1.5.1/FlameSiege-1.5.1.apk) | [源码](releases/1.5.1/FlameSiege-1.5.1-source.zip) | 移除战场路线标记；升级改为主菜单左侧弹出面板，分页管理城池、房屋、点将。 |
| 1.5.0 | [APK](releases/1.5.0/FlameSiege-1.5.0.apk) | [源码](releases/1.5.0/FlameSiege-1.5.0-source.zip) | 十二关 + 星海时代、点将台、城墙箭塔、关卡星级、敌将波次。 |
| 1.4.0 | [APK](releases/1.4.0/FlameSiege-1.4.0.apk) | [源码](releases/1.4.0/FlameSiege-1.4.0-source.zip) | 独立主城界面 + 新图标。 |
| 1.3.0 | [APK](releases/1.3.0/FlameSiege-1.3.0.apk) | [源码](releases/1.3.0/FlameSiege-1.3.0-source.zip) | 自动锁敌 + 拖拽部署：士兵跨路线追击，卡牌拖到左侧绿色部署区松手出兵。 |
| 1.2.0 | [APK](releases/1.2.0/FlameSiege-1.2.0.apk) | [源码](releases/1.2.0/FlameSiege-1.2.0-source.zip) | 八关战役 + 主城养成：冷兵器到未来五个时代、建造房屋、升级城池、兵器坊、税赋。 |
| 1.1.0 | [APK](releases/1.1.0/FlameSiege-1.1.0.apk) | [源码](releases/1.1.0/FlameSiege-1.1.0-source.zip) | 横屏改版：战场改为左营右城，重绘天空、远山、城墙、城门、单位与弹道。 |
| 1.0.0 | [APK](releases/1.0.0/FlameSiege-1.0.0.apk) | [源码](releases/1.0.0/FlameSiege-1.0.0-source.zip) | 竖屏初版：上下对攻、三路线、四兵种、城门/大营血量与波次。 |

所有历史版本的 APK 与源码都保留在 `releases/`，不会被新版本覆盖；当前源码同时放在 `source/` 便于直接浏览。

## 1.5.1 更新

- 战斗背景不再显示三条路线横线、箭头和高亮标记；接战和部署按自由战场位置进行。
- 主菜单左侧预留升级面板：关闭时显示“城池”和“房屋”两个入口；点击后在同一区域弹出升级面板。
- 城池分页：升级城池、加固城墙、修建箭塔、兵器坊、切换点将台。
- 房屋分页：建造民居、征收税赋、查看民居与税赋收益。
- 点将分页：任命三名主将之一；弹窗可关闭，不遮挡右侧关卡卡片。

## 玩法

- 我方从左下大营出兵，目标是拆掉右侧敌城城门；敌方从城门出兵，目标是打掉我方大营。
- 按住底部兵种卡，拖到左侧绿色部署区后松手出兵；落点必须在部署区内，合法落点才扣军令。
- 士兵自动锁敌：部署后自动寻找最近敌军，跨路线追击，进入射程后攻击。
- 四类兵种：前排、远程、破门、范围；冲车对城门有约 3.1 倍破坏，投石车有范围伤害。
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

云主机没有 Android 真机/模拟器。APK 已完成编译、`aapt2` 清单与图标资源校验、V2/V3 签名校验；弹窗布局、触控命中、部署区和星级结算仍需在真机验收。
