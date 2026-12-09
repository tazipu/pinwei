# 厨客 CookMan

家常菜谱 App，v2.0 为全新重写版本：Kotlin + Jetpack Compose + Material 3，数据全部内置，**不联网也能用**。

## 功能

- 首页：今日推荐（随机 4 道，可换一批）、十个分类入口、顶部搜索框
- 分类：分类切片 + 双列菜谱网格，按分类缓存结果
- 搜索：菜名 / 食材 / 分类三路匹配，输入停顿 180ms 自动检索，本地搜索历史
- 详情：菜名、难度星级、卡路里、原料与用量对照表、编号步骤、小贴士、一键收藏
- 收藏：本地持久化，收藏页双列展示，可随时取消
- 关于：数据来源与许可说明
- 深浅色主题跟随系统

## 数据源

开源项目 [Anduin2017/HowToCook](https://github.com/Anduin2017/HowToCook)（Apache-2.0）。当前收录 **374 道**中文菜谱：

| 分类 | 数量 | 分类 | 数量 |
| --- | --- | --- | --- |
| 荤菜 | 111 | 汤羹 | 24 |
| 素菜 | 65 | 饮品 | 23 |
| 主食 | 59 | 甜点 | 19 |
| 水产 | 28 | 半成品 | 10 |
| 早餐 | 25 | 调料 | 10 |

`tools/fetch_dishes.py` 下载仓库 tarball，解析 `dishes/<分类>/**/*.md`，把「预估难度 / 卡路里 / 必备原料和工具 / 计算 / 操作 / 附加内容」抽成结构化字段，输出 `app/src/main/assets/dishes.json`（约 736 KB）。数据随包体内置，运行时零网络请求。

> 该脚本需要能访问 `codeload.github.com`。如果本机拉不通，可在任意 Linux 机器上跑一遍，把生成的 `dishes.json` 拷到 `app/src/main/assets/` 即可。

## 技术栈

| 项 | 版本 |
| --- | --- |
| AGP | 9.5.0（内置 Kotlin 支持，不再单独应用 kotlin-android） |
| Gradle | 9.8.2 |
| Kotlin | 2.4.21 |
| Compose BOM | 2026.12.00 |
| compileSdk / targetSdk / minSdk | 37.1 / 36 / 24 |
| 本地存储 | DataStore Preferences（收藏 id 集合 + 搜索历史 JSON） |
| 序列化 | Gson（解析内置 assets） |
| 权限 | 无（`INTERNET` 已移除） |

架构是轻量 MVVM：`ViewModel + StateFlow` 单向数据流，UI 完全 Compose。依赖注入用 `CookManApp.repository` 单例 + `appViewModel {}` 辅助函数，没引入 Hilt/KSP。

## 目录

```
app/src/main/assets/dishes.json      内置菜谱数据
tools/fetch_dishes.py                数据抓取与解析脚本

app/src/main/java/com/cookman/app/
├── CookManApp.kt            应用入口，持有 DishRepository
├── MainActivity.kt          唯一 Activity，edge-to-edge
├── data/
│   ├── model/Dish.kt        Dish / DishCategory
│   ├── local/LocalStore.kt  DataStore 收藏与历史
│   └── DishRepository.kt    assets 解析 + 内存缓存 + 查询
└── ui/
    ├── theme/               品牌色（#DE9816）+ 深色方案 + 字体
    ├── nav/                 路由与底部导航
    ├── home / category / search / detail / favorite / about
    └── common/              菜谱卡片、区块标题、空态、ViewModel 工厂
```

`DishRepository` 首次访问时把 `dishes.json` 解析成内存列表（带 Mutex 防并发重复解析），之后分类、随机、搜索全是内存过滤。

## 构建

```powershell
.\gradlew.bat :app:assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`（约 14.4 MB）。需要本机 `local.properties` 指向 SDK，`compileSdk` 37.1 需安装 `platforms;android-37.1`。

## 与 v1.2.1 的关系

老版本（MVP + RxJava1 + ButterKnife + LitePal + MobAPI，2017 年）完整保留在 `legacy-1.2.1/`，仅作参考，不参与构建。老数据源 `apicloud.mob.com` 已停止服务，是重写的主因。

## 已知限制

- 菜谱来自社区众包，原料里偶尔混入「平底锅」这类工具项，未做剔除
- 部分菜谱的「计算」节缺失，此时详情页只显示原料名、不显示用量（374 道中有 9 道）
- 数据是打包时的快照，上游更新需要重跑脚本