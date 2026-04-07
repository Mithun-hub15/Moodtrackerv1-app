package com.example.moodtrackerv1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        MaterialButton startAppBtn = findViewById(R.id.startAppBtn);

        // Gentle fade-in animations
        findViewById(R.id.splash_logo).setAlpha(0f);
        findViewById(R.id.splash_title).setAlpha(0f);
        findViewById(R.id.splash_subtitle).setAlpha(0f);
        findViewById(R.id.team_names).setAlpha(0f);
        startAppBtn.setAlpha(0f);

        findViewById(R.id.splash_logo).animate().alpha(1f).setDuration(800).setStartDelay(200).start();
        findViewById(R.id.splash_title).animate().alpha(1f).setDuration(800).setStartDelay(400).start();
        findViewById(R.id.splash_subtitle).animate().alpha(1f).setDuration(800).setStartDelay(600).start();
        startAppBtn.animate().alpha(1f).setDuration(800).setStartDelay(1000).start();
        findViewById(R.id.team_names).animate().alpha(1f).setDuration(800).setStartDelay(1200).start();

        // Manual start instead of auto-timer
        startAppBtn.setOnClickListener(v -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }
}
