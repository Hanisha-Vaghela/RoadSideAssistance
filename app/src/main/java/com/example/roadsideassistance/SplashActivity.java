package com.example.roadsideassistance;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 2500; // 2.5 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Hide ActionBar if present
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Initialize Views
        LinearLayout brandingContainer = findViewById(R.id.branding_container);
        TextView tvTagline = findViewById(R.id.tv_tagline);

        // Load and start main branding animation
        Animation splashAnim = AnimationUtils.loadAnimation(this, R.anim.splash_anim);
        brandingContainer.startAnimation(splashAnim);

        // Subtle slide-up fade for the tagline using ViewPropertyAnimator
        tvTagline.setAlpha(0f);
        tvTagline.setTranslationY(20f);
        tvTagline.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(800)
                .setStartDelay(400)
                .start();

        // Navigate to MainActivity after delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Replace MainActivity.class with LoginActivity.class if authentication comes first
            Intent intent = new Intent(SplashActivity.this, SignupActivity.class);
            startActivity(intent);

            // Smooth crossfade transition between activities
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish(); // Prevent user from pressing Back to return to Splash screen
        }, SPLASH_DURATION);
    }
}