package com.example.gpttest;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class TrainingInstructionActivity extends Activity {
    
    private ImageView imageViewExercise;
    private TextView textViewTitle;
    private TextView textViewDescription;
    private Button btnStartTraining;
    
    private String exerciseType = "pushup"; // 預設動作類型
    private int exerciseTypeId = 2;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_training_instruction);
        
        // 初始化UI組件
        initializeViews();
        
        // 從Intent獲取參數
        getIntentData();
        
        // 設置訓練動作內容
        setupExerciseContent();
        
        // 設置按鈕監聽器
        setupButtonListeners();
    }
    
    private void initializeViews() {
        imageViewExercise = findViewById(R.id.imageViewExercise);
        textViewTitle = findViewById(R.id.textViewTitle);
        textViewDescription = findViewById(R.id.textViewDescription);
        btnStartTraining = findViewById(R.id.btnStartTraining);
    }
    
    private void getIntentData() {
        Intent intent = getIntent();
        if (intent != null) {
            // 獲取運動類型，預設為 pushup
            exerciseType = intent.getStringExtra("exerciseType");
            if (exerciseType == null || exerciseType.isEmpty()) {
                exerciseType = "pushup";
            }
            exerciseTypeId = intent.getIntExtra("exerciseTypeId", inferExerciseTypeId(exerciseType));
        }
    }
    
    private void setupExerciseContent() {
        switch (exerciseType.toLowerCase()) {
            case "shoulder":
            case "shouder": // 考慮可能的拼寫錯誤
                setupShoulderExercise();
                break;
            case "pushup":
            default:
                setupPushupExercise();
                break;
        }
    }
    
    private void setupShoulderExercise() {
        // 設置肩部運動GIF動畫和說明
        loadGifInImageView();
        textViewTitle.setText("肩部運動訓練");
        textViewDescription.setText(
            "肩部運動訓練說明：\n\n" +
            "1. 保持身體直立，雙腳與肩同寬\n" +
            "2. 雙臂向兩側平舉至肩膀高度\n" +
            "3. 緩慢向上抬起雙臂至頭頂\n" +
            "4. 重複動作，注意保持呼吸順暢\n\n" +
            "注意事項：\n" +
            "• 動作要緩慢且控制力度\n" +
            "• 避免過度用力造成肌肉拉傷\n" +
            "• 感到疼痛時立即停止"
        );
    }
    
    private void loadGifInImageView() {
        try {
            WebView webView = findViewById(R.id.webViewExercise);
            if (webView != null) {
                webView.getSettings().setJavaScriptEnabled(false);
                webView.getSettings().setLoadWithOverviewMode(true);
                webView.getSettings().setUseWideViewPort(true);
                
                // 使用 assets 資料夾中的 GIF，使用 transform scale 放大2倍
                String gifHtml = "<html><head>" +
                        "<style>" +
                        "body { margin:0; padding:0; background:white; " +
                        "       display:flex; align-items:center; justify-content:center; " +
                        "       width:100%; height:100vh; overflow:hidden; }" +
                        "img { max-width:100%; max-height:100%; " +
                        "      width:auto; height:auto; " +
                        "      transform:scale(2.5); " +
                        "      object-fit:contain; }" +
                        "</style>" +
                        "</head><body>" +
                        "<img src='file:///android_asset/shoulder.gif' />" +
                        "</body></html>";
                
                webView.loadDataWithBaseURL("file:///android_asset/", gifHtml, "text/html", "utf-8", null);
                webView.setVisibility(android.view.View.VISIBLE);
                imageViewExercise.setVisibility(android.view.View.GONE);
            } else {
                // 備用方案：使用靜態圖片
                imageViewExercise.setImageResource(R.drawable.shoulder);
            }
        } catch (Exception e) {
            // 錯誤處理：使用靜態圖片
            imageViewExercise.setImageResource(R.drawable.shoulder);
        }
    }
    
    @SuppressLint("SetTextI18n")
    private void setupPushupExercise() {
        // 設置伏地挺身圖片和說明
        imageViewExercise.setImageResource(R.drawable.pushup);
        textViewTitle.setText("伏地挺身訓練");
        textViewDescription.setText(
            "伏地挺身訓練說明：\n\n" +
            "1. 趴在地面，雙手撐地與肩同寬\n" +
            "2. 身體保持一直線，從頭到腳\n" +
            "3. 緩慢下降身體至胸部接近地面\n" +
            "4. 用力推起身體回到起始位置\n" +
            "5. 重複動作，保持呼吸節奏\n\n" +
            "注意事項：\n" +
            "• 保持核心肌群緊縮\n" +
            "• 避免腰部下沉或臀部翹起\n" +
            "• 根據個人能力調整次數"
        );
    }
    
    private void setupButtonListeners() {
        btnStartTraining.setOnClickListener(v -> {
            // 顯示開始訓練提示
            Toast.makeText(this, "開始 " + getExerciseDisplayName() + " 訓練", Toast.LENGTH_SHORT).show();
            
            // 跳轉到 SecondActivity，並傳遞開始接收數據的標記
            Intent intent = new Intent(this, SecondActivity.class);
            
            // 傳遞藍牙設備信息（從上一個Activity獲取）
            Intent previousIntent = getIntent();
            if (previousIntent != null) {
                String device1 = previousIntent.getStringExtra("device1");
                String device2 = previousIntent.getStringExtra("device2");
                boolean device1Connected = previousIntent.getBooleanExtra("device1Connected", false);
                boolean device2Connected = previousIntent.getBooleanExtra("device2Connected", false);
                
                if (device1 != null) {
                    intent.putExtra("device1", device1);
                    intent.putExtra("device1Connected", device1Connected);
                }
                if (device2 != null) {
                    intent.putExtra("device2", device2);
                    intent.putExtra("device2Connected", device2Connected);
                }
            }
            
            // 傳遞運動類型
            intent.putExtra("exerciseType", exerciseType);
            intent.putExtra("exerciseTypeId", exerciseTypeId);
            
            // 傳遞自動開始標記
            intent.putExtra("autoStart", true);
            
            startActivity(intent);
        });
    }
    
    private String getExerciseDisplayName() {
        switch (exerciseType.toLowerCase()) {
            case "shoulder":
            case "shouder":
                return "肩部運動";
            case "pushup":
            default:
                return "伏地挺身";
        }
    }

    private int inferExerciseTypeId(String type) {
        if (type == null) {
            return 2;
        }
        if ("shoulder".equalsIgnoreCase(type) || "shouder".equalsIgnoreCase(type)) {
            return 1;
        }
        return 2;
    }
}