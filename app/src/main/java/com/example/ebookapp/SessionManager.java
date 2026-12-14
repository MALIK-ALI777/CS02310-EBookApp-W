package com.example.ebookapp;

import android.content.Context;
import android.content.SharedPreferences;

// Remembers the logged-in user with SharedPreferences, so the app
// does not ask for login every time it is opened.
public class SessionManager {

    private static final String PREF_NAME = "ebook_session";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROLE = "role";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String email, String role) {
        prefs.edit()
                .putString(KEY_EMAIL, email)
                .putString(KEY_ROLE, role)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getString(KEY_EMAIL, null) != null;
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, "user");
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }

    // Lab 3 only: remember the last registered account so login can check it.
    // In Lab 4 users are stored in the SQLite database instead.
    public void saveRegisteredUser(String name, String email, String password) {
        prefs.edit()
                .putString("reg_name", name)
                .putString("reg_email", email)
                .putString("reg_password", password)
                .apply();
    }

    public String getRegisteredEmail() {
        return prefs.getString("reg_email", null);
    }

    public String getRegisteredPassword() {
        return prefs.getString("reg_password", null);
    }
}
