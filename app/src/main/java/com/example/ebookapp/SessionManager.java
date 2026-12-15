package com.example.ebookapp;

import android.content.Context;
import android.content.SharedPreferences;

// Remembers the logged-in user with SharedPreferences, so the app
// does not ask for login every time it is opened.
public class SessionManager {

    private static final String PREF_NAME = "ebook_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROLE = "role";
    private static final String KEY_FONT_SIZE = "reader_font_size";
    private static final String KEY_NIGHT_MODE = "reader_night_mode";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(int userId, String email, String role) {
        prefs.edit()
                .putInt(KEY_USER_ID, userId)
                .putString(KEY_EMAIL, email)
                .putString(KEY_ROLE, role)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getString(KEY_EMAIL, null) != null;
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, "user");
    }

    // Reader settings from the Profile screen (Lab 8 SharedPreferences).
    public void saveReaderFontSize(float size) {
        prefs.edit().putFloat(KEY_FONT_SIZE, size).apply();
    }

    public float getReaderFontSize() {
        return prefs.getFloat(KEY_FONT_SIZE, 18f);
    }

    public void saveNightModeDefault(boolean night) {
        prefs.edit().putBoolean(KEY_NIGHT_MODE, night).apply();
    }

    public boolean isNightModeDefault() {
        return prefs.getBoolean(KEY_NIGHT_MODE, false);
    }

    public void clearSession() {
        prefs.edit()
                .remove(KEY_USER_ID)
                .remove(KEY_EMAIL)
                .remove(KEY_ROLE)
                .apply();
    }
}
