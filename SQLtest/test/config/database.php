<?php
// 資料庫連線設定
class Database {
    private $host = "localhost";
    private $database_name = "exercise_app";
    private $username = "root";
    private $password = "";
    public $conn;

    // 取得資料庫連線
    public function getConnection() {
        $this->conn = null;

        try {
            $this->conn = new PDO("mysql:host=" . $this->host . ";dbname=" . $this->database_name, 
                                $this->username, $this->password);
            $this->conn->exec("set names utf8");
            $this->conn->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
        } catch(PDOException $exception) {
            echo "連線錯誤: " . $exception->getMessage();
        }

        return $this->conn;
    }
}
?>