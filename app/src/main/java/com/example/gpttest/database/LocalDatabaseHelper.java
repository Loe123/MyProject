package com.example.gpttest.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LocalDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "exercise_offline.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_EXERCISE_TYPES = "exercise_types";
    private static final String TABLE_SESSIONS = "exercise_sessions";
    private static final String TABLE_REPETITIONS = "exercise_repetitions";

    public LocalDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_EXERCISE_TYPES + " (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT NOT NULL UNIQUE, " +
            "description TEXT DEFAULT ''" +
            ")");

        db.execSQL("CREATE TABLE " + TABLE_SESSIONS + " (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "exercise_type_id INTEGER NOT NULL, " +
            "date TEXT NOT NULL, " +
            "note TEXT DEFAULT '', " +
            "FOREIGN KEY(exercise_type_id) REFERENCES " + TABLE_EXERCISE_TYPES + "(id)" +
            ")");

        db.execSQL("CREATE TABLE " + TABLE_REPETITIONS + " (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "session_id INTEGER NOT NULL, " +
            "rep_number INTEGER NOT NULL, " +
            "assessment TEXT DEFAULT '', " +
            "speed REAL DEFAULT 0, " +
            "FOREIGN KEY(session_id) REFERENCES " + TABLE_SESSIONS + "(id)" +
            ")");

        seedExerciseTypes(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REPETITIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SESSIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXERCISE_TYPES);
        onCreate(db);
    }

    private void seedExerciseTypes(SQLiteDatabase db) {
        insertExerciseType(db, "伏地挺身", "上半身肌力訓練");
        insertExerciseType(db, "肩部運動", "肩部抬舉訓練");
    }

    private long insertExerciseType(SQLiteDatabase db, String name, String description) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("description", description == null ? "" : description);
        return db.insertWithOnConflict(TABLE_EXERCISE_TYPES, null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public List<ExerciseType> getExerciseTypes() {
        List<ExerciseType> types = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT id, name, description FROM " + TABLE_EXERCISE_TYPES + " ORDER BY name", null)) {
            while (cursor.moveToNext()) {
                types.add(new ExerciseType(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2)
                ));
            }
        }
        return types;
    }

    public List<ExerciseSession> getExerciseSessions() {
        return getExerciseSessionsByType(null);
    }

    public List<ExerciseSession> getExerciseSessionsByType(Integer exerciseTypeId) {
        List<ExerciseSession> sessions = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        StringBuilder query = new StringBuilder(
            "SELECT es.id, es.exercise_type_id, es.date, es.note, et.name, et.description " +
            "FROM " + TABLE_SESSIONS + " es " +
            "JOIN " + TABLE_EXERCISE_TYPES + " et ON es.exercise_type_id = et.id"
        );
        String[] args = null;
        if (exerciseTypeId != null) {
            query.append(" WHERE es.exercise_type_id = ?");
            args = new String[]{String.valueOf(exerciseTypeId)};
        }
        query.append(" ORDER BY es.date DESC");

        try (Cursor cursor = db.rawQuery(query.toString(), args)) {
            while (cursor.moveToNext()) {
                ExerciseSession session = new ExerciseSession(
                    cursor.getInt(0),
                    cursor.getInt(1),
                    cursor.getString(2),
                    cursor.getString(3)
                );
                session.setExerciseName(cursor.getString(4));
                session.setExerciseDescription(cursor.getString(5));
                sessions.add(session);
            }
        } 
        return sessions;
    }

    public List<ExerciseRepetition> getExerciseRepetitions(int sessionId) {
        List<ExerciseRepetition> repetitions = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
            "SELECT id, session_id, rep_number, assessment, speed FROM " + TABLE_REPETITIONS + " WHERE session_id = ? ORDER BY rep_number",
            new String[]{String.valueOf(sessionId)}
        )) {
            while (cursor.moveToNext()) {
                repetitions.add(new ExerciseRepetition(
                    cursor.getInt(0),
                    cursor.getInt(1),
                    cursor.getInt(2),
                    cursor.getString(3),
                    cursor.getFloat(4)
                ));
            }
        }
        return repetitions;
    }

    public int deleteAllTrainingData() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_REPETITIONS, null, null);
            int deletedSessions = db.delete(TABLE_SESSIONS, null, null);
            db.setTransactionSuccessful();
            return deletedSessions;
        } finally {
            db.endTransaction();
        }
    }

    public void saveTrainingRecord(String exerciseTypeKey, int repetitionCount) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            int typeId = ensureExerciseType(db, mapExerciseName(exerciseTypeKey), mapExerciseDescription(exerciseTypeKey));

            ContentValues sessionValues = new ContentValues();
            sessionValues.put("exercise_type_id", typeId);
            sessionValues.put("date", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
            sessionValues.put("note", "離線訓練資料，共 " + repetitionCount + " 次動作");
            long sessionId = db.insertOrThrow(TABLE_SESSIONS, null, sessionValues);

            for (int index = 1; index <= repetitionCount; index++) {
                ContentValues repetitionValues = new ContentValues();
                repetitionValues.put("session_id", sessionId);
                repetitionValues.put("rep_number", index);
                repetitionValues.put("assessment", "已完成");
                repetitionValues.put("speed", 0f);
                db.insertOrThrow(TABLE_REPETITIONS, null, repetitionValues);
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public void saveInferenceRecord(int exerciseTypeId, String exerciseTypeKey, String assessment, float speed) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            String exerciseName = mapExerciseNameById(exerciseTypeId, exerciseTypeKey);
            String exerciseDescription = mapExerciseDescriptionById(exerciseTypeId, exerciseTypeKey);
            int typeId = ensureExerciseType(db, exerciseName, exerciseDescription);

            ContentValues sessionValues = new ContentValues();
            sessionValues.put("exercise_type_id", typeId);
            sessionValues.put("date", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
            sessionValues.put("note", "模型分類結果");
            long sessionId = db.insertOrThrow(TABLE_SESSIONS, null, sessionValues);

            ContentValues repetitionValues = new ContentValues();
            repetitionValues.put("session_id", sessionId);
            repetitionValues.put("rep_number", 1);
            repetitionValues.put("assessment", assessment == null ? "" : assessment);
            repetitionValues.put("speed", speed);
            db.insertOrThrow(TABLE_REPETITIONS, null, repetitionValues);

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public void saveInferenceBatchRecord(int exerciseTypeId, String exerciseTypeKey, JSONArray batchResults) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            String exerciseName = mapExerciseNameById(exerciseTypeId, exerciseTypeKey);
            String exerciseDescription = mapExerciseDescriptionById(exerciseTypeId, exerciseTypeKey);
            int typeId = ensureExerciseType(db, exerciseName, exerciseDescription);

            ContentValues sessionValues = new ContentValues();
            sessionValues.put("exercise_type_id", typeId);
            sessionValues.put("date", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
            sessionValues.put("note", "模型分類結果");
            long sessionId = db.insertOrThrow(TABLE_SESSIONS, null, sessionValues);

            int inserted = 0;
            if (batchResults != null) {
                for (int i = 0; i < batchResults.length(); i++) {
                    JSONObject row = batchResults.optJSONObject(i);
                    if (row == null) {
                        continue;
                    }

                    int repNumber = row.optInt("rep_number", i + 1);
                    String assessment = row.optString("assessment", "");
                    float speed = (float) row.optDouble("speed", 0.0);

                    ContentValues repetitionValues = new ContentValues();
                    repetitionValues.put("session_id", sessionId);
                    repetitionValues.put("rep_number", repNumber);
                    repetitionValues.put("assessment", assessment);
                    repetitionValues.put("speed", speed);
                    db.insertOrThrow(TABLE_REPETITIONS, null, repetitionValues);
                    inserted++;
                }
            }

            if (inserted == 0) {
                // Backward compatibility fallback when server does not return batch_results.
                ContentValues repetitionValues = new ContentValues();
                repetitionValues.put("session_id", sessionId);
                repetitionValues.put("rep_number", 1);
                repetitionValues.put("assessment", "");
                repetitionValues.put("speed", 0f);
                db.insertOrThrow(TABLE_REPETITIONS, null, repetitionValues);
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private int ensureExerciseType(SQLiteDatabase db, String name, String description) {
        try (Cursor cursor = db.rawQuery("SELECT id FROM " + TABLE_EXERCISE_TYPES + " WHERE name = ?", new String[]{name})) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("description", description);
        return (int) db.insertOrThrow(TABLE_EXERCISE_TYPES, null, values);
    }

    private String mapExerciseName(String exerciseTypeKey) {
        if (exerciseTypeKey == null) {
            return "未知訓練";
        }
        switch (exerciseTypeKey.toLowerCase(Locale.ROOT)) {
            case "shoulder":
            case "shouder":
                return "肩部運動";
            case "pushup":
            default:
                return "伏地挺身";
        }
    }

    private String mapExerciseDescription(String exerciseTypeKey) {
        if (exerciseTypeKey == null) {
            return "";
        }
        switch (exerciseTypeKey.toLowerCase(Locale.ROOT)) {
            case "shoulder":
            case "shouder":
                return "肩部抬舉訓練";
            case "pushup":
            default:
                return "上半身肌力訓練";
        }
    }

    private String mapExerciseNameById(int exerciseTypeId, String exerciseTypeKey) {
        if (exerciseTypeId == 1) {
            return "肩部運動";
        }
        if (exerciseTypeId == 2) {
            return "二頭彎舉";
        }
        return mapExerciseName(exerciseTypeKey);
    }

    private String mapExerciseDescriptionById(int exerciseTypeId, String exerciseTypeKey) {
        if (exerciseTypeId == 1) {
            return "肩部抬舉訓練";
        }
        if (exerciseTypeId == 2) {
            return "二頭肌訓練";
        }
        return mapExerciseDescription(exerciseTypeKey);
    }

    public JSONObject buildBackupPayload(String backupCode) {
        JSONObject payload = new JSONObject();
        JSONArray sessionArray = new JSONArray();
        List<ExerciseSession> sessions = getExerciseSessions();
        try {
            payload.put("backup_code", backupCode);
            payload.put("description", "手機離線備份資料");

            for (ExerciseSession session : sessions) {
                JSONObject sessionObject = new JSONObject();
                sessionObject.put("date", session.getDate());
                sessionObject.put("note", session.getNote());
                sessionObject.put("exercise_name", session.getExerciseName());
                sessionObject.put("exercise_description", session.getExerciseDescription());

                JSONArray repetitionsArray = new JSONArray();
                for (ExerciseRepetition repetition : getExerciseRepetitions(session.getId())) {
                    JSONObject repetitionObject = new JSONObject();
                    repetitionObject.put("rep_number", repetition.getRepNumber());
                    repetitionObject.put("assessment", repetition.getAssessment());
                    repetitionObject.put("speed", repetition.getSpeed());
                    repetitionsArray.put(repetitionObject);
                }

                sessionObject.put("repetitions", repetitionsArray);
                sessionArray.put(sessionObject);
            }

            payload.put("sessions", sessionArray);
        } catch (Exception exception) {
            throw new IllegalStateException("建立備份資料失敗", exception);
        }
        return payload;
    }

    public void replaceWithBackupData(JSONObject backupResponse) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_REPETITIONS, null, null);
            db.delete(TABLE_SESSIONS, null, null);
            db.delete(TABLE_EXERCISE_TYPES, null, null);
            seedExerciseTypes(db);

            JSONArray sessions = backupResponse.getJSONArray("data");
            for (int index = 0; index < sessions.length(); index++) {
                JSONObject sessionObject = sessions.getJSONObject(index);
                int typeId = ensureExerciseType(
                    db,
                    sessionObject.optString("exercise_name", "未知訓練"),
                    sessionObject.optString("exercise_description", "")
                );

                ContentValues sessionValues = new ContentValues();
                sessionValues.put("exercise_type_id", typeId);
                sessionValues.put("date", sessionObject.optString("date", ""));
                sessionValues.put("note", sessionObject.optString("note", ""));
                long sessionId = db.insertOrThrow(TABLE_SESSIONS, null, sessionValues);

                JSONArray repetitions = sessionObject.optJSONArray("repetitions");
                if (repetitions == null) {
                    continue;
                }

                for (int repetitionIndex = 0; repetitionIndex < repetitions.length(); repetitionIndex++) {
                    JSONObject repetitionObject = repetitions.getJSONObject(repetitionIndex);
                    ContentValues repetitionValues = new ContentValues();
                    repetitionValues.put("session_id", sessionId);
                    repetitionValues.put("rep_number", repetitionObject.optInt("rep_number", repetitionIndex + 1));
                    repetitionValues.put("assessment", repetitionObject.optString("assessment", ""));
                    repetitionValues.put("speed", repetitionObject.optDouble("speed", 0));
                    db.insertOrThrow(TABLE_REPETITIONS, null, repetitionValues);
                }
            }

            db.setTransactionSuccessful();
        } catch (Exception exception) {
            throw new IllegalStateException("套用修復資料失敗", exception);
        } finally {
            db.endTransaction();
        }
    }
}