package com.example.gpttest;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_ENABLE_BT = 1;
    private static final int REQUEST_PERMISSION_BT = 1001;
    private android.bluetooth.BluetoothAdapter bluetoothAdapter;
    private android.bluetooth.BluetoothDevice device1, device2;
    private android.bluetooth.BluetoothSocket socket1, socket2;
    private boolean device1Connected = false;
    private boolean device2Connected = false;
    private List<android.bluetooth.BluetoothDevice> pairedDevicesList = new ArrayList<>();
    private android.widget.ArrayAdapter<String> deviceAdapter;
    private android.widget.ListView listViewDevices;
    
    // 運動類型變數
    private String exerciseType = "pushup"; // 預設為伏地挺身
    private int exerciseTypeId = 2; // 預設對應 biceps
    
    // SPP UUID
    private static final java.util.UUID SPP_UUID = java.util.UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 獲取運動類型參數
        android.content.Intent receivedIntent = getIntent();
        if (receivedIntent != null && receivedIntent.hasExtra("exerciseType")) {
            exerciseType = receivedIntent.getStringExtra("exerciseType");
            if (exerciseType == null || exerciseType.isEmpty()) {
                exerciseType = "pushup"; // 預設值
            }
        }
        if (receivedIntent != null) {
            exerciseTypeId = receivedIntent.getIntExtra("exerciseTypeId", inferExerciseTypeId(exerciseType));
        }

        bluetoothAdapter = android.bluetooth.BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter == null) {
            android.widget.Toast.makeText(this, "不支援藍牙", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        if (!bluetoothAdapter.isEnabled()) {
            android.content.Intent enableBtIntent = new android.content.Intent(android.bluetooth.BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
        }

        listViewDevices = findViewById(R.id.listViewDevices);
        deviceAdapter = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        listViewDevices.setAdapter(deviceAdapter);

        // 權限檢查
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT}, REQUEST_PERMISSION_BT);
                return;
            }
        }
        showPairedDevices();

        listViewDevices.setOnItemClickListener((parent, view, position, id) -> {
            android.bluetooth.BluetoothDevice selected = pairedDevicesList.get(position);
            
            // 檢查是否為已連接的設備1
            if (device1 != null && selected.getAddress().equals(device1.getAddress())) {
                if (device1Connected) {
                    // 斷開設備1連接
                    disconnectDevice(1);
                    android.widget.Toast.makeText(this, "設備1已斷開連接", android.widget.Toast.LENGTH_SHORT).show();
                } else {
                    android.widget.Toast.makeText(this, "設備1正在連接中，請稍候", android.widget.Toast.LENGTH_SHORT).show();
                }
                return;
            }
            
            // 檢查是否為已連接的設備2
            if (device2 != null && selected.getAddress().equals(device2.getAddress())) {
                if (device2Connected) {
                    // 斷開設備2連接
                    disconnectDevice(2);
                    android.widget.Toast.makeText(this, "設備2已斷開連接", android.widget.Toast.LENGTH_SHORT).show();
                } else {
                    android.widget.Toast.makeText(this, "設備2正在連接中，請稍候", android.widget.Toast.LENGTH_SHORT).show();
                }
                return;
            }
            
            // 如果不是已連接的設備，則進行新連接
            if (device1 == null) {
                device1 = selected;
                android.widget.Toast.makeText(this, "正在連接裝置1: " + getDeviceDisplay(selected), android.widget.Toast.LENGTH_SHORT).show();
                connectDevice(selected, 1);
            } else if (device2 == null && !selected.getAddress().equals(device1.getAddress())) {
                device2 = selected;
                android.widget.Toast.makeText(this, "正在連接裝置2: " + getDeviceDisplay(selected), android.widget.Toast.LENGTH_SHORT).show();
                connectDevice(selected, 2);
            } else {
                android.widget.Toast.makeText(this, "已有兩個設備，請先斷開其中一個", android.widget.Toast.LENGTH_SHORT).show();
            }
            updateDeviceListDisplay();
        });

        findViewById(R.id.btnNext).setOnClickListener(v -> {
            if (!device1Connected || !device2Connected) {
                android.widget.Toast.makeText(this, "請等待兩個裝置都連接成功", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            
            // 跳轉到訓練說明頁面
            android.content.Intent intent = new android.content.Intent(this, TrainingInstructionActivity.class);
            if (device1 != null) {
                intent.putExtra("device1", device1.getAddress());
                intent.putExtra("device1Connected", device1Connected);
            }
            if (device2 != null) {
                intent.putExtra("device2", device2.getAddress());
                intent.putExtra("device2Connected", device2Connected);
            }
            
            // 添加運動類型參數
            intent.putExtra("exerciseType", exerciseType);
            intent.putExtra("exerciseTypeId", exerciseTypeId);
            
            // 傳遞socket到TrainingInstructionActivity（通過靜態方法保持）
            SecondActivity.setConnectedSockets(socket1, socket2);
            
            startActivity(intent);
        });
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

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION_BT) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showPairedDevices();
            } else {
                android.widget.Toast.makeText(this, "需要藍牙權限才能顯示裝置", android.widget.Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showPairedDevices() {
        pairedDevicesList.clear();
        deviceAdapter.clear();
        java.util.Set<android.bluetooth.BluetoothDevice> paired = bluetoothAdapter.getBondedDevices();
        if (paired != null) {
            pairedDevicesList.addAll(paired);
            for (android.bluetooth.BluetoothDevice d : pairedDevicesList) {
                String display = getDeviceDisplay(d);
                if (device1 != null && d.getAddress().equals(device1.getAddress())) {
                    display += device1Connected ? "  [設備1-已連接] (點擊斷開)" : "  [設備1-連接中]";
                } else if (device2 != null && d.getAddress().equals(device2.getAddress())) {
                    display += device2Connected ? "  [設備2-已連接] (點擊斷開)" : "  [設備2-連接中]";
                }
                deviceAdapter.add(display);
            }
        }
        deviceAdapter.notifyDataSetChanged();
    }

    private void updateDeviceListDisplay() {
        showPairedDevices(); // 直接調用showPairedDevices來更新顯示
    }

    private String getDeviceDisplay(android.bluetooth.BluetoothDevice d) {
        return (d.getName() != null ? d.getName() : "未知裝置") + "\n" + d.getAddress();
    }
    
    private void connectDevice(android.bluetooth.BluetoothDevice device, int deviceNumber) {
        new Thread(() -> {
            try {
                android.bluetooth.BluetoothSocket socket = device.createRfcommSocketToServiceRecord(SPP_UUID);
                socket.connect();
                
                if (deviceNumber == 1) {
                    socket1 = socket;
                    device1Connected = true;
                    runOnUiThread(() -> {
                        android.widget.Toast.makeText(this, "裝置1連接成功", android.widget.Toast.LENGTH_SHORT).show();
                        updateDeviceListDisplay();
                    });
                } else {
                    socket2 = socket;
                    device2Connected = true;
                    runOnUiThread(() -> {
                        android.widget.Toast.makeText(this, "裝置2連接成功", android.widget.Toast.LENGTH_SHORT).show();
                        updateDeviceListDisplay();
                    });
                }
                
                android.util.Log.d("MainActivity", "裝置" + deviceNumber + "連接成功: " + device.getName());
                
            } catch (java.io.IOException e) {
                android.util.Log.e("MainActivity", "裝置" + deviceNumber + "連接失敗: " + e.getMessage());
                runOnUiThread(() -> {
                    android.widget.Toast.makeText(this, "裝置" + deviceNumber + "連接失敗: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }
    
    private void disconnectDevice(int deviceNumber) {
        new Thread(() -> {
            try {
                if (deviceNumber == 1 && socket1 != null) {
                    socket1.close();
                    socket1 = null;
                    device1 = null;
                    device1Connected = false;
                    runOnUiThread(() -> {
                        updateDeviceListDisplay();
                        android.util.Log.d("MainActivity", "設備1斷開連接成功");
                    });
                } else if (deviceNumber == 2 && socket2 != null) {
                    socket2.close();
                    socket2 = null;
                    device2 = null;
                    device2Connected = false;
                    runOnUiThread(() -> {
                        updateDeviceListDisplay();
                        android.util.Log.d("MainActivity", "設備2斷開連接成功");
                    });
                }
            } catch (java.io.IOException e) {
                android.util.Log.e("MainActivity", "設備" + deviceNumber + "斷開連接失敗: " + e.getMessage());
                runOnUiThread(() -> {
                    android.widget.Toast.makeText(this, "設備" + deviceNumber + "斷開連接失敗", android.widget.Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 關閉藍牙連接
        try {
            if (socket1 != null) socket1.close();
            if (socket2 != null) socket2.close();
        } catch (java.io.IOException e) {
            android.util.Log.e("MainActivity", "關閉socket失敗: " + e.getMessage());
        }
    }
}


