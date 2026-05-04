package com.florea_gabriel.florea_gabriel_proiect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        prefs = getSharedPreferences("AsistViz", MODE_PRIVATE);

        initTTS();
        setupButtons();
        updateWelcomeMessage();
    }

    private void initTTS() {
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("ro", "RO"));
                ttsReady = true;
                boolean voiceEnabled = prefs.getBoolean("voice_feedback", true);
                if (voiceEnabled) {
                    speak("Bun venit în AsistViz. Aplicație de asistență pentru persoane nevăzătoare.");
                }
            }
        });
    }

    private void speak(String text) {
        if (ttsReady && prefs.getBoolean("voice_feedback", true)) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    private void setupButtons() {
        Button btnLocations = findViewById(R.id.btnLocations);
        Button btnResources = findViewById(R.id.btnResources);
        Button btnStats = findViewById(R.id.btnStats);
        Button btnCalendar = findViewById(R.id.btnCalendar);
        Button btnSettings = findViewById(R.id.btnSettings);

        btnLocations.setOnClickListener(v -> {
            speak("Deschid harta cu locații accesibile.");
            startActivity(new Intent(this, LocationsActivity.class));
        });

        btnResources.setOnClickListener(v -> {
            speak("Deschid resursele: ghiduri și pagini web utile.");
            startActivity(new Intent(this, ResourcesActivity.class));
        });

        btnStats.setOnClickListener(v -> {
            speak("Deschid statisticile aplicației.");
            startActivity(new Intent(this, StatsActivity.class));
        });

        btnCalendar.setOnClickListener(v -> {
            speak("Deschid calendarul pentru programări.");
            startActivity(new Intent(this, CalendarActivity.class));
        });

        btnSettings.setOnClickListener(v -> {
            speak("Deschid setările aplicației.");
            startActivity(new Intent(this, SettingsActivity.class));
        });
    }

    private void updateWelcomeMessage() {
        TextView tvWelcome = findViewById(R.id.tvWelcome);
        String name = prefs.getString("user_name", "");
        if (!name.isEmpty()) {
            tvWelcome.setText("Bun venit, " + name + "!");
        } else {
            tvWelcome.setText("Bun venit! Configurați setările pentru o experiență personalizată.");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateWelcomeMessage();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
