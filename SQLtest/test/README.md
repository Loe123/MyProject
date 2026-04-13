# 運動訓練資料查詢APP

## 專案結構
- **Android APP**: 位於 `app/` 資料夾
- **PHP 後端**: 位於 `test/` 資料夾

## 安裝步驟

### 1. 資料庫設定
1. 啟動 XAMPP 並開啟 Apache 和 MySQL
2. 在 phpMyAdmin 中執行 `test/database_setup.sql` 建立資料庫和測試資料

### 2. 後端部署
1. 將 `test/` 資料夾複製到 `xampp/htdocs/exercise_app/`
2. 確認資料庫連線設定正確 (在 `config/database.php`)
3. 測試 API：訪問 `http://localhost/exercise_app/api.php?action=get_exercise_types`

### 3. Android 應用設定
1. 在 Android Studio 中開啟專案
2. 確認網路權限已添加到 AndroidManifest.xml
3. 如果使用實體設備，需要修改 `ApiClient.java` 中的 `BASE_URL`：
   - 模擬器使用：`http://10.0.2.2/exercise_app/api.php`
   - 實體設備使用：`http://你的電腦IP/exercise_app/api.php`

## 功能說明

### 主要功能
1. **運動類型管理**：查看所有可用的運動類型
2. **訓練記錄查詢**：按運動類型、日期範圍篩選訓練記錄
3. **詳細記錄查看**：點選訓練記錄查看具體的重複次數詳情
4. **備份功能**：(預留，可擴展)

### API 端點
- `get_exercise_types`: 獲取所有運動類型
- `get_exercise_sessions`: 獲取所有訓練會話
- `get_exercise_repetitions`: 獲取特定會話的重複記錄
- `search_sessions`: 搜索訓練會話
- `get_backup_codes`: 獲取備份驗證碼
- `get_backup_data`: 獲取備份資料

## 使用說明

1. **查看所有記錄**：點選「顯示全部」按鈕
2. **篩選查詢**：
   - 選擇運動類型
   - 輸入日期範圍 (格式：YYYY-MM-DD)
   - 點選「搜尋」按鈕
3. **查看詳細**：點選任一訓練記錄卡片查看重複記錄詳情

## 資料表說明

- **exercise_types**: 運動類型 (跑步、重量訓練等)
- **exercise_sessions**: 訓練會話記錄
- **exercise_repetitions**: 單次重複記錄 
- **backup_codes**: 備份驗證碼
- **backup_data**: 備份資料存儲