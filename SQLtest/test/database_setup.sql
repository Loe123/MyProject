-- 創建資料庫
CREATE DATABASE IF NOT EXISTS exercise_app CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE exercise_app;

-- 1. 運動類型表
CREATE TABLE exercise_types (
    id INT PRIMARY KEY AUTO_INCREMENT,      
    name VARCHAR(50) NOT NULL,              
    description VARCHAR(255)                
);

-- 2. 運動訓練紀錄表
CREATE TABLE exercise_sessions (
    id INT PRIMARY KEY AUTO_INCREMENT,      
    exercise_type_id INT NOT NULL,          
    date DATETIME NOT NULL,                 
    note VARCHAR(255),                      

    FOREIGN KEY (exercise_type_id)
    REFERENCES exercise_types(id)
);

-- 3. 單一下紀錄表
CREATE TABLE exercise_repetitions (
    repetitions_id INT PRIMARY KEY AUTO_INCREMENT,  
    
    session_id INT NOT NULL,               
    rep_number INT NOT NULL,                
    assessment VARCHAR(50),                 
    speed FLOAT,                            

    FOREIGN KEY (session_id)
    REFERENCES exercise_sessions(id)
);

-- 4. 備份驗證碼表
CREATE TABLE backup_codes (

    id INT PRIMARY KEY AUTO_INCREMENT,

    backup_code VARCHAR(20) UNIQUE NOT NULL,

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    last_backup_time DATETIME,

    description VARCHAR(255)

);

-- 5. 備份資料表
CREATE TABLE backup_data (

    -- 備份資料ID (主鍵)
    id INT PRIMARY KEY AUTO_INCREMENT,

    -- 對應的備份驗證碼
    backup_code VARCHAR(20) NOT NULL,

    -- 資料類型，例如：exercise_sessions / exercise_repetitions
    data_type VARCHAR(50) NOT NULL,

    -- 資料內容，JSON 格式
    data_json JSON NOT NULL,

    -- 備份建立時間
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- 外鍵：連接 backup_codes 表
    FOREIGN KEY (backup_code)
    REFERENCES backup_codes(backup_code)
);

-- 插入一些測試資料

-- 插入運動類型
INSERT INTO exercise_types (name, description) VALUES 
('跑步', '有氧運動，適合心肺功能訓練'),
('重量訓練', '肌力訓練，增強肌肉力量'),
('瑜伽', '柔軟度與平衡訓練'),
('游泳', '全身性有氧運動'),
('騎腳踏車', '下肢有氧運動');

-- 插入運動訓練紀錄
INSERT INTO exercise_sessions (exercise_type_id, date, note) VALUES 
(1, '2024-01-15 08:00:00', '晨跑30分鐘'),
(2, '2024-01-15 19:00:00', '胸部和三頭肌訓練'),
(1, '2024-01-16 07:30:00', '間歇跑訓練'),
(3, '2024-01-16 20:00:00', '放鬆瑜伽'),
(2, '2024-01-17 18:30:00', '背部和二頭肌訓練');

-- 插入重複紀錄
INSERT INTO exercise_repetitions (session_id, rep_number, assessment, speed) VALUES 
(2, 1, '良好', 1.2),
(2, 2, '優秀', 1.1),
(2, 3, '普通', 1.3),
(5, 1, '優秀', 1.0),
(5, 2, '良好', 1.2),
(5, 3, '優秀', 0.9);

-- 插入備份驗證碼
INSERT INTO backup_codes (backup_code, description) VALUES 
('ABC123', '2024年1月份運動資料備份'),
('XYZ789', '重量訓練專用備份');