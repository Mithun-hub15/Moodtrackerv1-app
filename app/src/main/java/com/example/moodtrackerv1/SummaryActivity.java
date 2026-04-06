package com.example.moodtrackerv1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.List;

public class SummaryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_summary);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.summary_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<MoodRecord> moods = dbHelper.getAllMoods();

        int happy = 0, neutral = 0, sad = 0;
        for (MoodRecord m : moods) {
            String moodStr = m.getMood().toLowerCase();
            if (moodStr.contains("happy")) happy++;
            else if (moodStr.contains("neutral")) neutral++;
            else if (moodStr.contains("sad")) sad++;
        }

        int total = moods.size();
        updateUI(R.id.happyCountText, R.id.happyProgress, "Happy", happy, total);
        updateUI(R.id.neutralCountText, R.id.neutralProgress, "Neutral", neutral, total);
        updateUI(R.id.sadCountText, R.id.sadProgress, "Sad", sad, total);

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());
    }

    private void updateUI(int textId, int progressId, String label, int count, int total) {
        TextView textView = findViewById(textId);
        ProgressBar progressBar = findViewById(progressId);
        
        textView.setText(label + ": " + count);
        if (total > 0) {
            int percentage = (count * 100) / total;
            progressBar.setProgress(percentage);
        } else {
            progressBar.setProgress(0);
        }
    }
}
