package com.dejaivu.app;

import android.app.Application;
import com.dejaivu.app.core.ThemeManager;
import com.google.firebase.FirebaseApp;

public class DejAIvuApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.apply(this);
        FirebaseApp.initializeApp(this);
    }
}
