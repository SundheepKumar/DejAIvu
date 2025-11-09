package com.dejaivu.app.core;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String PREFS = "settings";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_ACCENT = "accent_color";
    private static final String KEY_NOTIFICATIONS = "notifications";
    private static final String KEY_PRIVACY = "privacy";

    public static boolean isDarkMode(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_DARK_MODE, false);
    }

    public static void setDarkMode(Context ctx, boolean enabled) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    public static int getAccentColor(Context ctx, int defColor) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getInt(KEY_ACCENT, defColor);
    }

    public static void setAccentColor(Context ctx, int color) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_ACCENT, color).apply();
    }

    public static boolean isNotificationsEnabled(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_NOTIFICATIONS, true);
    }

    public static void setNotificationsEnabled(Context ctx, boolean enabled) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply();
    }

    public static boolean isPrivacyEnabled(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_PRIVACY, false);
    }

    public static void setPrivacyEnabled(Context ctx, boolean enabled) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_PRIVACY, enabled).apply();
    }
}
