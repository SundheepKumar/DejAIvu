package com.dejaivu.app.core;

import android.content.Context;
import android.content.res.ColorStateList;

import androidx.core.content.ContextCompat;

import com.dejaivu.app.R;

public class AccentUtil {
    public static int getAccent(Context ctx) {
        int def = ContextCompat.getColor(ctx, R.color.accent_default);
        return Prefs.getAccentColor(ctx, def);
    }

    public static ColorStateList navColorStateList(Context ctx) {
        int accent = getAccent(ctx);
        int unselected = ContextCompat.getColor(ctx, R.color.md_theme_secondary);
        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{-android.R.attr.state_checked}
        };
        int[] colors = new int[]{accent, unselected};
        return new ColorStateList(states, colors);
    }
}
