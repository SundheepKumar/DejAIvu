package com.dejaivu.app.ui.main;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.dejaivu.app.R;
import com.dejaivu.app.databinding.ActivityMainBinding;
import com.dejaivu.app.ui.main.fragments.ChatFragment;
import com.dejaivu.app.ui.main.fragments.HomeFragment;
import com.dejaivu.app.ui.main.fragments.LibraryFragment;
import com.dejaivu.app.ui.main.fragments.ProfileFragment;
import com.google.android.material.navigation.NavigationBarView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import android.content.Intent;
import com.dejaivu.app.ui.login.LoginActivity;
import com.dejaivu.app.core.AccentUtil;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
            return;
        }
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.bottomNav.setOnItemSelectedListener(onItemSelectedListener);
        int initial = savedInstanceState != null ? savedInstanceState.getInt("selected_nav", R.id.nav_home) : R.id.nav_home;
        binding.bottomNav.setSelectedItemId(initial);

        applyAccent();
    }

    private final NavigationBarView.OnItemSelectedListener onItemSelectedListener = item -> {
        Fragment f;
        int id = item.getItemId();
        if (id == R.id.nav_home) {
            f = new HomeFragment();
        } else if (id == R.id.nav_library) {
            f = new LibraryFragment();
        } else if (id == R.id.nav_chat) {
            f = new ChatFragment();
        } else {
            f = new ProfileFragment();
        }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, f)
                .commit();
        return true;
    };

    public void applyAccent() {
        binding.bottomNav.setItemIconTintList(AccentUtil.navColorStateList(this));
        binding.bottomNav.setItemTextColor(AccentUtil.navColorStateList(this));
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (binding != null && binding.bottomNav != null) {
            outState.putInt("selected_nav", binding.bottomNav.getSelectedItemId());
        }
    }
}
