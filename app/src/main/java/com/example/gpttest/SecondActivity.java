package com.example.gpttest;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.os.CountDownTimer;
import java.io.IOException;
import java.io.InputStream;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import com.example.gpttest.database.BackupCodeManager;
import com.example.gpttest.database.LocalDatabaseHelper;
import java.util.ArrayList;
import java.util.List;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONObject;
import org.json.JSONArray;
import java.util.concurrent.TimeUnit;

public class SecondActivity extends Activity {
    private static final String TAG = "SecondActivity";
    private android.bluetooth.BluetoothAdapter bluetoothAdapter;
    private android.bluetooth.BluetoothDevice device1, device2;
    private android.bluetooth.BluetoothSocket socket1, socket2;
    private boolean isReceiving = false;
    private boolean device1Connected = false;
    private boolean device2Connected = false;
    private Button btnStop;
    private TextView textViewCountdown;
    private TextView textViewStatus;
    private OkHttpClient httpClient;
    private LocalDatabaseHelper localDatabaseHelper;
    private static final String SERVER_URL = "http://192.168.10.181/exercise_app/api.php?action=save_training_csv";
    private String exerciseType = "pushup";
    private int exerciseTypeId = 2;
    
    // 資料收集列表 - 包含時間戳的數據對
    private List<DataPoint> device1Data = new ArrayList<>();
    private List<DataPoint> device2Data = new ArrayList<>();
    
    // 數據點類，包含時間戳和數值
    private static class DataPoint {
        public final long timestamp;
        public final String value;
        
        public DataPoint(long timestamp, String value) {
            this.timestamp = timestamp;
            this.value = value;
        }
    }

    // SPP UUID
    private static final java.util.UUID SPP_UUID = java.util.UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    
    // 静態變量來儲存已連接的socket
    private static android.bluetooth.BluetoothSocket staticSocket1;
    private static android.bluetooth.BluetoothSocket staticSocket2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        bluetoothAdapter = android.bluetooth.BluetoothAdapter.getDefaultAdapter();
        String addr1 = getIntent().getStringExtra("device1");
        String addr2 = getIntent().getStringExtra("device2");
        device1Connected = getIntent().getBooleanExtra("device1Connected", false);
        device2Connected = getIntent().getBooleanExtra("device2Connected", false);
        exerciseType = getIntent().getStringExtra("exerciseType");
        if (exerciseType == null || exerciseType.trim().isEmpty()) {
            exerciseType = "pushup";
        }
        exerciseTypeId = getIntent().getIntExtra("exerciseTypeId", inferExerciseTypeId(exerciseType));
        
        if (addr1 != null) device1 = bluetoothAdapter.getRemoteDevice(addr1);
        if (addr2 != null) device2 = bluetoothAdapter.getRemoteDevice(addr2);
        
        // 從静態變量獲取已連接的socket
        socket1 = staticSocket1;
        socket2 = staticSocket2;

        btnStop = findViewById(R.id.btnStop);
        textViewCountdown = findViewById(R.id.textViewCountdown);
        textViewStatus = findViewById(R.id.textViewStatus);
        
        // 初始化HTTP客戶端
        httpClient = new OkHttpClient.Builder()
            .connectTimeout(120, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .callTimeout(120, TimeUnit.SECONDS)
            .build();
        localDatabaseHelper = new LocalDatabaseHelper(this);

        // 設置初始按鈕狀態
        boolean bothConnected = device1Connected && device2Connected;
        btnStop.setEnabled(false);
        
        if (!bothConnected) {
            android.widget.Toast.makeText(this, "部分裝置未連接，無法開始接收數據", android.widget.Toast.LENGTH_LONG).show();
        } else {
            android.widget.Toast.makeText(this, "兩個裝置已連接，可以開始接收數據", android.widget.Toast.LENGTH_SHORT).show();
        }
        
        // 檢查是否需要自動開始
        boolean autoStart = getIntent().getBooleanExtra("autoStart", false);
        if (autoStart && bothConnected) {
            startCountdown();
        }

        
        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "停止接收藍牙資料");
                
                // 設置按鈕狀態：停止按鈕不可用
                btnStop.setEnabled(false);
                
                // 更新狀態文字
                textViewStatus.setText("正在儲存資料...");
                
                // 停止接收數據
                isReceiving = false;
                
