package com.florea_gabriel.florea_gabriel_proiect;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CalendarActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private TextView tvSelectedDate;
    private TimePicker timePicker;
    private Spinner spinnerConsultation;
    private EditText etAppointmentNote;
    private TextView tvAppointments;
    private SharedPreferences prefs;

    private long selectedDateMillis = System.currentTimeMillis();
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    private static final String[] CONSULTATION_TYPES = {
            "Consultație oftalmologie", "Consultație neurologie", "Consultație recuperare",
            "Terapie ocupațională", "Ședință kinetoterapie", "Evaluare audiologie", "Altele"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Programări");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        prefs = getSharedPreferences("AsistViz", MODE_PRIVATE);

        bindViews();
        setupSpinner();
        setupCalendar();
        setupSaveButton();
        displaySavedAppointments();
    }

    private void bindViews() {
        calendarView = findViewById(R.id.calendarView);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        timePicker = findViewById(R.id.timePicker);
        spinnerConsultation = findViewById(R.id.spinnerConsultation);
        etAppointmentNote = findViewById(R.id.etAppointmentNote);
        tvAppointments = findViewById(R.id.tvAppointments);
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, CONSULTATION_TYPES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerConsultation.setAdapter(adapter);
    }

    private void setupCalendar() {
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            Calendar cal = Calendar.getInstance();
            cal.set(year, month, dayOfMonth);
            selectedDateMillis = cal.getTimeInMillis();
            String dateStr = DATE_FORMAT.format(new Date(selectedDateMillis));
            tvSelectedDate.setText("Data selectată: " + dateStr);
            tvSelectedDate.setContentDescription("Data selectată este " + dayOfMonth + " " + getMonthName(month) + " " + year);
        });
    }

    private String getMonthName(int month) {
        String[] months = {"Ianuarie", "Februarie", "Martie", "Aprilie", "Mai", "Iunie",
                "Iulie", "August", "Septembrie", "Octombrie", "Noiembrie", "Decembrie"};
        return months[month];
    }

    private void setupSaveButton() {
        Button btnSave = findViewById(R.id.btnSaveAppointment);
        btnSave.setOnClickListener(v -> saveAppointment());
    }

    private void saveAppointment() {
        String date = DATE_FORMAT.format(new Date(selectedDateMillis));
        int hour = timePicker.getHour();
        int minute = timePicker.getMinute();
        String time = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
        String type = spinnerConsultation.getSelectedItem().toString();
        String note = etAppointmentNote.getText().toString().trim();

        String appointment = date + " " + time + " - " + type + (note.isEmpty() ? "" : " (" + note + ")");

        Set<String> existing = prefs.getStringSet("appointments", new HashSet<>());
        Set<String> updated = new HashSet<>(existing);
        updated.add(appointment);

        prefs.edit().putStringSet("appointments", updated).apply();

        etAppointmentNote.setText("");
        displaySavedAppointments();
        Toast.makeText(this, "Programare salvată: " + date + " " + time, Toast.LENGTH_SHORT).show();
    }

    private void displaySavedAppointments() {
        Set<String> appointments = prefs.getStringSet("appointments", new HashSet<>());
        if (appointments.isEmpty()) {
            tvAppointments.setText("Nu există programări salvate.");
        } else {
            StringBuilder sb = new StringBuilder();
            List<String> sorted = new java.util.ArrayList<>(appointments);
            java.util.Collections.sort(sorted);
            for (String a : sorted) {
                sb.append("• ").append(a).append("\n");
            }
            tvAppointments.setText(sb.toString().trim());
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
