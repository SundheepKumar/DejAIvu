package com.dejaivu.app.core;

import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;

public class ThemeManager {
    public static void apply(Context context) {
        boolean dark = Prefs.isDarkMode(context);
        AppCompatDelegate.setDefaultNightMode(
                dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }
}
