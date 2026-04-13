package com.example.gpttest;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gpttest.database.ExerciseRepetition;
import com.example.gpttest.database.LocalDatabaseHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SessionDetailActivity extends AppCompatActivity {
    private static final String TAG = "SessionDetailActivity";
    
    private LocalDatabaseHelper localDatabaseHelper;
    
    // UI 元件
    private TextView tvSessionTitle, tvSessionDate, tvExerciseType, tvSessionNote, tvNoRepetitions;
    private ListView listViewRepetitions;
    private Button btnBack;
    
    // 資料
    private List<ExerciseRepetition> repetitions;
    private ArrayAdapter<ExerciseRepetition> repetitionAdapter;
    
    // Intent 資料
    private int sessionId;
    private String exerciseName;
    private String sessionDate;
    private String sessionNote;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_session_detail);
        
        getIntentData();
        initViews();
        initDatabase();
        setupAdapters();
        setupListeners();
        displaySessionInfo();
        loadRepetitions();
    }
    
    private void getIntentData() {
        sessionId = getIntent().getIntExtra("session_id", -1);
        exerciseName = getIntent().getStringExtra("exercise_name");
        sessionDate = getIntent().getStringExtra("session_date");
        sessionNote = getIntent().getStringExtra("session_note");
        
        if (sessionId == -1) {
            Toast.makeText(this, "無效的訓練記錄", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
    }
    
    private void initViews() {
        tvSessionTitle = findViewById(R.id.tvSessionTitle);
        tvSessionDate = findViewById(R.id.tvSessionDate);
        tvExerciseType = findViewById(R.id.tvExerciseType);
        tvSessionNote = findViewById(R.id.tvSessionNote);
        tvNoRepetitions = findViewById(R.id.tvNoRepetitions);
        listViewRepetitions = findViewById(R.id.listViewRepetitions);
        btnBack = findViewById(R.id.btnBack);
    }
    
    private void initDatabase() {
        localDatabaseHelper = new LocalDatabaseHelper(this);
    }
    
    private void setupAdapters() {
        repetitions = new ArrayList<>();
        repetitionAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_2, android.R.id.text1, repetitions) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                ExerciseRepetition rep = repetitions.get(position);
                
                TextView text1 = view.findViewById(android.R.id.text1);
                TextView text2 = view.findViewById(android.R.id.text2);
                String assessmentLabel = mapAssessmentLabel(rep.getAssessment());
                String speedStatus = getSpeedStatusLabel(rep.getSpeed());
                
                text1.setText("第 " + rep.getRepNumber() + " 次 - " + assessmentLabel);
                text2.setText("執行速度: " + String.format("%.2f", rep.getSpeed()) + " 秒 (" + speedStatus + ")");
                
                // 根據分類結果設定顏色
                if (isPositiveAssessment(assessmentLabel)) {
                    text1.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                } else if (isNegativeAssessment(assessmentLabel)) {
                    text1.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                } else {
                    text1.setTextColor(getResources().getColor(android.R.color.darker_gray));
                }

                // 根據執行速度設定顏色
                if ("正常".equals(speedStatus)) {
                    text2.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                } else {
                    text2.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                }
                
                return view;
            }
        };
        listViewRepetitions.setAdapter(repetitionAdapter);
    }

    private String mapAssessmentLabel(String rawAssessment) {
        if (rawAssessment == null) {
            return "--";
        }

        String raw = rawAssessment.trim();
        if (raw.isEmpty()) {
            return "--";
        }

        String normalized = raw.toLowerCase(Locale.ROOT);
        switch (normalized) {
            case "shoulder_correct":
            case "肩推正確":
                return "肩推正確";
            case "biceps_correct":
            case "bicep_correct":
            case "二頭彎舉正確":
            case "二頭灣舉正確":
                return "二頭灣舉正確";
            case "shoulder_error":
            case "肩推軌跡錯誤":
                return "肩推軌跡錯誤";
            case "shoulder_instability":
            case "肩推晃動":
                return "肩推晃動";
            case "bicep_elbow_drift":
            case "biceps_elbow_drift":
            case "二頭彎舉上臂移動":
            case "二頭灣舉上臂移動":
                return "二頭灣舉上臂移動";
            case "bicep_angle_flared":
            case "biceps_angle_flared":
            case "二頭彎舉角度過大":
            case "二頭灣舉角度過大":
                return "二頭灣舉角度過大";
            default:
                return raw;
        }
    }

    private boolean isPositiveAssessment(String assessmentLabel) {
        return "肩推正確".equals(assessmentLabel) || "二頭灣舉正確".equals(assessmentLabel);
    }

    private boolean isNegativeAssessment(String assessmentLabel) {
        return "肩推軌跡錯誤".equals(assessmentLabel)
            || "肩推晃動".equals(assessmentLabel)
            || "二頭灣舉上臂移動".equals(assessmentLabel)
            || "二頭灣舉角度過大".equals(assessmentLabel);
    }

    private String getSpeedStatusLabel(float speed) {
        if (speed < 2.0f) {
            return "過快";
        }
        if (speed > 5.0f) {
            return "過慢";
        }
        return "正常";
    }
    
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
    }
    
    private void displaySessionInfo() {
        tvSessionTitle.setText(exerciseName + " - 訓練詳情");
        tvSessionDate.setText("訓練日期: " + (sessionDate != null ? sessionDate : "--"));
        tvExerciseType.setText("運動類型: " + (exerciseName != null ? exerciseName : "--"));
        tvSessionNote.setText("備註: " + (sessionNote != null && !sessionNote.isEmpty() ? sessionNote : "無"));
    }
    
    private void loadRepetitions() {
        Toast.makeText(this, "載入重複動作記錄中...", Toast.LENGTH_SHORT).show();
        
        repetitions.clear();
        repetitions.addAll(localDatabaseHelper.getExerciseRepetitions(sessionId));
        if (!repetitions.isEmpty()) {
            repetitionAdapter.notifyDataSetChanged();
            listViewRepetitions.setVisibility(View.VISIBLE);
            tvNoRepetitions.setVisibility(View.GONE);
            Log.d(TAG, "成功載入 " + repetitions.size() + " 個本地重複動作記錄");
            showStatistics(repetitions);
        } else {
            listViewRepetitions.setVisibility(View.GONE);
            tvNoRepetitions.setVisibility(View.VISIBLE);
            Log.w(TAG, "未找到本地重複動作記錄");
        }
    }
    
    private void showStatistics(List<ExerciseRepetition> reps) {
        int totalReps = reps.size();
        int correctCount = 0;
        int needAdjustCount = 0;
        int normalSpeedCount = 0;
        int fastCount = 0;
        int slowCount = 0;
        float totalSpeed = 0;
        
        for (ExerciseRepetition rep : reps) {
            String assessmentLabel = mapAssessmentLabel(rep.getAssessment());
            if (isPositiveAssessment(assessmentLabel)) {
                correctCount++;
            } else if (isNegativeAssessment(assessmentLabel)) {
                needAdjustCount++;
            }

            String speedStatus = getSpeedStatusLabel(rep.getSpeed());
            if ("正常".equals(speedStatus)) {
                normalSpeedCount++;
            } else if ("過快".equals(speedStatus)) {
                fastCount++;
            } else if ("過慢".equals(speedStatus)) {
                slowCount++;
            }

            totalSpeed += rep.getSpeed();
        }
        
        float avgSpeed = totalSpeed / totalReps;
        
        String statsMessage = String.format(
            "統計: 總計%d次，正確%d次，需調整%d次，速度(正常/過快/過慢)=%d/%d/%d，平均速度%.2f秒",
            totalReps,
            correctCount,
            needAdjustCount,
            normalSpeedCount,
            fastCount,
            slowCount,
            avgSpeed
        );
        
        Toast.makeText(this, statsMessage, Toast.LENGTH_LONG).show();
    }
}