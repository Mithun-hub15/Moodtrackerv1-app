package com.example.moodtrackerv1;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ListView historyListView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);

        // Apply window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.history_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        historyListView = findViewById(R.id.historyListView);
        Button backBtn = findViewById(R.id.backBtn);
        Button clearBtn = findViewById(R.id.clearBtn);

        loadHistory();

        backBtn.setOnClickListener(v -> finish());
        
        clearBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Clear History")
                .setMessage("Are you sure you want to delete all mood records?")
                .setPositiveButton("Clear All", (dialog, which) -> {
                    dbHelper.clearAllMoods();
                    loadHistory();
                    Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
        });
    }

    private void loadHistory() {
        List<MoodRecord> moods = dbHelper.getAllMoods();

        ArrayAdapter<MoodRecord> adapter = new ArrayAdapter<MoodRecord>(this, 0, moods) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                if (convertView == null) {
                    convertView = getLayoutInflater().inflate(R.layout.item_mood, parent, false);
                }

                MoodRecord currentMood = getItem(position);
                if (currentMood != null) {
                    TextView moodText = convertView.findViewById(R.id.moodText);
                    TextView dateText = convertView.findViewById(R.id.dateText);
                    TextView noteText = convertView.findViewById(R.id.noteText);

                    moodText.setText(currentMood.getMood());
                    dateText.setText(currentMood.getDate());
                    noteText.setText(currentMood.getNote());
                    
                    // Style for dark mode
                    moodText.setTextColor(0xFFBB86FC);
                    dateText.setTextColor(0xFFA0A0A0);
                    noteText.setTextColor(0xFFE0E0E0);
                }

                return convertView;
            }
        };

        historyListView.setAdapter(adapter);
    }
}
