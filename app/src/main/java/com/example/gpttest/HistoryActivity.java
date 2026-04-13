package com.example.gpttest;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gpttest.database.DatabaseHelper;
import com.example.gpttest.database.ExerciseSession;
import com.example.gpttest.database.ExerciseType;
import com.example.gpttest.database.LocalDatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {
    private static final String TAG = "HistoryActivity";
    
    private LocalDatabaseHelper localDatabaseHelper;
    
    // UI 元件
    private Spinner spinnerExerciseType;
    private Button btnSearch, btnShowAll, btnDeleteAll, btnBack;
    private ListView listViewSessions;
    private TextView tvNoData;
    
    // 資料
    private List<ExerciseType> exerciseTypes;
    private List<ExerciseSession> exerciseSessions;
    private ArrayAdapter<ExerciseType> exerciseTypeAdapter;
    private ArrayAdapter<ExerciseSession> sessionAdapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        
        initViews();
        initDatabase();
        setupAdapters();
        setupListeners();
        loadExerciseTypes();
        loadAllSessions();
    }
    
    private void initViews() {
        spinnerExerciseType = findViewById(R.id.spinnerExerciseType);
        btnSearch = findViewById(R.id.btnSearch);
        btnShowAll = findViewById(R.id.btnShowAll);
        btnDeleteAll = findViewById(R.id.btnDeleteAll);
        btnBack = findViewById(R.id.btnBack);
        listViewSessions = findViewById(R.id.listViewSessions);
        tvNoData = findViewById(R.id.tvNoData);
    }
    
    private void initDatabase() {
        localDatabaseHelper = new LocalDatabaseHelper(this);
    }
    
    private void setupAdapters() {
        // 初始化運動類型清單
        exerciseTypes = new ArrayList<>();
        exerciseTypes.add(new ExerciseType(0, "全部類型", "顯示所有運動類型"));
        exerciseTypeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, exerciseTypes);
        exerciseTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerExerciseType.setAdapter(exerciseTypeAdapter);
        
        // 初始化訓練記錄清單
        exerciseSessions = new ArrayList<>();
        sessionAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_2, android.R.id.text1, exerciseSessions) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                ExerciseSession session = exerciseSessions.get(position);
                
                TextView text1 = view.findViewById(android.R.id.text1);
                TextView text2 = view.findViewById(android.R.id.text2);
                
                text1.setText(session.getExerciseName());
                text2.setText(session.getDate() + (session.getNote().isEmpty() ? "" : " - " + session.getNote()));
                
                return view;
            }
        };
        listViewSessions.setAdapter(sessionAdapter);
    }
    
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        
        btnShowAll.setOnClickListener(v -> loadAllSessions());

        btnDeleteAll.setOnClickListener(v -> showDeleteAllConfirmDialog());
        
        btnSearch.setOnClickListener(v -> {
            ExerciseType selectedType = (ExerciseType) spinnerExerciseType.getSelectedItem();
            if (selectedType != null && selectedType.getId() != 0) {
                searchSessionsById(selectedType.getId());
            } else {
                loadAllSessions();
            }
        });
        
        listViewSessions.setOnItemClickListener((parent, view, position, id) -> {
            ExerciseSession selectedSession = exerciseSessions.get(position);
            Intent intent = new Intent(HistoryActivity.this, SessionDetailActivity.class);
            intent.putExtra("session_id", selectedSession.getId());
            intent.putExtra("exercise_name", selectedSession.getExerciseName());
            intent.putExtra("session_date", selectedSession.getDate());
            intent.putExtra("session_note", selectedSession.getNote());
            startActivity(intent);
        });
    }

    private void showDeleteAllConfirmDialog() {
        if (exerciseSessions.isEmpty()) {
            Toast.makeText(this, "目前沒有可刪除的資料", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
            .setTitle("刪除全部資料")
            .setMessage("確定要刪除所有歷史訓練記錄嗎？此操作無法復原。")
            .setPositiveButton("確定刪除", (dialog, which) -> {
                int deletedCount = localDatabaseHelper.deleteAllTrainingData();
                loadAllSessions();
                Toast.makeText(this, "已刪除 " + deletedCount + " 筆訓練記錄", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("取消", null)
            .show();
    }
    
    private void loadExerciseTypes() {
        exerciseTypes.clear();
        exerciseTypes.add(new ExerciseType(0, "全部類型", "顯示所有運動類型"));
        exerciseTypes.addAll(localDatabaseHelper.getExerciseTypes());
        exerciseTypeAdapter.notifyDataSetChanged();
    }
    
    private void loadAllSessions() {
        exerciseSessions.clear();
        exerciseSessions.addAll(localDatabaseHelper.getExerciseSessions());
        updateSessionListState();
        loadExerciseTypes();
    }
    
    private void searchSessionsById(int exerciseTypeId) {
        exerciseSessions.clear();
        exerciseSessions.addAll(localDatabaseHelper.getExerciseSessionsByType(exerciseTypeId));
        updateSessionListState();
    }

    private void updateSessionListState() {
        sessionAdapter.notifyDataSetChanged();
        if (!exerciseSessions.isEmpty()) {
            listViewSessions.setVisibility(View.VISIBLE);
            tvNoData.setVisibility(View.GONE);
            Log.d(TAG, "成功載入 " + exerciseSessions.size() + " 個本地訓練記錄");
        } else {
            listViewSessions.setVisibility(View.GONE);
            tvNoData.setVisibility(View.VISIBLE);
            tvNoData.setText("目前沒有本地訓練記錄");
            Log.w(TAG, "未找到本地訓練記錄");
        }
    }
}