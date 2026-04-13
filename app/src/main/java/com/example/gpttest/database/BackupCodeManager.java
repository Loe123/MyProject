package com.example.gpttest.database;

import android.content.Context;
import android.content.SharedPreferences;

import java.security.SecureRandom;

public final class BackupCodeManager {
    private static final String PREFS_NAME = "backup_prefs";
    private static final String KEY_BACKUP_CODE = "backup_code";
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 8;

    private BackupCodeManager() {
    }

    public static String getOrCreateBackupCode(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String backupCode = preferences.getString(KEY_BACKUP_CODE, null);
        if (backupCode == null || backupCode.trim().isEmpty()) {
            backupCode = generateBackupCode();
            preferences.edit().putString(KEY_BACKUP_CODE, backupCode).apply();
        }
        return backupCode;
    }

    public static void saveBackupCode(Context context, String backupCode) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BACKUP_CODE, backupCode)
            .apply();
    }

    private static String generateBackupCode() {
        SecureRandom random = new SecureRandom();
        StringBuilder builder = new StringBuilder(CODE_LENGTH);
        for (int index = 0; index < CODE_LENGTH; index++) {
            builder.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
        }
        return builder.toString();
    }
}