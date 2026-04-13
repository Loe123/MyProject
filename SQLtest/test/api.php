<?php
// 允許跨域請求
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Headers: access");
header("Access-Control-Allow-Methods: GET,POST");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

include_once 'config/database.php';

// 建立資料庫連線
$database = new Database();
$db = $database->getConnection();

// 檢查連線狀態
if (!$db) {
    echo json_encode(array("success" => false, "message" => "資料庫連線失敗"));
    exit;
}

// 接收請求
$action = isset($_GET['action']) ? $_GET['action'] : (isset($_POST['action']) ? $_POST['action'] : '');
$method = $_SERVER['REQUEST_METHOD'];

try {
    switch ($action) {
        case 'get_exercise_types':
            getExerciseTypes($db);
            break;
        
        case 'get_exercise_sessions':
            getExerciseSessions($db);
            break;
            
        case 'get_exercise_repetitions':
            $session_id = isset($_GET['session_id']) ? $_GET['session_id'] : null;
            getExerciseRepetitions($db, $session_id);
            break;
            
        case 'search_sessions':
            $exercise_type_id = isset($_GET['exercise_type_id']) ? $_GET['exercise_type_id'] : null;
            $date_from = isset($_GET['date_from']) ? $_GET['date_from'] : null;
            $date_to = isset($_GET['date_to']) ? $_GET['date_to'] : null;
            searchSessions($db, $exercise_type_id, $date_from, $date_to);
            break;
            
        case 'get_backup_codes':
            getBackupCodes($db);
            break;
            
        case 'get_backup_data':
            $backup_code = isset($_GET['backup_code']) ? $_GET['backup_code'] : null;
            getBackupData($db, $backup_code);
            break;
            
        default:
            echo json_encode(array("success" => false, "message" => "未知的操作"));
    }
    
} catch (Exception $e) {
    echo json_encode(array("success" => false, "message" => "發生錯誤: " . $e->getMessage()));
}

// 查詢所有運動類型
function getExerciseTypes($db) {
    $query = "SELECT * FROM exercise_types ORDER BY name";
    $stmt = $db->prepare($query);
    $stmt->execute();
    
    $exercise_types = array();
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        $exercise_types[] = $row;
    }
    
    echo json_encode(array("success" => true, "data" => $exercise_types));
}

// 查詢所有運動訓練紀錄
function getExerciseSessions($db) {
    $query = "SELECT es.*, et.name as exercise_name, et.description as exercise_description 
              FROM exercise_sessions es 
              JOIN exercise_types et ON es.exercise_type_id = et.id 
              ORDER BY es.date DESC";
    $stmt = $db->prepare($query);
    $stmt->execute();
    
    $sessions = array();
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        $sessions[] = $row;
    }
    
    echo json_encode(array("success" => true, "data" => $sessions));
}

// 查詢特定訓練的重複紀錄
function getExerciseRepetitions($db, $session_id) {
    if (!$session_id) {
        echo json_encode(array("success" => false, "message" => "缺少session_id參數"));
        return;
    }
    
    $query = "SELECT * FROM exercise_repetitions 
              WHERE session_id = ? 
              ORDER BY rep_number";
    $stmt = $db->prepare($query);
    $stmt->bindParam(1, $session_id);
    $stmt->execute();
    
    $repetitions = array();
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        $repetitions[] = $row;
    }
    
    echo json_encode(array("success" => true, "data" => $repetitions));
}

// 搜尋訓練紀錄
function searchSessions($db, $exercise_type_id, $date_from, $date_to) {
    $where_conditions = array();
    $params = array();
    
    if ($exercise_type_id) {
        $where_conditions[] = "es.exercise_type_id = ?";
        $params[] = $exercise_type_id;
    }
    
    if ($date_from) {
        $where_conditions[] = "DATE(es.date) >= ?";
        $params[] = $date_from;
    }
    
    if ($date_to) {
        $where_conditions[] = "DATE(es.date) <= ?";
        $params[] = $date_to;
    }
    
    $query = "SELECT es.*, et.name as exercise_name, et.description as exercise_description 
              FROM exercise_sessions es 
              JOIN exercise_types et ON es.exercise_type_id = et.id";
    
    if (!empty($where_conditions)) {
        $query .= " WHERE " . implode(" AND ", $where_conditions);
    }
    
    $query .= " ORDER BY es.date DESC";
    
    $stmt = $db->prepare($query);
    
    for ($i = 0; $i < count($params); $i++) {
        $stmt->bindParam($i + 1, $params[$i]);
    }
    
    $stmt->execute();
    
    $sessions = array();
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        $sessions[] = $row;
    }
    
    echo json_encode(array("success" => true, "data" => $sessions));
}

// 查詢備份驗證碼
function getBackupCodes($db) {
    $query = "SELECT * FROM backup_codes ORDER BY created_at DESC";
    $stmt = $db->prepare($query);
    $stmt->execute();
    
    $backup_codes = array();
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        $backup_codes[] = $row;
    }
    
    echo json_encode(array("success" => true, "data" => $backup_codes));
}

// 查詢備份資料
function getBackupData($db, $backup_code) {
    if (!$backup_code) {
        echo json_encode(array("success" => false, "message" => "缺少backup_code參數"));
        return;
    }
    
    $code_query = "SELECT backup_code, created_at FROM backup_codes WHERE backup_code = ?";
    $code_stmt = $db->prepare($code_query);
    $code_stmt->bindParam(1, $backup_code);
    $code_stmt->execute();
    $code_info = $code_stmt->fetch(PDO::FETCH_ASSOC);

    if (!$code_info) {
        echo json_encode(array("success" => false, "message" => "找不到此備份驗證碼"));
        return;
    }

    $sessions_query = "SELECT es.*, et.name as exercise_name, et.description as exercise_description
                       FROM exercise_sessions es
                       JOIN exercise_types et ON es.exercise_type_id = et.id
                       WHERE es.backup_code = ?
                       ORDER BY es.date DESC";
    $sessions_stmt = $db->prepare($sessions_query);
    $sessions_stmt->bindParam(1, $backup_code);
    $sessions_stmt->execute();

    $sessions = array();
    while ($session = $sessions_stmt->fetch(PDO::FETCH_ASSOC)) {
        $rep_query = "SELECT id, session_id, rep_number, assessment, speed
                      FROM exercise_repetitions
                      WHERE session_id = ?
                      ORDER BY rep_number";
        $rep_stmt = $db->prepare($rep_query);
        $rep_stmt->bindParam(1, $session['id']);
        $rep_stmt->execute();

        $repetitions = array();
        while ($rep = $rep_stmt->fetch(PDO::FETCH_ASSOC)) {
            $repetitions[] = $rep;
        }

        $session['repetitions'] = $repetitions;
        $sessions[] = $session;
    }

    echo json_encode(array(
        "success" => true,
        "backup_code" => $code_info,
        "data" => $sessions
    ));
}

?>