package com.example.gpttest.database;

import android.util.Log;
import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class DatabaseHelper {
    private static final String TAG = "DatabaseHelper";
    private static final String BASE_URL = "http://192.168.10.181/exercise_app/";
    private static final String SQLTEST_API_URL = BASE_URL + "api.php";
    
    private OkHttpClient httpClient;
    
    public DatabaseHelper() {
        this.httpClient = new OkHttpClient.Builder()
            .connectTimeout(120, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .callTimeout(120, TimeUnit.SECONDS)
            .build();
    }

    private HttpUrl.Builder newApiUrlBuilder(String action) {
        HttpUrl baseUrl = HttpUrl.parse(SQLTEST_API_URL);
        if (baseUrl == null) {
            throw new IllegalStateException("API URL 格式錯誤: " + SQLTEST_API_URL);
        }
        return baseUrl.newBuilder().addQueryParameter("action", action);
    }
    
    // 獲取所有運動類型
    public CompletableFuture<List<ExerciseType>> getExerciseTypes() {
        CompletableFuture<List<ExerciseType>> future = new CompletableFuture<>();
        
        try {
            Log.d(TAG, "請求 URL: " + SQLTEST_API_URL + "?action=get_exercise_types");
            
            Request request = new Request.Builder()
                .url(SQLTEST_API_URL + "?action=get_exercise_types")
                .get()
                .build();
            
            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "網路請求失敗: " + e.getMessage());
                    Log.e(TAG, "請求 URL: " + SQLTEST_API_URL);
                    future.complete(new ArrayList<>());
                }
                
                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    Log.d(TAG, "收到回應，狀態碼: " + response.code());
                    List<ExerciseType> exerciseTypes = new ArrayList<>();
                    try {
                        if (response.isSuccessful()) {
                            String responseBody = response.body().string();
                            Log.d(TAG, "回應內容: " + responseBody);
                            
                            JSONObject jsonResponse = new JSONObject(responseBody);
                            Log.d(TAG, "解析成功，檢查 success 欄位: " + jsonResponse.optBoolean("success", false));
                            
                            if (jsonResponse.getBoolean("success")) {
                                JSONArray dataArray = jsonResponse.getJSONArray("data");
                                Log.d(TAG, "資料陣列長度: " + dataArray.length());
                                
                                for (int i = 0; i < dataArray.length(); i++) {
                                    JSONObject item = dataArray.getJSONObject(i);
                                    ExerciseType type = new ExerciseType(
                                        item.getInt("id"),
                                        item.getString("name"),
                                        item.optString("description", "")
                                    );
                                    exerciseTypes.add(type);
                                    Log.d(TAG, "添加運動類型: " + type.getName());
                                }
                            } else {
                                Log.w(TAG, "伺服器回應 success=false: " + jsonResponse.optString("message", "未知錯誤"));
                            }
                        } else {
                            Log.e(TAG, "HTTP 錯誤: " + response.code() + " " + response.message());
                            String errorBody = response.body() != null ? response.body().string() : "無錯誤內容";
                            Log.e(TAG, "錯誤內容: " + errorBody);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "解析運動類型數據失敗: " + e.getMessage());
                        e.printStackTrace();
                    } finally {
                        response.close();
                    }
                    future.complete(exerciseTypes);
                }
            });
            
        } catch (Exception e) {
            Log.e(TAG, "建立請求失敗: " + e.getMessage());
            future.complete(new ArrayList<>());
        }
        
        return future;
    }
    
    // 獲取所有運動類型（臨時測試版本）
    public CompletableFuture<List<ExerciseType>> getExerciseTypesTest() {
        CompletableFuture<List<ExerciseType>> future = new CompletableFuture<>();
        
        // 創建測試資料
        List<ExerciseType> testTypes = new ArrayList<>();
        testTypes.add(new ExerciseType(1, "肩膀推舉", "使用啞鈴或槓鈴進行的肩部訓練動作，主要鍛鍊三角肌前束、中束和後束"));
        testTypes.add(new ExerciseType(2, "伏地挺身", "基本的上身力量訓練動作，主要鍛鍊胸肌、三角肌和三頭肌"));
        
        // 模擬網路延遲
        new Thread(() -> {
            try {
                Thread.sleep(1000); // 等待1秒
                future.complete(testTypes);
                Log.d(TAG, "返回測試資料: " + testTypes.size() + " 個運動類型");
            } catch (InterruptedException e) {
                future.complete(new ArrayList<>());
            }
        }).start();
        
        return future;
    }

    // 獲取所有訓練記錄
    public CompletableFuture<List<ExerciseSession>> getExerciseSessions(String backupCode) {
        CompletableFuture<List<ExerciseSession>> future = new CompletableFuture<>();
        
        try {
            HttpUrl url = newApiUrlBuilder("get_exercise_sessions")
                .addQueryParameter("backup_code", backupCode)
                .build();

            Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
            
            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "獲取訓練記錄失敗: " + e.getMessage());
                    future.complete(new ArrayList<>());
                }
                
                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    List<ExerciseSession> sessions = new ArrayList<>();
                    try {
                        if (response.isSuccessful()) {
                            String responseBody = response.body().string();
                            JSONObject jsonResponse = new JSONObject(responseBody);
                            
                            if (jsonResponse.getBoolean("success")) {
                                JSONArray dataArray = jsonResponse.getJSONArray("data");
                                
                                for (int i = 0; i < dataArray.length(); i++) {
                                    JSONObject item = dataArray.getJSONObject(i);
                                    ExerciseSession session = new ExerciseSession(
                                        item.getInt("id"),
                                        item.getInt("exercise_type_id"),
                                        item.getString("date"),
                                        item.optString("note", "")
                                    );
                                    session.setExerciseName(item.optString("exercise_name", ""));
                                    session.setExerciseDescription(item.optString("exercise_description", ""));
                                    sessions.add(session);
                                }
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "解析訓練記錄數據失敗: " + e.getMessage());
                    } finally {
                        response.close();
                    }
                    future.complete(sessions);
                }
            });
            
        } catch (Exception e) {
            Log.e(TAG, "建立請求失敗: " + e.getMessage());
            future.complete(new ArrayList<>());
        }
        
        return future;
    }

    // 根據訓練記錄ID獲取重複動作記錄
    public CompletableFuture<List<ExerciseRepetition>> getExerciseRepetitions(int sessionId, String backupCode) {
        CompletableFuture<List<ExerciseRepetition>> future = new CompletableFuture<>();
        
        try {
            HttpUrl url = newApiUrlBuilder("get_exercise_repetitions")
                .addQueryParameter("session_id", String.valueOf(sessionId))
                .addQueryParameter("backup_code", backupCode)
                .build();

            Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
            
            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "獲取重複動作記錄失敗: " + e.getMessage());
                    future.complete(new ArrayList<>());
                }
                
                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    List<ExerciseRepetition> repetitions = new ArrayList<>();
                    try {
                        if (response.isSuccessful()) {
                            String responseBody = response.body().string();
                            JSONObject jsonResponse = new JSONObject(responseBody);
                            
                            if (jsonResponse.getBoolean("success")) {
                                JSONArray dataArray = jsonResponse.getJSONArray("data");
                                
                                for (int i = 0; i < dataArray.length(); i++) {
                                    JSONObject item = dataArray.getJSONObject(i);
                                    ExerciseRepetition repetition = new ExerciseRepetition(
                                        item.getInt("id"),
                                        item.getInt("session_id"),
                                        item.getInt("rep_number"),
                                        item.optString("assessment", ""),
                                        (float) item.optDouble("speed", 0.0)
                                    );
                                    repetitions.add(repetition);
                                }
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "解析重複動作數據失敗: " + e.getMessage());
                    } finally {
                        response.close();
                    }
                    future.complete(repetitions);
                }
            });
            
        } catch (Exception e) {
            Log.e(TAG, "建立請求失敗: " + e.getMessage());
            future.complete(new ArrayList<>());
        }
        
        return future;
    }

    // 搜尋訓練記錄（依運動類型和日期範圍）
    public CompletableFuture<List<ExerciseSession>> searchExerciseSessions(String backupCode, Integer exerciseTypeId, String dateFrom, String dateTo) {
        CompletableFuture<List<ExerciseSession>> future = new CompletableFuture<>();
        
        try {
            HttpUrl.Builder urlBuilder = newApiUrlBuilder("search_sessions")
                .addQueryParameter("backup_code", backupCode);

            if (exerciseTypeId != null) {
                urlBuilder.addQueryParameter("exercise_type_id", String.valueOf(exerciseTypeId));
            }
            if (dateFrom != null) {
                urlBuilder.addQueryParameter("date_from", dateFrom);
            }
            if (dateTo != null) {
                urlBuilder.addQueryParameter("date_to", dateTo);
            }

            HttpUrl url = urlBuilder.build();
            
            Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
            
            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "搜尋訓練記錄失敗: " + e.getMessage());
                    future.complete(new ArrayList<>());
                }
                
                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    List<ExerciseSession> sessions = new ArrayList<>();
                    try {
                        if (response.isSuccessful()) {
                            String responseBody = response.body().string();
                            JSONObject jsonResponse = new JSONObject(responseBody);
                            
                            if (jsonResponse.getBoolean("success")) {
                                JSONArray dataArray = jsonResponse.getJSONArray("data");
                                
                                for (int i = 0; i < dataArray.length(); i++) {
                                    JSONObject item = dataArray.getJSONObject(i);
                                    ExerciseSession session = new ExerciseSession(
                                        item.getInt("id"),
                                        item.getInt("exercise_type_id"),
                                        item.getString("date"),
                                        item.optString("note", "")
                                    );
                                    session.setExerciseName(item.optString("exercise_name", ""));
                                    session.setExerciseDescription(item.optString("exercise_description", ""));
                                    sessions.add(session);
                                }
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "解析搜尋結果失敗: " + e.getMessage());
                    } finally {
                        response.close();
                    }
                    future.complete(sessions);
                }
            });
            
        } catch (Exception e) {
            Log.e(TAG, "建立搜尋請求失敗: " + e.getMessage());
            future.complete(new ArrayList<>());
        }
        
        return future;
    }

    public CompletableFuture<Boolean> uploadBackupData(JSONObject payload) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();

        try {
            RequestBody body = RequestBody.create(
                payload.toString(),
                MediaType.parse("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                .url(SQLTEST_API_URL + "?action=upload_backup_data")
                .post(body)
                .build();

            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "上傳備份失敗: " + e.getMessage());
                    future.complete(false);
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    boolean success = false;
                    try {
                        String responseBody = response.body() != null ? response.body().string() : "";
                        if (response.isSuccessful()) {
                            JSONObject jsonResponse = new JSONObject(responseBody);
                            success = jsonResponse.optBoolean("success", false);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "解析上傳備份結果失敗: " + e.getMessage());
                    } finally {
                        response.close();
                    }
                    future.complete(success);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "建立備份上傳請求失敗: " + e.getMessage());
            future.complete(false);
        }

        return future;
    }

    public CompletableFuture<JSONObject> restoreBackupData(String backupCode) {
        CompletableFuture<JSONObject> future = new CompletableFuture<>();

        try {
            HttpUrl url = newApiUrlBuilder("get_backup_data")
                .addQueryParameter("backup_code", backupCode)
                .build();

            Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "資料修復請求失敗: " + e.getMessage());
                    future.complete(null);
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    JSONObject result = null;
                    try {
                        String responseBody = response.body() != null ? response.body().string() : "";
                        if (response.isSuccessful()) {
                            JSONObject jsonResponse = new JSONObject(responseBody);
                            if (jsonResponse.optBoolean("success", false)) {
                                result = jsonResponse;
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "解析修復資料失敗: " + e.getMessage());
                    } finally {
                        response.close();
                    }
                    future.complete(result);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "建立資料修復請求失敗: " + e.getMessage());
            future.complete(null);
        }

        return future;
    }

}