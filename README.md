# **WCtime —**<br>**Weather · Calendar · World Clock / 天氣・日曆・世界時鐘**

WCtime is a lightweight everyday tool: live weather with hourly and 15-day forecasts, a lunar calendar with personal notes, and multi-timezone clocks — all in one bottom-nav app.<br>
WCtime 是一款輕量日常工具：實時天氣、24 小時與 15 天預報，搭配農曆日曆與個人標註、多時區世界時鐘，四個底部導航一應俱全。

Data stays on the device by default and works offline for saved content, with Simplified Chinese, Traditional Chinese and English built in.<br>
資料預設保存在本機，已保存內容可離線查看，內建簡體中文、繁體中文與英文。

## Features / 功能

**Weather** — current condition, high/low temperature, 24-hour and 15-day forecasts; swipe the live card to switch cities; manage cities across 8 regions and 46 cities.<br>
**天氣** — 實況、高低溫、24 小時與 15 天預報；實況卡左右滑動切換城市；城市管理涵蓋 8 大地區 46 城。

**Calendar** — month grid with lunar festivals, today and selected states; add/edit/delete notes in solar or lunar calendar with optional yearly repeat; see how many days have passed or remain.<br>
**日曆** — 月曆網格與農曆節日、今日與選中態；支援新曆／農曆與每年重複的標註增刪改，並顯示已過／還有幾天。

**World clock** — analog dials for multiple time zones in a compact grid, with a timezone fallback table.<br>
**世界時鐘** — 多時區指針錶盤緊湊網格展示，內建時區兜底表。

**Settings** — in-app language switch, JSON backup export/import, sponsor channels, privacy center, about and update check.<br>
**設置** — 應用內語言切換、JSON 備份匯出／匯入、贊助渠道、隱私中心、關於與檢查更新。

**Local-first** — no account required; cities, events and preferences are stored locally via Room and DataStore.<br>
**本地優先** — 無需註冊；城市、標註與偏好均通過 Room 與 DataStore 存於本機。

## Android app / 原生應用

Native Kotlin + View implementation (not a WebView shell).<br>
Kotlin + View 原生實現，非 WebView 套殼。

- Package / 包名：`com.yizhizuo.weather`
- minSdk 21 (Android 5.0) / targetSdk 34 / compileSdk 34
- Kotlin 1.8.22, Gradle 7.6.4, AGP 7.4.2, JDK 11
- Room 2.6.1 + DataStore 1.0.0 + Coroutines/Flow

### Version constraints / 版本約束

AGP 7.4.2 is pinned because the local toolchain is JDK 11 (AGP 8 requires JDK 17), and Kotlin 1.9.x dexing fails under the D8 shipped with AGP 7.4.<br>
受本機 JDK 11 限制固定 AGP 7.4.2（AGP 8 需 JDK 17）；Kotlin 1.9.x 在 AGP 7.4 自帶 D8 下 dexing 失敗，故固定 1.8.22。

### Build / 構建

```bash
# Write sdk.dir into local.properties (this machine: /home/user/android-sdk)
# 將 sdk.dir 寫入 local.properties（本機：/home/user/android-sdk）
./gradlew :app:assembleDebug
```

APK output / 產物：`app/build/outputs/apk/debug/app-debug.apk`.

## Repository structure / 倉庫結構

```
app/src/main/java/com/yizhizuo/weather/
  MainActivity.kt        # Four-tab host / 四 Tab 主框架
  WeatherController.kt   # Weather page & city swipe / 天氣頁與城市切換
  WeatherRepository.kt   # Open-Meteo fetch & weather codes / 天氣拉取與碼表
  CityCatalog.kt         # 8 regions, 46 cities / 8 區 46 城目錄
  CityGeo.kt / CityTz.kt # Coordinate & timezone fallback / 坐標與時區兜底
  CityManagerDialog.kt   # City manager sheet / 城市管理彈窗
  CalController.kt       # Calendar rendering / 日曆渲染
  Lunar.kt               # Lunar conversion / 農曆換算
  EventDialogManager.kt  # Event list & editor sheets / 標註列表與編輯彈窗
  EventEntity.kt / EventDao.kt / EventRepository.kt  # Room events / 標註存儲
  ClockController.kt     # World clock rendering / 世界時鐘渲染
  AnalogDialView.kt      # Analog dial view / 指針錶盤
  BackupActivity.kt      # JSON export/import / 備份匯出匯入
  SponsorActivity.kt     # Sponsor channels / 贊助渠道
  PrivacyCenterActivity.kt / PolicyActivity.kt       # Privacy / 隱私政策
  AboutActivity.kt       # About & update check / 關於與更新
  PrefsStore.kt / LangPrefs.kt  # DataStore & language / 偏好與語言
  SheetDrag.kt           # Bottom-sheet drag-to-dismiss / 抽屜下拉關閉
```

## Privacy & network / 隱私與網絡

Cities, calendar events and settings stay on the device; there is no account and no automatic cloud sync — export a JSON backup before switching devices.<br>
城市、日曆標註與設置均存於本機，無帳號、無自動雲同步；更換設備前請先匯出 JSON 備份。

Weather data is requested from the public Open-Meteo API using the selected city coordinates. Sponsor links are opened only on tap.<br>
天氣數據僅按所選城市坐標向公開的 Open-Meteo 接口請求；贊助外鏈僅在手動點擊時打開。

## Sponsor / 贊助

If WCtime helps you out, a coffee is appreciated ☕.<br>
如果 WCtime 對你有幫助，歡迎請杯咖啡。

- PayPal: [paypal.me/jvxuan](https://paypal.me/jvxuan)
- Ko-fi: [ko-fi.com/jvxuan](https://ko-fi.com/jvxuan)

## License / 授權

Source is published for reference and personal use. Third-party weather data is provided by [Open-Meteo](https://open-meteo.com/).<br>
源碼僅供參考與個人使用；天氣數據由 [Open-Meteo](https://open-meteo.com/) 提供。
