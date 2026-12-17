package com.example.unistayy;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF = "UniStaySession";

    public static void saveSession(Context context, int userId, String name, String email, String role) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .edit()
                .putInt("user_id", userId)
                .putString("name", name != null ? name : "")
                .putString("email", email != null ? email : "")
                .putString("role", role != null ? role : "")
                .apply();
    }

    public static boolean isLoggedIn(Context context) {
        SharedPreferences p = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        return p.getInt("user_id", -1) != -1;
    }

    public static String getName(Context context) {
        return context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .getString("name", "UniStay User");
    }

    public static String getEmail(Context context) {
        return context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .getString("email", "");
    }

    public static String getRole(Context context) {
        return context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .getString("role", "");
    }

    public static int getUserID(Context context) {
        return context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .getInt("user_id", -1);
    }

    public static void logout(Context context) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply();
    }
}