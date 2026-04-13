package com.example.gpttest;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;

public class TrainingSelectionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_training_selection);

        ImageButton imgBtnShoulder = findViewById(R.id.imgBtnShoulder);
        ImageButton imgBtnBiceps = findViewById(R.id.imgBtnBiceps);

        // 肩膀推舉訓練
        imgBtnShoulder.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("exerciseType", "shoulder");
            intent.putExtra("exerciseTypeId", 1);
            startActivity(intent);
        });

        // 二頭彎舉訓練
        imgBtnBiceps.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("exerciseType", "biceps");
            intent.putExtra("exerciseTypeId", 2);
            startActivity(intent);
        });
    }
}
