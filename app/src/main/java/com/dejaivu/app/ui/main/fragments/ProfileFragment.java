package com.dejaivu.app.ui.main.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.dejaivu.app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import android.widget.TextView;
import android.widget.Button;
import android.content.Intent;
import com.dejaivu.app.ui.login.LoginActivity;
import com.dejaivu.app.core.Prefs;
import com.dejaivu.app.core.ThemeManager;
import androidx.core.content.ContextCompat;
import com.dejaivu.app.ui.main.MainActivity;
import android.widget.ImageView;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.TypedValue;

public class ProfileFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_profile, container, false);
        ImageView ivAvatar = v.findViewById(R.id.ivAvatar);
        TextView tvEmail = v.findViewById(R.id.tvEmail);
        Button btnLogout = v.findViewById(R.id.btnLogout);
        Button btnGreen = v.findViewById(R.id.btnAccentGreen);
        Button btnBlue = v.findViewById(R.id.btnAccentBlue);
        Button btnPurple = v.findViewById(R.id.btnAccentPurple);
        com.google.android.material.materialswitch.MaterialSwitch swNotif = v.findViewById(R.id.switchNotifications);
        com.google.android.material.materialswitch.MaterialSwitch swPrivacy = v.findViewById(R.id.switchPrivacy);
        com.google.android.material.materialswitch.MaterialSwitch swTheme = v.findViewById(R.id.switchThemeProfile);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String email = user.getEmail();
            tvEmail.setText(email);
            if (email != null && email.length() > 0) {
                char letter = Character.toUpperCase(email.charAt(0));
                ivAvatar.setImageBitmap(createLetterAvatar(letter));
            }
        } else {
            tvEmail.setText("Not signed in");
        }

        btnLogout.setOnClickListener(view -> {
            FirebaseAuth.getInstance().signOut();
            Intent i = new Intent(requireContext(), LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            requireActivity().finish();
        });

        View.OnClickListener setAccent = b -> {
            int color;
            if (b.getId() == R.id.btnAccentBlue) {
                color = ContextCompat.getColor(requireContext(), R.color.accent_blue);
            } else if (b.getId() == R.id.btnAccentPurple) {
                color = ContextCompat.getColor(requireContext(), R.color.accent_purple);
            } else {
                color = ContextCompat.getColor(requireContext(), R.color.accent_default);
            }
            Prefs.setAccentColor(requireContext(), color);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).applyAccent();
            }
        };
        btnGreen.setOnClickListener(setAccent);
        btnBlue.setOnClickListener(setAccent);
        btnPurple.setOnClickListener(setAccent);

        // Initialize switches from Prefs and set listeners
        boolean notif = Prefs.isNotificationsEnabled(requireContext());
        boolean privacy = Prefs.isPrivacyEnabled(requireContext());
        boolean dark = Prefs.isDarkMode(requireContext());
        swNotif.setChecked(notif);
        swPrivacy.setChecked(privacy);
        swTheme.setChecked(dark);
        swNotif.setOnCheckedChangeListener((buttonView, isChecked) -> Prefs.setNotificationsEnabled(requireContext(), isChecked));
        swPrivacy.setOnCheckedChangeListener((buttonView, isChecked) -> Prefs.setPrivacyEnabled(requireContext(), isChecked));
        swTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Prefs.setDarkMode(requireContext(), isChecked);
            ThemeManager.apply(requireContext());
        });

        return v;
    }

    private Bitmap createLetterAvatar(char letter) {
        int sizeDp = 96; // match layout size
        float density = requireContext().getResources().getDisplayMetrics().density;
        int sizePx = (int) (sizeDp * density);

        Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        // Resolve theme colors
        int bgColor = resolveAttrColor(com.google.android.material.R.attr.colorPrimary);
        int textColor = resolveAttrColor(com.google.android.material.R.attr.colorOnPrimary);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Draw circle background
        paint.setColor(bgColor);
        float radius = sizePx / 2f;
        canvas.drawCircle(radius, radius, radius, paint);

        // Draw letter
        paint.setColor(textColor);
        paint.setTextAlign(Paint.Align.LEFT);
        // Set text size to ~40% of diameter
        paint.setTextSize(sizePx * 0.45f);
        Rect bounds = new Rect();
        String s = String.valueOf(letter);
        paint.getTextBounds(s, 0, 1, bounds);
        float textWidth = paint.measureText(s);
        float textHeight = bounds.height();
        float x = (sizePx - textWidth) / 2f;
        float y = (sizePx + textHeight) / 2f;
        canvas.drawText(s, x, y, paint);

        return bmp;
    }

    private int resolveAttrColor(int attr) {
        TypedValue tv = new TypedValue();
        requireContext().getTheme().resolveAttribute(attr, tv, true);
        if (tv.resourceId != 0) {
            return ContextCompat.getColor(requireContext(), tv.resourceId);
        }
        return tv.data;
    }
}