                // 將收集的資料儲存為 CSV 到伺服器
                saveDataToCsvOnServer();
            }
        });
    }
    
    private void startDataCollection() {
        Log.d(TAG, "開始接收藍牙資料...");
        
        // 檢查權限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                android.widget.Toast.makeText(SecondActivity.this, "缺少藍牙連線權限", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
        }
        
        // 檢查socket連接狀態
        if (socket1 == null || socket2 == null) {
            android.widget.Toast.makeText(SecondActivity.this, "裝置未連接，無法開始接收", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (!socket1.isConnected() || !socket2.isConnected()) {
            android.widget.Toast.makeText(SecondActivity.this, "部分裝置已斷線，無法開始接收", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        
        // 設置按鈕狀態：停止按鈕可用
        btnStop.setEnabled(true);
        
        // 清空之前的資料並記錄同步開始時間
        synchronized (this) {
            device1Data.clear();
            device2Data.clear();
        }
        Log.d(TAG, "開始收集資料，同步時間戳: " + System.currentTimeMillis());
        
        isReceiving = true;
        
        // 更新狀態文字
        textViewStatus.setText("正在接收數據中...");
        
        // 直接開始接收數據（不需要連接）
        startDataReceiving();
    }
    
    private void startCountdown() {
        // 顯示倒數計時文字
        textViewCountdown.setVisibility(android.view.View.VISIBLE);
        textViewStatus.setText("準備開始訓練...");
        btnStop.setEnabled(false);
        
        new CountDownTimer(5000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long secondsRemaining = millisUntilFinished / 1000;
                textViewCountdown.setText(String.valueOf(secondsRemaining));
            }
            
            @Override
            public void onFinish() {
                textViewCountdown.setText("開始!");
                
                // 延遲一下讓用戶看到"開始!"，然後隱藏倒數計時並開始收集數據
                new android.os.Handler().postDelayed(() -> {
                    textViewCountdown.setVisibility(android.view.View.GONE);
                    startDataCollection();
                }, 500);
            }
        }.start();
    }
    
    // 提供静態方法給MainActivity設置socket
    public static void setConnectedSockets(android.bluetooth.BluetoothSocket s1, android.bluetooth.BluetoothSocket s2) {
        staticSocket1 = s1;
        staticSocket2 = s2;
    }
    
    private void startDataReceiving() {
        Log.d(TAG, "開始清空緩衝區後接收數據");
        
        // 先清空兩個裝置的緩衝區
        clearBuffer(socket1, "裝置1");
        clearBuffer(socket2, "裝置2");
        
        // 等待確保清空完成
        new Thread(() -> {
            try {
                Thread.sleep(1000);
                Log.d(TAG, "緩衝區清空完成，同步開始接收");
                
                startReceiving(socket1, "裝置1");
                startReceiving(socket2, "裝置2");
                
                runOnUiThread(() -> {
                    android.widget.Toast.makeText(SecondActivity.this, "開始接收數據", android.widget.Toast.LENGTH_SHORT).show();
                });
                
            } catch (InterruptedException e) {
                Log.e(TAG, "緩衝區清空等待中斷: " + e.getMessage());
            }
        }).start();
    }

    private void clearBuffer(android.bluetooth.BluetoothSocket socket, String deviceName) {
        try {
            InputStream inputStream = socket.getInputStream();
            Log.d(TAG, deviceName + " 開始清空緩衝區");
            
            // 清空現有緩衝區
            int count = 0;
            while (inputStream.available() > 0) {
                inputStream.read();
                count++;
            }
            Log.d(TAG, deviceName + " 清空了 " + count + " 個字元");
            
        } catch (IOException e) {
            Log.e(TAG, deviceName + " 清空緩衝區失敗: " + e.getMessage());
        }
    }

    private void startReceiving(android.bluetooth.BluetoothSocket socket, String deviceName) {
        new Thread(() -> {
            try {
                InputStream inputStream = socket.getInputStream();
                StringBuilder lineBuffer = new StringBuilder();
                
                Log.d(TAG, deviceName + " 開始接收資料");
                
                while (isReceiving && socket.isConnected()) {
                    try {
                        int data = inputStream.read(); // 一次讀一個字元
                        if (data != -1) {
                            char ch = (char) data;
                            
                            if (ch == '\n' || ch == '\r') {
                                // 遇到換行，處理完整的一行
                                String line = lineBuffer.toString().trim();
                                if (!line.isEmpty()) {
                                    Log.d(TAG, deviceName + " 收到資料: " + line);
                                    
                                    // 收集資料到對應的陣列，並記錄時間戳
                                    long currentTime = System.currentTimeMillis();
                                    DataPoint dataPoint = new DataPoint(currentTime, line);
                                    
                                    synchronized (SecondActivity.this) {
                                        if (deviceName.equals("裝置1")) {
                                            device1Data.add(dataPoint);
                                        } else if (deviceName.equals("裝置2")) {
                                            device2Data.add(dataPoint);
                                        }
                                    }
                                }
                                lineBuffer.setLength(0); // 清空緩衝區
                            } else {
                                lineBuffer.append(ch);
                            }
                        }
                    } catch (IOException e) {
                        if (isReceiving) {
                            Log.e(TAG, deviceName + " 讀取中斷: " + e.getMessage());
                        }
                        break;
                    }
                }
                Log.d(TAG, deviceName + " 停止接收資料");
            } catch (IOException e) {
                Log.e(TAG, deviceName + " 讀取資料失敗: " + e.getMessage());
            }
        }).start();
    }

    // 注意：現在不在SecondActivity中斷開藍牙連接
    // 連接由MainActivity管理，SecondActivity只負責數據接收
    // private void disconnectDevices() 方法已移除

    private void saveDataToCsvOnServer() {
        new Thread(() -> {
            try {
                // 同步配對兩個設備的數據
                List<String> syncedDevice1Data = new ArrayList<>();
                List<String> syncedDevice2Data = new ArrayList<>();
                
                synchronizeDeviceData(syncedDevice1Data, syncedDevice2Data);
                
                // 確保兩個設備的數據筆數相同
                int minSize = Math.min(syncedDevice1Data.size(), syncedDevice2Data.size());
                Log.d(TAG, "同步後數據筆數 - 設備1: " + syncedDevice1Data.size() + ", 設備2: " + syncedDevice2Data.size() + ", 最終使用: " + minSize);
                
                // 截取相同筆數的數據
                if (syncedDevice1Data.size() > minSize) {
                    syncedDevice1Data = syncedDevice1Data.subList(0, minSize);
                }
                if (syncedDevice2Data.size() > minSize) {
                    syncedDevice2Data = syncedDevice2Data.subList(0, minSize);
                }

                JSONObject payload = new JSONObject();
                payload.put("exercise_type", exerciseType);
                payload.put("exercise_type_id", exerciseTypeId);
                payload.put("created_at", System.currentTimeMillis());
                payload.put("backup_code", BackupCodeManager.getOrCreateBackupCode(SecondActivity.this));
                payload.put("device1_name", device1 != null ? device1.getName() : "ESP32_MPU6050前臂");
                payload.put("device2_name", device2 != null ? device2.getName() : "ESP32_MPU6050上臂");

                JSONArray rows = new JSONArray();
                for (int i = 0; i < minSize; i++) {
                    JSONObject row = new JSONObject();
                    row.put("rep_number", i + 1);
                    row.put("device1_value", syncedDevice1Data.get(i));
                    row.put("device2_value", syncedDevice2Data.get(i));
                    rows.put(row);
                }
                payload.put("rows", rows);

                JSONObject serverResult = uploadCsvPayload(payload);
                final String csvFileDevice1 = serverResult.optString("csv_file_device1", "device1_unknown.csv");
                final String csvFileDevice2 = serverResult.optString("csv_file_device2", "device2_unknown.csv");
                String assessment = serverResult.optString("assessment", "");
                float speed = (float) serverResult.optDouble("speed", 0.0);
                JSONArray batchResults = serverResult.optJSONArray("batch_results");

                // 同步模型每一下結果到手機本機，供 btnDatabase 立即查詢
                if (batchResults != null && batchResults.length() > 0) {
                    localDatabaseHelper.saveInferenceBatchRecord(exerciseTypeId, exerciseType, batchResults);
                } else {
                    // 舊版回傳格式 fallback
                    localDatabaseHelper.saveInferenceRecord(exerciseTypeId, exerciseType, assessment, speed);
                }
                
                // 顯示總結
                final int finalDevice1Size = syncedDevice1Data.size();
                final int finalDevice2Size = syncedDevice2Data.size();
                
                runOnUiThread(() -> {
                    android.widget.Toast.makeText(SecondActivity.this, 
                        "CSV 已儲存\n前臂: " + csvFileDevice1 + "\n上臂: " + csvFileDevice2 +
                        "\n(前臂: " + finalDevice1Size + " 筆, 上臂: " + finalDevice2Size + " 筆)", 
                        android.widget.Toast.LENGTH_LONG).show();
                    
                    // 延遲一下讓用戶看到提示消息，然後跳轉到 StartActivity
                    new android.os.Handler().postDelayed(() -> {
                        Intent intent = new Intent(SecondActivity.this, StartActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish(); // 結束當前Activity
                    }, 2000); // 2秒後跳轉
                });
                
            } catch (Exception e) {
                Log.e(TAG, "儲存資料時發生錯誤: " + e.getMessage());
                runOnUiThread(() -> {
                    android.widget.Toast.makeText(SecondActivity.this, 
                        "CSV 儲存失敗: " + e.getMessage(), 
                        android.widget.Toast.LENGTH_SHORT).show();
                    
                    // 即使失敗也跳轉回 StartActivity
                    new android.os.Handler().postDelayed(() -> {
                        Intent intent = new Intent(SecondActivity.this, StartActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    }, 2000);
                });
            }
        }).start();
    }

    private JSONObject uploadCsvPayload(JSONObject payload) throws Exception {
        RequestBody body = RequestBody.create(
            payload.toString(),
            MediaType.parse("application/json; charset=utf-8")
        );

        Request request = new Request.Builder()
            .url(SERVER_URL)
            .post(body)
            .build();

        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                throw new IOException("HTTP " + response.code() + " " + response.message());
            }

            JSONObject result = new JSONObject(responseBody);
            if (!result.optBoolean("success", false)) {
                throw new IllegalStateException(result.optString("message", "伺服器未回傳成功"));
            }
            return result;
        }
    }

    private int inferExerciseTypeId(String type) {
        if (type == null) {
            return 2;
        }
        if ("shoulder".equalsIgnoreCase(type) || "shouder".equalsIgnoreCase(type)) {
            return 1;
        }
        if ("biceps".equalsIgnoreCase(type) || "bicep".equalsIgnoreCase(type)) {
            return 2;
        }
        return 2;
    }
    
    /**
     * 同步兩個設備的數據，確保時序對應和相同筆數
     */
    private void synchronizeDeviceData(List<String> syncedDevice1Data, List<String> syncedDevice2Data) {
        Log.d(TAG, "開始同步設備數據...");
        Log.d(TAG, "原始數據 - 設備1: " + device1Data.size() + " 筆, 設備2: " + device2Data.size() + " 筆");
        
        // 如果其中一個設備沒有數據，直接返回
        if (device1Data.isEmpty() || device2Data.isEmpty()) {
            Log.w(TAG, "其中一個設備沒有數據，無法同步");
            return;
        }
        
        // 獲取時間範圍
        long device1StartTime = device1Data.get(0).timestamp;
        long device1EndTime = device1Data.get(device1Data.size() - 1).timestamp;
        long device2StartTime = device2Data.get(0).timestamp;
        long device2EndTime = device2Data.get(device2Data.size() - 1).timestamp;
        
        // 找到重疊的時間範圍
        long syncStartTime = Math.max(device1StartTime, device2StartTime);
        long syncEndTime = Math.min(device1EndTime, device2EndTime);
        
        Log.d(TAG, "同步時間範圍: " + syncStartTime + " - " + syncEndTime + " (持續: " + (syncEndTime - syncStartTime) + "ms)");
        
        // 提取同步時間範圍內的數據
        List<DataPoint> syncedDevice1Points = new ArrayList<>();
        List<DataPoint> syncedDevice2Points = new ArrayList<>();
        
        for (DataPoint point : device1Data) {
            if (point.timestamp >= syncStartTime && point.timestamp <= syncEndTime) {
                syncedDevice1Points.add(point);
            }
        }
        
        for (DataPoint point : device2Data) {
            if (point.timestamp >= syncStartTime && point.timestamp <= syncEndTime) {
                syncedDevice2Points.add(point);
            }
        }
        
        Log.d(TAG, "時間範圍過濾後 - 設備1: " + syncedDevice1Points.size() + " 筆, 設備2: " + syncedDevice2Points.size() + " 筆");
        
        // 使用時間配對方法進行精確同步
        pairDataByTime(syncedDevice1Points, syncedDevice2Points, syncedDevice1Data, syncedDevice2Data);
        
        Log.d(TAG, "最終同步結果 - 設備1: " + syncedDevice1Data.size() + " 筆, 設備2: " + syncedDevice2Data.size() + " 筆");
    }
    
    /**
     * 基於時間戳進行數據配對
     */
    private void pairDataByTime(List<DataPoint> device1Points, List<DataPoint> device2Points, 
                               List<String> syncedDevice1Data, List<String> syncedDevice2Data) {
        
        int i = 0, j = 0;
        final long TIME_TOLERANCE = 100; // 100ms 容忍度
        
        while (i < device1Points.size() && j < device2Points.size()) {
            DataPoint point1 = device1Points.get(i);
            DataPoint point2 = device2Points.get(j);
            
            long timeDiff = Math.abs(point1.timestamp - point2.timestamp);
            
            if (timeDiff <= TIME_TOLERANCE) {
                // 時間戳相近，配對成功
                syncedDevice1Data.add(point1.value);
                syncedDevice2Data.add(point2.value);
                i++;
                j++;
            } else if (point1.timestamp < point2.timestamp) {
                // 設備1的時間戳較早，跳過
                i++;
            } else {
                // 設備2的時間戳較早，跳過
                j++;
            }
        }
        
        Log.d(TAG, "時間配對完成，配對成功: " + syncedDevice1Data.size() + " 對數據點");
    }
}
