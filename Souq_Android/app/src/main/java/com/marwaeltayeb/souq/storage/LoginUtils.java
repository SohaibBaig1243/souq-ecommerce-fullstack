package com.marwaeltayeb.souq.storage;

import android.content.Context;
import android.content.SharedPreferences;

import com.marwaeltayeb.souq.model.LoginApiResponse;
import com.marwaeltayeb.souq.model.User;

public class LoginUtils {

    private static final String SHARED_PREF_NAME = "shared_preference";
    private static final String ID = "id";
    private static final String NAME = "name";
    private static final String EMAIL = "email";
    private static final String PASSWORD = "password";
    private static final String TOKEN = "token";
    private static final String IS_ADMIN = "isAdmin";

    private static LoginUtils mInstance;
    private final Context mCtx;

    private LoginUtils(Context context) {
        // Always use application context to avoid memory leaks
        this.mCtx = context.getApplicationContext();
    }

    public static synchronized LoginUtils getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new LoginUtils(context);
        }
        return mInstance;
    }

    // ✅ Save user info when logging in (from API)
    public void saveUserInfo(LoginApiResponse response) {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        editor.putInt(ID, response.getId());
        editor.putString(NAME, response.getName());
        editor.putString(EMAIL, response.getEmail());
        editor.putString(PASSWORD, response.getPassword());
        editor.putString(TOKEN, response.getToken());
        editor.putBoolean(IS_ADMIN, response.isAdmin());
        editor.apply();
    }

    // ✅ Check if user is logged in
    public boolean isLoggedIn() {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        return sharedPreferences.getInt(ID, -1) != -1;
    }

    // ✅ Save user info manually (when updating or registering)
    public void saveUserInfo(User user) {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        editor.putInt(ID, user.getId());
        editor.putString(NAME, user.getName());
        editor.putString(EMAIL, user.getEmail());
        editor.putString(PASSWORD, user.getPassword());
        editor.putBoolean(IS_ADMIN, user.isAdmin());
        editor.apply();
    }

    // ✅ Retrieve current logged-in user info
    public User getUserInfo() {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        return new User(
                sharedPreferences.getInt(ID, -1),
                sharedPreferences.getString(NAME, ""),
                sharedPreferences.getString(EMAIL, ""),
                sharedPreferences.getString(PASSWORD, ""),
                sharedPreferences.getBoolean(IS_ADMIN, false)
        );
    }

    // ✅ Retrieve token for API requests
    public String getUserToken() {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        return sharedPreferences.getString(TOKEN, "");
    }

    // ✅ Clear all stored data (logout)
    public void clearAll() {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }
}
