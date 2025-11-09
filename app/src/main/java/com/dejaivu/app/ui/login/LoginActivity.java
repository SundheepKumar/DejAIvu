package com.dejaivu.app.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.dejaivu.app.databinding.ActivityLoginBinding;
import com.dejaivu.app.ui.main.MainActivity;
import com.dejaivu.app.core.Prefs;
import com.dejaivu.app.core.ThemeManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        auth = FirebaseAuth.getInstance();

        FirebaseUser current = auth.getCurrentUser();
        if (current != null) {
            goToMain();
            return;
        }

        boolean dark = Prefs.isDarkMode(this);
        binding.switchTheme.setChecked(dark);
        binding.switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Prefs.setDarkMode(this, isChecked);
            ThemeManager.apply(this);
        });

        binding.tvForgot.setOnClickListener(v -> onForgotPassword());

        binding.btnLogin.setOnClickListener(this::onLoginClick);
        binding.tvSignup.setOnClickListener(v -> {
            Intent i = new Intent(this, SignUpActivity.class);
            startActivity(i);
        });
    }

    private void onLoginClick(View v) {
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString() : "";
        String pass = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(pass)) {
            Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }
        binding.btnLogin.setEnabled(false);
        auth.signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener(task -> {
                    binding.btnLogin.setEnabled(true);
                    if (task.isSuccessful()) {
                        goToMain();
                    } else {
                        Toast.makeText(this, String.valueOf(task.getException() != null ? task.getException().getMessage() : "Login failed"), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void onForgotPassword() {
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString() : "";
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Enter email to reset password", Toast.LENGTH_SHORT).show();
            return;
        }
        auth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Reset email sent", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, String.valueOf(task.getException() != null ? task.getException().getMessage() : "Failed to send reset email"), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void goToMain() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    
}
