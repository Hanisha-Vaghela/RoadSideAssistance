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

import com.google.firebase.auth.FirebaseAuth;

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

//        // Subtle slide-up fade for the tagline using ViewPropertyAnimator
//        tvTagline.setAlpha(0f);
//        tvTagline.setTranslationY(20f);
//        tvTagline.animate()
//                .alpha(1f)
//                .translationY(0f)
//                .setDuration(800) //milisec
//                .setStartDelay(400)  // wait 400 mili before starting
//                .start();

        // Navigate to MainActivity after delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Logged-in users go to MainActivity, others go to LoginActivity
            Class<?> next = FirebaseAuth.getInstance().getCurrentUser() != null
                    ? MainActivity.class : LoginActivity.class;
            Intent intent = new Intent(SplashActivity.this, next);
            startActivity(intent);

            // Smooth crossfade transition between activities
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish(); // Prevent user from pressing Back to return to Splash screen
        }, SPLASH_DURATION);
    }
}