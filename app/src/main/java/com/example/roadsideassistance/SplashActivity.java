package com.example.roadsideassistance;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LinearInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends AppCompatActivity {

    private static final int CAR_START_DELAY = 300;  // wait 300 ms, then the car starts
    private static final int CAR_DURATION = 2000;    // car drives across in 2.4 seconds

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
        View car = findViewById(R.id.iv_car);

        // Load and start main branding animation
        Animation splashAnim = AnimationUtils.loadAnimation(this, R.anim.splash_anim);
        brandingContainer.startAnimation(splashAnim);

        // Car drives from the left edge of the screen to the right edge
        float screenWidth = getResources().getDisplayMetrics().widthPixels;
        car.setTranslationX(-screenWidth);      // start: outside the left edge
        car.animate()
                .translationX(screenWidth)      // end: outside the right edge
                .setDuration(CAR_DURATION)
                .setStartDelay(CAR_START_DELAY)
                .setInterpolator(new LinearInterpolator())
                .withEndAction(this::openNextScreen)   // car is gone -> go to next screen
                .start();
    }

    private void openNextScreen() {
        if (isFinishing() || isDestroyed()) return;

        // Logged-in users go to MainActivity, others go to LoginActivity
        Class<?> next = FirebaseAuth.getInstance().getCurrentUser() != null
                ? MainActivity.class : LoginActivity.class;
        startActivity(new Intent(SplashActivity.this, next));

        // Smooth crossfade transition between activities
//        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish(); // Prevent user from pressing Back to return to Splash screen
    }
}
