package com.example.moodtrackerv1;

import android.content.Intent;
import android.os.Bundle;
gimport android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.snackbar.Snackbar;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RadioGroup moodGroup;
    private EditText noteInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        moodGroup = findViewById(R.id.moodGroup);
        noteInput = findViewById(R.id.noteInput);

        Button saveBtn = findViewById(R.id.saveBtn);
        Button historyBtn = findViewById(R.id.historyBtn);
        Button summaryBtn = findViewById(R.id.summaryBtn);

        // Subtle entry animation
        findViewById(R.id.main).setAlpha(0f);
        findViewById(R.id.main).animate().alpha(1f).setDuration(800);

        saveBtn.setOnClickListener(v -> {
            int selectedId = moodGroup.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Snackbar.make(v, "How are you feeling?", Snackbar.LENGTH_SHORT).show();
                return;
            }

            RadioButton selectedRadioButton = findViewById(selectedId);
            String mood = selectedRadioButton.getText().toString();
            String note = noteInput.getText().toString();
            String date = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(new Date());

            dbHelper.addMood(mood, note, date);
            
            Snackbar.make(v, "Mood logged. Take care!", Snackbar.LENGTH_SHORT)
                    .setBackgroundTint(0xFFBB86FC)
                    .setTextColor(0xFF000000)
                    .show();
            
            noteInput.setText("");
            moodGroup.clearCheck();
        });

        historyBtn.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        summaryBtn.setOnClickListener(v -> startActivity(new Intent(this, SummaryActivity.class)));
    }
}
