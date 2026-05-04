package com.florea_gabriel.florea_gabriel_proiect;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private Switch switchVoiceFeedback;
    private Switch switchVibration;
    private Switch switchHighContrast;
    private ProgressBar progressSpeechSpeed;
    private TextView tvSpeedValue;
    private RatingBar ratingApp;
    private TextView tvRatingValue;
    private EditText etUserName;
    private Spinner spinnerCity;
    private int currentSpeed = 50;

    private static final String[] CITIES = {"București", "Cluj-Napoca", "Timișoara", "Iași", "Constanța", "Brașov", "Galați", "Craiova"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Setări");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        prefs = getSharedPreferences("AsistViz", MODE_PRIVATE);

        bindViews();
        setupSpinner();
        loadSettings();
        setupListeners();
    }

    private void bindViews() {
        switchVoiceFeedback = findViewById(R.id.switchVoiceFeedback);
        switchVibration = findViewById(R.id.switchVibration);
        switchHighContrast = findViewById(R.id.switchHighContrast);
        progressSpeechSpeed = findViewById(R.id.progressSpeechSpeed);
        tvSpeedValue = findViewById(R.id.tvSpeedValue);
        ratingApp = findViewById(R.id.ratingApp);
        tvRatingValue = findViewById(R.id.tvRatingValue);
        etUserName = findViewById(R.id.etUserName);
        spinnerCity = findViewById(R.id.spinnerCity);
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, CITIES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCity.setAdapter(adapter);
    }

    private void loadSettings() {
        switchVoiceFeedback.setChecked(prefs.getBoolean("voice_feedback", true));
        switchVibration.setChecked(prefs.getBoolean("vibration", true));
        switchHighContrast.setChecked(prefs.getBoolean("high_contrast", false));

        currentSpeed = prefs.getInt("speech_speed", 50);
        progressSpeechSpeed.setProgress(currentSpeed);
        updateSpeedLabel();

        float rating = prefs.getFloat("app_rating", 0f);
        ratingApp.setRating(rating);
        updateRatingLabel(rating);

        String name = prefs.getString("user_name", "");
        etUserName.setText(name);

        String city = prefs.getString("user_city", "București");
        for (int i = 0; i < CITIES.length; i++) {
            if (CITIES[i].equals(city)) {
                spinnerCity.setSelection(i);
                break;
            }
        }
    }

    private void setupListeners() {
        Button btnSpeedDown = findViewById(R.id.btnSpeedDown);
        Button btnSpeedUp = findViewById(R.id.btnSpeedUp);
        Button btnSave = findViewById(R.id.btnSaveSettings);

        btnSpeedDown.setOnClickListener(v -> {
            if (currentSpeed > 10) {
                currentSpeed -= 10;
                progressSpeechSpeed.setProgress(currentSpeed);
                updateSpeedLabel();
            }
        });

        btnSpeedUp.setOnClickListener(v -> {
            if (currentSpeed < 100) {
                currentSpeed += 10;
                progressSpeechSpeed.setProgress(currentSpeed);
                updateSpeedLabel();
            }
        });

        ratingApp.setOnRatingBarChangeListener((bar, rating, fromUser) -> {
            if (fromUser) updateRatingLabel(rating);
        });

        btnSave.setOnClickListener(v -> saveSettings());
    }

    private void updateSpeedLabel() {
        String label;
        if (currentSpeed <= 20) label = "Foarte Lent";
        else if (currentSpeed <= 40) label = "Lent";
        else if (currentSpeed <= 60) label = "Normală";
        else if (currentSpeed <= 80) label = "Rapid";
        else label = "Foarte Rapid";
        tvSpeedValue.setText("Viteză: " + label + " (" + currentSpeed + "%)");
    }

    private void updateRatingLabel(float rating) {
        if (rating == 0) tvRatingValue.setText("Neevaluat");
        else if (rating <= 1) tvRatingValue.setText("Slab - " + (int) rating + " stea");
        else if (rating <= 2) tvRatingValue.setText("Acceptabil - " + (int) rating + " stele");
        else if (rating <= 3) tvRatingValue.setText("Bun - " + (int) rating + " stele");
        else if (rating <= 4) tvRatingValue.setText("Foarte bun - " + (int) rating + " stele");
        else tvRatingValue.setText("Excelent - " + (int) rating + " stele");
    }

    private void saveSettings() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("voice_feedback", switchVoiceFeedback.isChecked());
        editor.putBoolean("vibration", switchVibration.isChecked());
        editor.putBoolean("high_contrast", switchHighContrast.isChecked());
        editor.putInt("speech_speed", currentSpeed);
        editor.putFloat("app_rating", ratingApp.getRating());
        editor.putString("user_name", etUserName.getText().toString().trim());
        editor.putString("user_city", spinnerCity.getSelectedItem().toString());
        editor.apply();

        Toast.makeText(this, "Setări salvate cu succes!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
