# Create: Up and Away / 机械动力：直上云霄

> **修改版 0.0.3-beta · 2026-12-20**  
> 新增立体穿戴模型、马达运行倒计时和右下角飞行仪表。扭簧恢复为普通材料。沿用原项目许可证。

![穿戴模型正背面与两种电量状态的离线示意图](docs/models.png)

### 试用方法

- 普通扭簧只能用作材料，最多堆叠 64 个。更新旧世界前请备份。0.0.2 里放置的扭簧保留为静态方块，可挖回普通材料，旧储能不再可用。携带旧数据的物品可能无法与新材料合并。
- 扭簧马达顶部钢轴是唯一接口。无红石时输入动力上弦，转速正负均可，消耗 16 SU/RPM。256 RPM 下需 15 分钟充满。
- 顶端连接齿轮箱或传动轴，在动力源支路装离合器，负载接在离合器与马达之间。先断开动力源，再给马达红石信号。任意非零储能即可输出 64 RPM、1024 SU。撤销红石暂停，过载或仍被外部驱动时不扣能。空转消耗能量。生存模式挖回保留整单位储能。
- 马达续航按游戏时间显示为分和秒，满弦 60:00。查看物品说明、戴工程师护目镜、使用 Jade 或空手右键马达。充能时数值表示已有储能可支撑的时长。
- 飞行服穿戴时使用独立胸甲模型，肩甲跟随手臂。右下角表盘显示百分比和剩余飞行时间，剩余 20% 或更低时改为橙色，按 F1 一同隐藏。图片由几何数据离线生成，字体为示意。
- 飞行服右键地面或竖轴底面放置，亦可右键空充能架装入。上方接入有动力的竖轴，消耗 8 SU/RPM。256 RPM 下约 20 秒充满，充满瞬间响一次。空手右键取回，手持对空右键穿戴，Alt+F 切换飞行权限，双击跳跃起飞。旧版挂在轴上的服装仍可取回，保留原轴。
### 验证范围

Java 21 直接编译全部源码通过，已检查资源引用、配方结构、掉落配置与能量计算。通过 Minecraft 模型烘焙检查。未验证完整 Gradle 构建、游戏实际渲染、多人同步或模组联动。测试 JAR 由编译产物与资源直接打包。使用 JDK 21 正常构建后运行 `java -ea -cp build/classes/java/main tools/EnergyCheck.java` 可复测能量公式。

**Target:** Minecraft Java 1.21.1 + NeoForge 21.1.228+ + Create 6.0.10 +
Create: Aeronautics 1.3.2 + Aeronautics-required Sable.


