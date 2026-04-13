package com.example.sqltest;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sqltest.adapter.ExerciseRepetitionAdapter;
import com.example.sqltest.model.ExerciseRepetition;
import com.example.sqltest.network.ApiClient;
import java.util.ArrayList;
import java.util.List;

public class RepetitionDetailActivity extends AppCompatActivity {
    private TextView tvSessionInfo;
    private RecyclerView recyclerViewRepetitions;
    private ExerciseRepetitionAdapter adapter;
    private ApiClient apiClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_repetition_detail);

        initViews();
        setupRecyclerView();
        
        apiClient = new ApiClient();

        // 從Intent獲取會話信息
        int sessionId = getIntent().getIntExtra("session_id", -1);
        String exerciseName = getIntent().getStringExtra("exercise_name");
        String date = getIntent().getStringExtra("date");

        if (sessionId != -1) {
            tvSessionInfo.setText(exerciseName + "\n" + date);
            loadRepetitions(sessionId);
        } else {
            Toast.makeText(this, "無法載入重複記錄", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        tvSessionInfo = findViewById(R.id.tv_session_info);
        recyclerViewRepetitions = findViewById(R.id.recycler_view_repetitions);
    }

    private void setupRecyclerView() {
        adapter = new ExerciseRepetitionAdapter(new ArrayList<>());
        recyclerViewRepetitions.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewRepetitions.setAdapter(adapter);
    }

    private void loadRepetitions(int sessionId) {
        apiClient.getExerciseRepetitions(sessionId, new ApiClient.ApiCallback<List<ExerciseRepetition>>() {
            @Override
            public void onSuccess(List<ExerciseRepetition> result) {
                adapter.updateRepetitions(result);
                if (result.isEmpty()) {
                    Toast.makeText(RepetitionDetailActivity.this, "此訓練沒有重複記錄", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(RepetitionDetailActivity.this, "載入失敗: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}