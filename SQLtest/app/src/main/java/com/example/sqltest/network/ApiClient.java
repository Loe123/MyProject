package com.example.sqltest.network;

import android.os.Handler;
import android.os.Looper;
import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import com.example.sqltest.model.ExerciseType;
import com.example.sqltest.model.ExerciseSession;
import com.example.sqltest.model.ExerciseRepetition;

public class ApiClient {
    private static final String BASE_URL = "http://192.168.10.181/exercise_app/api.php";// Android模擬器的本地服務器地址
    private OkHttpClient client;
    private Handler mainHandler;

    public ApiClient() {
        client = new OkHttpClient.Builder()
                .connectTimeout(120, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .callTimeout(120, TimeUnit.SECONDS)
                .build();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public interface ApiCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }

    // 獲取所有運動類型
    public void getExerciseTypes(ApiCallback<List<ExerciseType>> callback) {
        String url = BASE_URL + "?action=get_exercise_types";
        Request request = new Request.Builder()
                .url(url)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                try {
                    JSONObject jsonObject = new JSONObject(responseBody);
                    boolean success = jsonObject.getBoolean("success");
                    
                    if (success) {
                        JSONArray dataArray = jsonObject.getJSONArray("data");
                        List<ExerciseType> exerciseTypes = new ArrayList<>();
                        
                        for (int i = 0; i < dataArray.length(); i++) {
                            JSONObject item = dataArray.getJSONObject(i);
                            ExerciseType exerciseType = new ExerciseType(
                                item.getInt("id"),
                                item.getString("name"),
                                item.getString("description")
                            );
                            exerciseTypes.add(exerciseType);
                        }
                        
                        mainHandler.post(() -> callback.onSuccess(exerciseTypes));
                    } else {
                        String message = jsonObject.getString("message");
                        mainHandler.post(() -> callback.onError(message));
                    }
                } catch (JSONException e) {
                    mainHandler.post(() -> callback.onError("解析數據錯誤: " + e.getMessage()));
                }
            }
        });
    }

    // 獲取所有運動會話
    public void getExerciseSessions(ApiCallback<List<ExerciseSession>> callback) {
        String url = BASE_URL + "?action=get_exercise_sessions";
        Request request = new Request.Builder()
                .url(url)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                try {
                    JSONObject jsonObject = new JSONObject(responseBody);
                    boolean success = jsonObject.getBoolean("success");
                    
                    if (success) {
                        JSONArray dataArray = jsonObject.getJSONArray("data");
                        List<ExerciseSession> sessions = new ArrayList<>();
                        
                        for (int i = 0; i < dataArray.length(); i++) {
                            JSONObject item = dataArray.getJSONObject(i);
                            ExerciseSession session = new ExerciseSession(
                                item.getInt("id"),
                                item.getInt("exercise_type_id"),
                                item.getString("date"),
                                item.optString("note", ""),
                                item.getString("exercise_name"),
                                item.getString("exercise_description")
                            );
                            sessions.add(session);
                        }
                        
                        mainHandler.post(() -> callback.onSuccess(sessions));
                    } else {
                        String message = jsonObject.getString("message");
                        mainHandler.post(() -> callback.onError(message));
                    }
                } catch (JSONException e) {
                    mainHandler.post(() -> callback.onError("解析數據錯誤: " + e.getMessage()));
                }
            }
        });
    }

    // 獲取特定會話的重複記錄
    public void getExerciseRepetitions(int sessionId, ApiCallback<List<ExerciseRepetition>> callback) {
        String url = BASE_URL + "?action=get_exercise_repetitions&session_id=" + sessionId;
        Request request = new Request.Builder()
                .url(url)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                try {
                    JSONObject jsonObject = new JSONObject(responseBody);
                    boolean success = jsonObject.getBoolean("success");
                    
                    if (success) {
                        JSONArray dataArray = jsonObject.getJSONArray("data");
                        List<ExerciseRepetition> repetitions = new ArrayList<>();
                        
                        for (int i = 0; i < dataArray.length(); i++) {
                            JSONObject item = dataArray.getJSONObject(i);
                            ExerciseRepetition repetition = new ExerciseRepetition(
                                item.getInt("repetitions_id"),
                                item.getInt("session_id"),
                                item.getInt("rep_number"),
                                item.getString("assessment"),
                                (float) item.getDouble("speed")
                            );
                            repetitions.add(repetition);
                        }
                        
                        mainHandler.post(() -> callback.onSuccess(repetitions));
                    } else {
                        String message = jsonObject.getString("message");
                        mainHandler.post(() -> callback.onError(message));
                    }
                } catch (JSONException e) {
                    mainHandler.post(() -> callback.onError("解析數據錯誤: " + e.getMessage()));
                }
            }
        });
    }

    // 搜索運動會話
    public void searchSessions(Integer exerciseTypeId, String dateFrom, String dateTo, ApiCallback<List<ExerciseSession>> callback) {
        StringBuilder urlBuilder = new StringBuilder(BASE_URL + "?action=search_sessions");
        
        if (exerciseTypeId != null) {
            urlBuilder.append("&exercise_type_id=").append(exerciseTypeId);
        }
        if (dateFrom != null && !dateFrom.isEmpty()) {
            urlBuilder.append("&date_from=").append(dateFrom);
        }
        if (dateTo != null && !dateTo.isEmpty()) {
            urlBuilder.append("&date_to=").append(dateTo);
        }
        
        Request request = new Request.Builder()
                .url(urlBuilder.toString())
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                try {
                    JSONObject jsonObject = new JSONObject(responseBody);
                    boolean success = jsonObject.getBoolean("success");
                    
                    if (success) {
                        JSONArray dataArray = jsonObject.getJSONArray("data");
                        List<ExerciseSession> sessions = new ArrayList<>();
                        
                        for (int i = 0; i < dataArray.length(); i++) {
                            JSONObject item = dataArray.getJSONObject(i);
                            ExerciseSession session = new ExerciseSession(
                                item.getInt("id"),
                                item.getInt("exercise_type_id"),
                                item.getString("date"),
                                item.optString("note", ""),
                                item.getString("exercise_name"),
                                item.getString("exercise_description")
                            );
                            sessions.add(session);
                        }
                        
                        mainHandler.post(() -> callback.onSuccess(sessions));
                    } else {
                        String message = jsonObject.getString("message");
                        mainHandler.post(() -> callback.onError(message));
                    }
                } catch (JSONException e) {
                    mainHandler.post(() -> callback.onError("解析數據錯誤: " + e.getMessage()));
                }
            }
        });
    }
}