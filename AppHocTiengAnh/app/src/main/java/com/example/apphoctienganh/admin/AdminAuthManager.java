package com.example.apphoctienganh.admin;

import android.content.Context;
import android.content.SharedPreferences;

public class AdminAuthManager {

    private static final String ADMIN_PREFS = "AdminPrefs";
    private static final String KEY_IS_ADMIN_LOGGED_IN = "isAdminLoggedIn";
    private static final String KEY_ADMIN_LOGIN_TIME = "adminLoginTime";
    private static final String KEY_ADMIN_USERNAME = "adminUsername";

    // Admin session expires after 2 hours
    private static final long SESSION_EXPIRY = 2 * 60 * 60 * 1000L;

    private static AdminAuthManager instance;
    private SharedPreferences adminPrefs;

    private AdminAuthManager(Context context) {
        adminPrefs = context.getSharedPreferences(ADMIN_PREFS, Context.MODE_PRIVATE);
    }

    public static synchronized AdminAuthManager getInstance(Context context) {
        if (instance == null) {
            instance = new AdminAuthManager(context.getApplicationContext());
        }
        return instance;
    }

    /**
     * Kiểm tra xem admin có đang đăng nhập hay không
     */
    public boolean isAdminLoggedIn() {
        boolean loggedIn = adminPrefs.getBoolean(KEY_IS_ADMIN_LOGGED_IN, false);
        long loginTime = adminPrefs.getLong(KEY_ADMIN_LOGIN_TIME, 0);
        long currentTime = System.currentTimeMillis();

        if (loggedIn && (currentTime - loginTime) < SESSION_EXPIRY) {
            return true;
        } else if (loggedIn) {
            // Session hết hạn, xóa thông tin đăng nhập
            clearAdminSession();
        }

        return false;
    }

    /**
     * Lưu session admin khi đăng nhập thành công
     */
    public void saveAdminSession(String username) {
        SharedPreferences.Editor editor = adminPrefs.edit();
        editor.putBoolean(KEY_IS_ADMIN_LOGGED_IN, true);
        editor.putLong(KEY_ADMIN_LOGIN_TIME, System.currentTimeMillis());
        editor.putString(KEY_ADMIN_USERNAME, username);
        editor.apply();
    }

    /**
     * Xóa session admin khi đăng xuất
     */
    public void clearAdminSession() {
        SharedPreferences.Editor editor = adminPrefs.edit();
        editor.clear();
        editor.apply();
    }

    /**
     * Lấy tên admin đang đăng nhập
     */
    public String getLoggedInAdminUsername() {
        if (isAdminLoggedIn()) {
            return adminPrefs.getString(KEY_ADMIN_USERNAME, "");
        }
        return null;
    }

    /**
     * Kiểm tra thời gian còn lại của session
     */
    public long getSessionTimeRemaining() {
        if (!isAdminLoggedIn()) {
            return 0;
        }

        long loginTime = adminPrefs.getLong(KEY_ADMIN_LOGIN_TIME, 0);
        long currentTime = System.currentTimeMillis();
        long timeElapsed = currentTime - loginTime;

        return Math.max(0, SESSION_EXPIRY - timeElapsed);
    }

    /**
     * Gia hạn session admin
     */
    public void refreshAdminSession() {
        if (isAdminLoggedIn()) {
            SharedPreferences.Editor editor = adminPrefs.edit();
            editor.putLong(KEY_ADMIN_LOGIN_TIME, System.currentTimeMillis());
            editor.apply();
        }
    }
}
