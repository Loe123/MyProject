package com.example.sqltest;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sqltest.adapter.ExerciseSessionAdapter;
import com.example.sqltest.model.ExerciseSession;
import com.example.sqltest.model.ExerciseType;
import com.example.sqltest.network.ApiClient;
import java.util.ArrayList;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private Spinner spinnerExerciseTypes, spinnerDateRange;
    private Button btnSearch, btnShowAll, btnLoadTypes;
    private RecyclerView recyclerViewSessions;
    private ExerciseSessionAdapter sessionAdapter;
    private ApiClient apiClient;
    private List<ExerciseType> exerciseTypes;
    private ProgressBar progressBar;
    private String[] dateRangeOptions = {"所有時間", "近1日", "近7日", "近30日"};
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupRecyclerView();
        setupDateRangeSpinner();
        setupClickListeners();
        
        apiClient = new ApiClient();
        exerciseTypes = new ArrayList<>();
        
        // 自動載入運動類型和所有會話
        loadExerciseTypes();
        loadAllSessions();
    }

    private void initViews() {
        spinnerExerciseTypes = findViewById(R.id.spinner_exercise_types);
        spinnerDateRange = findViewById(R.id.spinner_date_range);
        btnSearch = findViewById(R.id.btn_search);
        btnShowAll = findViewById(R.id.btn_show_all);
        btnLoadTypes = findViewById(R.id.btn_load_types);
        recyclerViewSessions = findViewById(R.id.recycler_view_sessions);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupRecyclerView() {
        sessionAdapter = new ExerciseSessionAdapter(new ArrayList<>(), session -> {
            Intent intent = new Intent(MainActivity.this, RepetitionDetailActivity.class);
            intent.putExtra("session_id", session.getId());
            intent.putExtra("exercise_name", session.getExercise_name());
            intent.putExtra("date", session.getDate());
            startActivity(intent);
        });
        
        recyclerViewSessions.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewSessions.setAdapter(sessionAdapter);
    }

    private void setupDateRangeSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, dateRangeOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDateRange.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnLoadTypes.setOnClickListener(v -> loadExerciseTypes());
        
        btnShowAll.setOnClickListener(v -> loadAllSessions());
        
        btnSearch.setOnClickListener(v -> searchSessions());
    }

    private void loadExerciseTypes() {
        showProgress(true);
        apiClient.getExerciseTypes(new ApiClient.ApiCallback<List<ExerciseType>>() {
            @Override
            public void onSuccess(List<ExerciseType> result) {
                showProgress(false);
                exerciseTypes.clear();
                exerciseTypes.add(new ExerciseType(0, "全部類型", "顯示所有運動類型"));
                exerciseTypes.addAll(result);
                
                ArrayAdapter<ExerciseType> adapter = new ArrayAdapter<>(MainActivity.this,
                        android.R.layout.simple_spinner_item, exerciseTypes);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerExerciseTypes.setAdapter(adapter);
                
                Toast.makeText(MainActivity.this, "載入了 " + (result.size()) + " 種運動類型", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                showProgress(false);
                Toast.makeText(MainActivity.this, "載入運動類型失敗: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadAllSessions() {
        showProgress(true);
        apiClient.getExerciseSessions(new ApiClient.ApiCallback<List<ExerciseSession>>() {
            @Override
            public void onSuccess(List<ExerciseSession> result) {
                showProgress(false);
                sessionAdapter.updateSessions(result);
                Toast.makeText(MainActivity.this, "載入了 " + result.size() + " 筆訓練記錄", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                showProgress(false);
                Toast.makeText(MainActivity.this, "載入訓練記錄失敗: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void searchSessions() {
        ExerciseType selectedType = (ExerciseType) spinnerExerciseTypes.getSelectedItem();
        Integer exerciseTypeId = (selectedType != null && selectedType.getId() != 0) ? selectedType.getId() : null;
        
        String selectedRange = (String) spinnerDateRange.getSelectedItem();
        String dateFrom = null;
        String dateTo = null;
        
        // 根據選擇的時間範圍計算日期
        Calendar calendar = Calendar.getInstance();
        String today = dateFormat.format(calendar.getTime());
        
        switch (selectedRange) {
            case "近1日":
                calendar.add(Calendar.DAY_OF_MONTH, -1);
                dateFrom = dateFormat.format(calendar.getTime());
                dateTo = today;
                break;
            case "近7日":
                calendar.add(Calendar.DAY_OF_MONTH, -7);
                dateFrom = dateFormat.format(calendar.getTime());
                dateTo = today;
                break;
            case "近30日":
                calendar.add(Calendar.DAY_OF_MONTH, -30);
                dateFrom = dateFormat.format(calendar.getTime());
                dateTo = today;
                break;
            case "所有時間":
            default:
                // 不設定日期範圍
                dateFrom = null;
                dateTo = null;
                break;
        }

        showProgress(true);
        apiClient.searchSessions(exerciseTypeId, dateFrom, dateTo, new ApiClient.ApiCallback<List<ExerciseSession>>() {
            @Override
            public void onSuccess(List<ExerciseSession> result) {
                showProgress(false);
                sessionAdapter.updateSessions(result);
                Toast.makeText(MainActivity.this, "找到 " + result.size() + " 筆訓練記錄", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                showProgress(false);
                Toast.makeText(MainActivity.this, "搜尋失敗: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
}