package com.florea_gabriel.florea_gabriel_proiect;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class StatsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private BarChartView barChart;
    private TextView tvStatsDetail;

    private static final String[] CATEGORIES = {"Sanatate", "Educatie", "Transport", "Asistenta", "Recreere"};
    private static final String[] CATEGORY_LABELS = {"Sănătate", "Educație", "Transport", "Asistență", "Recreere"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Statistici");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        barChart = findViewById(R.id.barChart);
        tvStatsDetail = findViewById(R.id.tvStatsDetail);

        Button btnRefresh = findViewById(R.id.btnRefreshStats);
        btnRefresh.setOnClickListener(v -> loadStats());

        loadStats();
    }

    private void loadStats() {
        List<String> labels = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        StringBuilder detail = new StringBuilder();

        int total = 0;
        for (int i = 0; i < CATEGORIES.length; i++) {
            int count = dbHelper.getLocationCountByCategory(CATEGORIES[i]);
            labels.add(CATEGORY_LABELS[i]);
            values.add(count);
            total += count;
            detail.append("• ").append(CATEGORY_LABELS[i]).append(": ").append(count).append(" locații\n");
        }

        // Adăugăm și totalul
        int allCount = dbHelper.getAllLocations().size();
        detail.append("\nTotal locații înregistrate: ").append(allCount);
        detail.append("\nLocații în categoriile principale: ").append(total);

        barChart.setData(labels, values);
        tvStatsDetail.setText(detail.toString());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
