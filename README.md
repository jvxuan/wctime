# WCtime（WCT）原生 Android

纯原生实现的天气 / 日历 / 世界时钟工具。四 Tab（天气 / 日历 / 时间 / 设置）已落地，数据本地持久化，离线可用。

## 技术栈

- 语言：Kotlin 1.8.22（JDK 11）
- UI：View 体系 + Material Components + BottomNavigationView
- 存储：Room 2.6.1（标注事件表）+ Coroutines/Flow；城市列表与设置走 DataStore 1.0.0
- minSdk 21 / targetSdk 34 / compileSdk 34
- 包名：`com.yizhizuo.weather`
- 三语：简中 / 繁中 / 英

## 版本约束（本机环境实测，与 PEW 原生一致）

- Gradle 7.6.4、AGP 7.4.2：受限于本机 JDK 11，不能上 AGP 8（需 JDK 17）。
- Kotlin 固定 1.8.22：1.9.22 的 stdlib 在 AGP 7.4 自带 D8 下 dexing 失败。
- `org.gradle.java.home` 指向复用的完整 JDK 11（含 `jlink`）；系统精简 JRE 缺 `jlink`。

## 构建

```bash
# sdk.dir 写入 local.properties（本机：/home/user/android-sdk）
./gradlew :app:assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`。

## 已覆盖

### 天气

- 实况卡：温度 / 天气状态 / 高低温；城市左右滑动切换，当前城市写入 DataStore。
- 24 小时横向预报（从当前小时起 24 条）；未来 15 天卡片（星期 / 今天标签 / 高低温）。
- Open-Meteo 拉取，地理编码内置坐标表兜底；天气码映射三语文案。
- 城市管理两级选择：8 大区 46 城；添加 / 删除 / 重命名 / 排序。

### 日历

- 月历网格 + 农历节日；今日白底圆角 + 选中描边。
- 日期标注 CRUD：新历 / 农历、每年重复滑块、列表仅标题、详情卡「已过 / 还有 N 天」。
- 标注弹窗抽屉化，拉手下拉关闭。

### 时间

- 世界时钟多时区表盘，3 列网格；时区兜底表。

### 设置

- 语言切换（简 / 繁 / 英）；备份导出 / 导入 JSON；赞助渠道（微信 / 支付宝 / 国际）；隐私保护；关于（版本 / 介绍 / 仓库 / 检查更新）。

## 目录

```
app/src/main/java/com/yizhizuo/weather/
  App.kt              Application
  BaseActivity.kt     语言包装基类
  MainActivity.kt     四 Tab 主框架
  LangPrefs.kt        应用内语言偏好
  PrefsStore.kt       DataStore 偏好（语言 / 城市 / 定位）
  AppDb.kt            Room 数据库
  EventEntity.kt      标注事件实体
  EventDao.kt         数据访问
  EventRepository.kt  业务门面
  EventDialogManager.kt 标注列表 / 编辑弹窗
  Lunar.kt            农历换算
  CalController.kt    日历页渲染
  WeatherModels.kt    天气数据模型
  WeatherRepository.kt Open-Meteo 拉取与天气码映射
  WeatherController.kt 天气页渲染与城市切换
  CityCatalog.kt      城市目录（8 大区 46 城）
  CityGeo.kt          地理编码坐标兜底
  CityTz.kt           时区兜底表
  CityManagerDialog.kt 城市管理弹窗
  TempTrendView.kt    温度趋势视图
  ClockController.kt   世界时钟渲染
  AnalogDialView.kt   表盘视图
  BackupActivity.kt   备份导出 / 导入
  SponsorActivity.kt  赞助支持
  PolicyActivity.kt   政策页
  PrivacyCenterActivity.kt 隐私中心
  AboutActivity.kt    关于页
  SheetDrag.kt        抽屉下拉关闭手势
  CrashReport.kt      崩溃取证
```

## 仓库

github.com/jvxuan/wctime
