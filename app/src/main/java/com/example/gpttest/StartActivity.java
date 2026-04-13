package com.example.gpttest;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gpttest.database.BackupCodeManager;
import com.example.gpttest.database.DatabaseHelper;
import com.example.gpttest.database.LocalDatabaseHelper;

import org.json.JSONObject;

public class StartActivity extends AppCompatActivity {
    private DatabaseHelper remoteDatabaseHelper;
    private LocalDatabaseHelper localDatabaseHelper;
    private TextView tvBackupCode;
    private String backupCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start);

        remoteDatabaseHelper = new DatabaseHelper();
        localDatabaseHelper = new LocalDatabaseHelper(this);
        tvBackupCode = findViewById(R.id.tvBackupCode);
        backupCode = BackupCodeManager.getOrCreateBackupCode(this);
        tvBackupCode.setText("備份驗證碼：" + backupCode);

        findViewById(R.id.btnStartTraining).setOnClickListener(v -> {
            Intent intent = new Intent(this, TrainingSelectionActivity.class);
            startActivity(intent);
        });
        
        findViewById(R.id.btnDatabase).setOnClickListener(v -> {
            Intent intent = new Intent(this, HistoryActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnOnlineBackup).setOnClickListener(v -> uploadOfflineData());
        findViewById(R.id.btnRestoreData).setOnClickListener(v -> showRestoreDialog());
    }

    private void uploadOfflineData() {
        JSONObject payload = localDatabaseHelper.buildBackupPayload(backupCode);
        Toast.makeText(this, "開始上傳本地資料...", Toast.LENGTH_SHORT).show();
        remoteDatabaseHelper.uploadBackupData(payload).thenAccept(success -> runOnUiThread(() -> {
            if (success) {
                Toast.makeText(this, "線上備份完成", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "線上備份失敗", Toast.LENGTH_SHORT).show();
            }
        }));
    }

    private void showRestoreDialog() {
        EditText input = new EditText(this);
        input.setHint("輸入備份驗證碼");

        new AlertDialog.Builder(this)
            .setTitle("資料修復")
            .setView(input)
            .setPositiveButton("修復", (dialog, which) -> {
                String restoreCode = input.getText() == null ? "" : input.getText().toString().trim();
                if (restoreCode.isEmpty()) {
                    Toast.makeText(this, "請輸入備份驗證碼", Toast.LENGTH_SHORT).show();
                    return;
                }
                restoreData(restoreCode);
            })
            .setNegativeButton("取消", null)
            .show();
    }

    private void restoreData(String restoreCode) {
        Toast.makeText(this, "開始修復資料...", Toast.LENGTH_SHORT).show();
        remoteDatabaseHelper.restoreBackupData(restoreCode).thenAccept(response -> runOnUiThread(() -> {
            if (response == null) {
                Toast.makeText(this, "資料修復失敗", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                localDatabaseHelper.replaceWithBackupData(response);
                BackupCodeManager.saveBackupCode(this, restoreCode);
                backupCode = restoreCode;
                tvBackupCode.setText("備份驗證碼：" + backupCode);
                Toast.makeText(this, "資料修復完成，已更新手機本地資料", Toast.LENGTH_LONG).show();
            } catch (Exception exception) {
                Toast.makeText(this, "套用修復資料失敗", Toast.LENGTH_SHORT).show();
            }
        }));
    }
}
