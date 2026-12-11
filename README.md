# 烽火攻城 · Flame Siege

**简体中文** | [English](README.en.md)

**一款不联网、不氪金、装完就能玩的 Android 横屏攻城策略游戏。**

纯 Java + Canvas 手绘全部画面，没有图片资源包、没有广告 SDK、没有账号登录，也不需要网络权限。

[![Release](https://img.shields.io/badge/release-1.7.1-E8B45A)](https://github.com/yzOnline/flame-siege/releases/latest)
[![Platform](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)](#安装)
[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)](#构建)
[![License](https://img.shields.io/badge/license-MIT-3DA639)](#许可证)

<p align="center">
  <img src="artwork/icon-512.png" width="132" alt="烽火攻城图标">
</p>

## 30 秒上手

| 我想要 | 去哪里 |
| --- | --- |
| 直接装游戏 | [最新 Release](https://github.com/yzOnline/flame-siege/releases/latest) → 下载 `FlameSiege-x.y.z.apk` |
| 看全部历史版本 | [`releases/`](releases/) 目录，1.0.0 到 1.7.1 都保留 |
| 读源码 | [`source/`](source/)，可直接导入 Android Studio |
| 看每次改了什么 | [CHANGELOG.md](CHANGELOG.md) |

安装：Android 7.0 及以上，允许“安装未知来源应用”即可。APK 使用 V2 + V3 签名，覆盖安装不会丢存档。

## 这是什么

- **横屏攻城**：左侧我方大营，右侧敌城。拖兵到绿色部署区出兵，拆掉城门就赢，大营被打光就输。
- **十六关 · 六个时代**：冷兵器 → 火器 → 机械化 → 现代 → 未来 → 星海，每关换兵种外观和天空配色。
- **主城养成**：升级城池、加固城墙、修箭塔、建民居收税、兵器坊升级四类兵种、点将台任命主将。
- **单机存档**：进度存在本机 SharedPreferences，不联网、不上传。

## 玩法要点

- **出兵**：按住底部兵种卡，拖进左侧绿色部署区松手。落点不在区域内不扣军令。
- **锁敌**：士兵部署后自动找最近敌军，跨位置追击，进入射程就开火，不需要手动点目标。
- **四类兵种**：刀盾兵抗线、弓箭手远程、冲车破门（对城门约 3.1 倍破坏）、投石车范围杀伤。
- **战术**：火计烧城门并灼烧守军；擂鼓全军攻击 +50%；主将技能 30 秒冷却（铁壁减伤回血 / 火箭雨 / 全军冲锋）。
- **士气**：击杀积累士气，最高给全军 +25% 攻击；自己人阵亡会掉士气。
- **星级与速攻**：按大营剩余生命评 1–3 星，限时破门还有额外金币。
- **加速**：战斗中可切 1× / 2×，刷关不用干等。

## 十六关

| # | 关卡 | 时代 | # | 关卡 | 时代 |
| --- | --- | --- | --- | --- | --- |
| 1 | 破门 | 冷兵器 | 9 | 铁壁 | 现代 |
| 2 | 夺隘 | 冷兵器 | 10 | 雷海 | 未来 |
| 3 | 陷城 | 冷兵器 | 11 | 天穹 | 星海 |
| 4 | 火药 | 火器 | 12 | 星门 | 星海 |
| 5 | 铁流 | 火器 | 13 | 陨星 | 星海 |
| 6 | 钢甲 | 机械化 | 14 | 熔核 | 星海 |
| 7 | 雷霆 | 现代 | 15 | 虚空 | 星海 |
| 8 | 终局 | 未来 | 16 | 终焉 | 星海 |

## 版本历史

所有版本的 APK 和源码都在 `releases/<版本号>/`，不会被新版本覆盖。

| 版本 | APK | 源码 | 主要内容 |
| --- | --- | --- | --- |
| 1.7.1 | [APK](releases/1.7.1/FlameSiege-1.7.1.apk) | [源码](releases/1.7.1/FlameSiege-1.7.1-source.zip) | 修复主菜单右侧关卡与出征点不动。 |
| 1.7.0 | [APK](releases/1.7.0/FlameSiege-1.7.0.apk) | [源码](releases/1.7.0/FlameSiege-1.7.0-source.zip) | 十六关、士气、速攻奖励、六时代天空配色。 |
| 1.6.0 | [APK](releases/1.6.0/FlameSiege-1.6.0.apk) | [源码](releases/1.6.0/FlameSiege-1.6.0-source.zip) | 战场贴图重绘、主将主动技能、2× 加速。 |
| 1.5.1 | [APK](releases/1.5.1/FlameSiege-1.5.1.apk) | [源码](releases/1.5.1/FlameSiege-1.5.1-source.zip) | 移除路线标记；升级改为主菜单弹出面板。 |
| 1.5.0 | [APK](releases/1.5.0/FlameSiege-1.5.0.apk) | [源码](releases/1.5.0/FlameSiege-1.5.0-source.zip) | 十二关、星海时代、点将台、城墙箭塔、星级。 |
| 1.4.0 | [APK](releases/1.4.0/FlameSiege-1.4.0.apk) | [源码](releases/1.4.0/FlameSiege-1.4.0-source.zip) | 主城建设独立界面 + 新图标。 |
| 1.3.0 | [APK](releases/1.3.0/FlameSiege-1.3.0.apk) | [源码](releases/1.3.0/FlameSiege-1.3.0-source.zip) | 自动锁敌、跨位置追击、拖拽部署。 |
| 1.2.0 | [APK](releases/1.2.0/FlameSiege-1.2.0.apk) | [源码](releases/1.2.0/FlameSiege-1.2.0-source.zip) | 八关战役、主城经济、兵器坊。 |
| 1.1.0 | [APK](releases/1.1.0/FlameSiege-1.1.0.apk) | [源码](releases/1.1.0/FlameSiege-1.1.0-source.zip) | 竖屏改横屏，左营右城。 |
| 1.0.0 | [APK](releases/1.0.0/FlameSiege-1.0.0.apk) | [源码](releases/1.0.0/FlameSiege-1.0.0-source.zip) | 竖屏初版，三路线四兵种。 |

## 构建

需要 JDK 17、Android SDK（compileSdk 33、build-tools 37.0.0）、Gradle 8.x：

```bash
export ANDROID_HOME=/path/to/android-sdk
export JAVA_HOME=/path/to/jdk-17
gradle assembleRelease
```

`source/` 与归档源码包已移除 keystore 和签名口令，直接构建得到的是未签名 APK，需要自己配置签名。

## 技术说明

- 包名 `com.nebula.siege`，`minSdk 24`、`targetSdk 33`、`compileSdk 33`，横屏 `sensorLandscape`。
- 纯 Java + Android Canvas，无第三方引擎、无广告、无联网权限、无设备信息读取。
- 单 Activity + 自绘 View，所有画面、图标、粒子都是代码绘制。

## 已知限制

- 云主机没有 Android 真机或模拟器，所以发布前只做了编译、清单与签名校验；触控手感、不同分辨率布局和 2× 速度下的帧率需要真机验收。
- 存档只在本机，卸载会清空进度。
- 目前只有简体中文。

## 反馈

发现 Bug 或想提关卡、兵种建议，直接开 [Issue](https://github.com/yzOnline/flame-siege/issues)，请写明机型、Android 版本、关卡和复现步骤。

## 许可证

本项目采用 **MIT License**，可自由使用、修改、再发布和商用，保留版权声明与许可证文本即可。见 [LICENSE](LICENSE)。
