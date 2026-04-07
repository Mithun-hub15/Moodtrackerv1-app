package com.example.moodtrackerv1;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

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

        setupWeeklyActivityChart(moods);
        setupDistribution(moods);

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());
    }

    private void setupWeeklyActivityChart(List<MoodRecord> moods) {
        LinearLayout chartContainer = findViewById(R.id.chartContainer);
        LinearLayout labelsContainer = findViewById(R.id.daysLabelContainer);
        chartContainer.removeAllViews();
        labelsContainer.removeAllViews();

        int[] totalCounts = new int[7];
        int[][] moodTypeCounts = new int[7][3]; // 0: Happy, 1: Neutral, 2: Sad
        String[] days = new String[7];
        
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat dayFormat = new SimpleDateFormat("E", Locale.getDefault());
        
        for (int i = 6; i >= 0; i--) {
            Calendar dayCal = (Calendar) cal.clone();
            dayCal.add(Calendar.DAY_OF_YEAR, -i);
            days[6 - i] = dayFormat.format(dayCal.getTime());
        }

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        long now = System.currentTimeMillis();
        long dayInMillis = 24 * 60 * 60 * 1000L;
        long sevenDaysAgo = now - (7 * dayInMillis);

        for (MoodRecord m : moods) {
            try {
                Date moodDate = sdf.parse(m.getDate());
                if (moodDate != null) {
                    long time = moodDate.getTime();
                    if (time >= sevenDaysAgo) {
                        int daysDiff = (int) ((now - time) / dayInMillis);
                        if (daysDiff >= 0 && daysDiff < 7) {
                            int dayIdx = 6 - daysDiff;
                            totalCounts[dayIdx]++;
                            
                            String moodStr = m.getMood().toLowerCase();
                            if (moodStr.contains("happy")) moodTypeCounts[dayIdx][0]++;
                            else if (moodStr.contains("neutral")) moodTypeCounts[dayIdx][1]++;
                            else if (moodStr.contains("sad")) moodTypeCounts[dayIdx][2]++;
                        }
                    }
                }
            } catch (Exception ignored) {}
        }

        int max = 0;
        for (int count : totalCounts) if (count > max) max = count;
        if (max == 0) max = 1;

        for (int i = 0; i < 7; i++) {
            // Determine dominant color for the day
            int color = 0xFFBB86FC; // Default Lavender
            int h = moodTypeCounts[i][0];
            int n = moodTypeCounts[i][1];
            int s = moodTypeCounts[i][2];
            
            if (h >= n && h >= s && h > 0) color = 0xFFBB86FC; // Lavender for Happy
            else if (n >= h && n >= s && n > 0) color = 0xFFFFE082; // Gentle Amber/Yellow for Neutral
            else if (s > 0) color = 0xFF90A4AE; // Calm Blue Grey for Sad

            addBar(chartContainer, totalCounts[i], max, color);
            addLabel(labelsContainer, days[i]);
        }
    }

    private void setupDistribution(List<MoodRecord> moods) {
        int happy = 0, neutral = 0, sad = 0;
        for (MoodRecord m : moods) {
            String moodStr = m.getMood().toLowerCase();
            if (moodStr.contains("happy")) happy++;
            else if (moodStr.contains("neutral")) neutral++;
            else if (moodStr.contains("sad")) sad++;
        }

        int total = moods.size();
        ((TextView)findViewById(R.id.totalCountText)).setText("Total Records: " + total);
        
        // Match distribution colors with chart colors
        updateUI(R.id.happyPercentText, R.id.happyProgress, happy, total, 0xFFBB86FC);
        updateUI(R.id.neutralPercentText, R.id.neutralProgress, neutral, total, 0xFFFFE082);
        updateUI(R.id.sadPercentText, R.id.sadProgress, sad, total, 0xFF90A4AE);
    }

    private void updateUI(int percentTextId, int progressId, int count, int total, int color) {
        TextView percentText = findViewById(percentTextId);
        ProgressBar progressBar = findViewById(progressId);
        
        progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(color));
        
        if (total > 0) {
            int percentage = (count * 100) / total;
            percentText.setText(percentage + "%");
            progressBar.setProgress(percentage);
        } else {
            percentText.setText("0%");
            progressBar.setProgress(0);
        }
    }

    private void addBar(LinearLayout container, int value, int max, int color) {
        View bar = new View(this);
        int maxHeightDp = 100;
        int barHeightDp = (value * maxHeightDp) / max;
        if (barHeightDp < 4) barHeightDp = 4;

        float density = getResources().getDisplayMetrics().density;
        int heightPx = Math.round((float) barHeightDp * density);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, heightPx, 1);
        params.setMargins(Math.round(8 * density), 0, Math.round(8 * density), 0);
        bar.setLayoutParams(params);
        
        android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
        shape.setCornerRadius(10 * density);
        shape.setColor(color);
        bar.setBackground(shape);
        
        container.addView(bar);
    }

    private void addLabel(LinearLayout container, String text) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextColor(0xFFA0A0A0);
        label.setTextSize(10);
        label.setGravity(Gravity.CENTER);
        label.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        container.addView(label);
    }
}
