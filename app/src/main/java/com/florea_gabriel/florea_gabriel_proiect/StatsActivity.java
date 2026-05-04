package com.florea_gabriel.florea_gabriel_proiect;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StatsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private BarChartView barChart;
    private PieChartView pieChart;
    private TextView tvTotalCount;
    private TextView tvCategoryCount;
    private TextView tvTopCategory;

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
        pieChart = findViewById(R.id.pieChart);
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvCategoryCount = findViewById(R.id.tvCategoryCount);
        tvTopCategory = findViewById(R.id.tvTopCategory);

        barChart.setTitle("Locații pe Categorii");

        Button btnRefresh = findViewById(R.id.btnRefreshStats);
        btnRefresh.setOnClickListener(v -> loadStats());

        loadStats();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }

    private void loadStats() {
        Map<String, Integer> counts = dbHelper.getCategoryCounts();
        List<String> labels = new ArrayList<>();
        List<Integer> values = new ArrayList<>();

        int total = 0;
        String topCategory = "-";
        int topCount = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            labels.add(toRomanian(e.getKey()));
            values.add(e.getValue());
            total += e.getValue();
            if (e.getValue() > topCount) {
                topCount = e.getValue();
                topCategory = toRomanian(e.getKey());
            }
        }

        tvTotalCount.setText(String.valueOf(total));
        tvCategoryCount.setText(String.valueOf(counts.size()));
        tvTopCategory.setText(topCategory);

        barChart.setData(labels, values);
        pieChart.setData(labels, values);
    }

    /** Mapare nume categorii din DB (fără diacritice) la afișare cu diacritice. */
    private String toRomanian(String key) {
        if (key == null) return "-";
        switch (key) {
            case "Sanatate": return "Sănătate";
            case "Educatie": return "Educație";
            case "Asistenta": return "Asistență";
            case "Recreere": return "Recreere";
            case "Transport": return "Transport";
            case "Altele": return "Altele";
            default: return key;
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