### 🎮 Game & Modding

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=for-the-badge)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1.228-F15A24?style=for-the-badge)
![Create](https://img.shields.io/badge/Create-6.0.10-E5A75B?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Aeronautics](https://img.shields.io/badge/Create%20Aeronautics-1.3.2-608CB5?style=flat-square)
![Gradle](https://img.shields.io/badge/Gradle-8.14.3-02303A?style=flat-square&logo=gradle&logoColor=white)
![Jade](https://img.shields.io/badge/Jade-Optional-51A351?style=flat-square)
![Platform](https://img.shields.io/badge/Platform-Java%20Edition-blue?style=flat-square)

### 📦 Version

![Version](https://img.shields.io/badge/Version-v0.0.3beta-blue?style=for-the-badge)
![Development](https://img.shields.io/badge/Status-Experimental-orange?style=for-the-badge)
![Testing](https://img.shields.io/badge/Testing-In%20Progress-yellow?style=for-the-badge)

### ⚖️ License & Permissions

[![License](https://img.shields.io/badge/License-NC--SA%201.0-red?style=for-the-badge)](LICENSE)
![Noncommercial](https://img.shields.io/badge/Commercial%20Use-Prohibited-red?style=flat-square)
![Share Alike](https://img.shields.io/badge/Derivatives-Share%20Alike-purple?style=flat-square)
![Source](https://img.shields.io/badge/Redistribution-Source%20Required-blue?style=flat-square)
![Source Available](https://img.shields.io/badge/Source-Available-green?style=flat-square)
![Not OSI](https://img.shields.io/badge/OSI%20Open%20Source-No-orange?style=flat-square)

### 📊 GitHub Statistics

[![Stars](https://img.shields.io/github/stars/baobodadazz/Create-Up-And-Away?style=flat-square&logo=github&label=Stars)](https://github.com/baobodadazz/Create-Up-And-Away/stargazers)
[![Forks](https://img.shields.io/github/forks/baobodadazz/Create-Up-And-Away?style=flat-square&logo=github&label=Forks)](https://github.com/baobodadazz/Create-Up-And-Away/forks)
[![Issues](https://img.shields.io/github/issues/baobodadazz/Create-Up-And-Away?style=flat-square&label=Issues)](https://github.com/baobodadazz/Create-Up-And-Away/issues)
[![Pull Requests](https://img.shields.io/github/issues-pr/baobodadazz/Create-Up-And-Away?style=flat-square&label=Pull%20Requests)](https://github.com/baobodadazz/Create-Up-And-Away/pulls)

![Last Commit](https://img.shields.io/github/last-commit/baobodadazz/Create-Up-And-Away?style=flat-square&label=Last%20Commit)
![Repository Size](https://img.shields.io/github/repo-size/baobodadazz/Create-Up-And-Away?style=flat-square&label=Repository%20Size)
![Top Language](https://img.shields.io/github/languages/top/baobodadazz/Create-Up-And-Away?style=flat-square&logo=java)


## 目录

- `src/main/java/.../` — NeoForge Java gameplay code, network packet, 2 Mixins
- `src/main/resources/data/.../recipe/` — workbench, crushing, assembly, mechanical crafting
- `src/main/resources/assets/.../textures/` — all new item/block/armor pixels
- `src/main/resources/assets/.../ponder/` — Ponder schematics and Java scenes
- `tools/check_resources.py` — resource/recipe correctness assertions
- `.github/workflows/build.yml` — GitHub Actions build, outputs `build/libs/*.jar`

## 已编写的功能

| 组件 | 设定 | 主要文件 |
|---|---|---|
| 下界合金粉末 | 2% 粉末 / 98% 原锭，互斥结果、免疫火焰 | `mixin/CrushingRollMixin.java` |
| 悬浮核心 | 注液2次、冲压2次、机械手装齿轮；进度条/下一步；反重力 | `IncompleteCoreItem.java`, `CommonEvents.java` |
| 溜槽行为 | 无鼓风机时核心尝试上行 | `mixin/ChuteBuoyancyMixin.java` |
| 扭簧 | 三块竖直铜板，制作扭簧马达或飞行服的材料 | `recipe/torsion_spring.json` |
| 勾鞋 | 1 护甲、不可损坏 | `ModRegistry.java` |
| 铁丝网 | 任何人均可站在上面；勾鞋提供锚定并限制跳跃 | `WireMeshBlock.java` |
| 扭簧马达 | 额定 256 RPM / 4096 SU，15 分钟充满；红石输出 64 RPM / 1024 SU，持续 1 小时 | `SpringMotorBlockEntity.java` |
| 飞行服装 | 机械动力合成；免火；带有穿戴贴图；Alt+F 飞行 1 小时 | `FlightSystem.java`, `ClientKeyAndHud.java` |
| 飞行服充能架 | 飞行服可直接放置或装入充能架，空手右键取回 | `FlightDockBlockEntity.java` |
| 兼容 | Create recipe data (JEI 显示), 工程师护目镜, Jade 可选进度条, Ponder W | `UpAndAwayPonder.java` |

模型与像素材质已预生成。使用 Node.js 18+ 执行 `node tools/art.mjs` 可重新生成。

## 本地构建（有网络连接时）

先安装 JDK 21，使用项目自带 Gradle Wrapper。Windows 请用 gradlew.bat。Gradle 首次执行需要联网下载
NeoForge/MC/Create/Ponder/Flywheel/Registrate 相关开发依赖。

```bash
python tools/check_resources.py
./gradlew build --stacktrace --no-daemon
```


## 安装与测试

1. 将编译通过的 jar 放入 MC 1.21.1 NeoForge 的 `mods` 文件夹。
2. 同时安装兼容版本 Create、Create Aeronautics 1.3.2 和它所需的依赖（Sable 等）。
   JEI 需要另行安装（模组利用 Create 原生配方类别，不包含 JEI 本体）。
3. 新建世界先在创造模式测试 `/give @p create_up_and_away:levitation_core`；
   然后检查粉碎轮的配方查询、工序进度与反重力溜槽。
4. 合成勾鞋并在铁丝网上测试防上浮。
5. 以 256 RPM/4096 SU 接通马达顶部，将飞行服放在另一条竖轴下方，观察 Jade/护目镜进度；
   尝试红石放电及 Alt+F 飞行并观察 HUD。
6. 多人服测试资源和飞行权限同步，尤其关注 Create 6 与航空学 1.3.2
   的更新所带来的 API 差异。

## 许可

本项目自本许可证生效的新版本起，采用 **Create Up and Away Noncommercial
Share-Alike License 1.0**（自定义非商业相同协议共享许可证），全文见
[`LICENSE`](LICENSE)。**这不是 GPL，也不是 OSI 定义的开源许可证。**

- **禁止商业使用：** 未获相应权利人单独书面授权，不得销售、付费分发、
  用作付费服务或商业产品的一部分，包括以广告收入为目的的分发。
- **非商业修改和分享允许：** 对外分发修改版时，必须沿用相同许可证、
  标明修改，并免费提供完整对应源码和构建说明。
- **私人修改无需公开：** 仅在本人设备上使用、没有分发时，不触发公开源码义务。
- **旧版本许可不追溯：** 曾合法以 MIT 获得的既有版本，相关 MIT 权利不因
  新版本换证而撤销；重新授权须确保所有代码与素材权利人同意。
- **第三方权利不变：** 本项目许可证不授予 Minecraft、Create、NeoForge、
  Create Aeronautics 等第三方项目的任何额外权限。

本项目原创像素素材与自有代码在授权范围内遵循本许可证。商业授权需另行
取得相关权利人的书面许可。