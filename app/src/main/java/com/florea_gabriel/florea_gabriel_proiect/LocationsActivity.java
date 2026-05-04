package com.florea_gabriel.florea_gabriel_proiect;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;

public class LocationsActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private DatabaseHelper dbHelper;
    private FusedLocationProviderClient fusedLocationClient;
    private Location currentLocation;
    private Spinner spinnerCategory;
    private EditText etLocationName;
    private EditText etLocationDesc;

    private static final String TAG = "LocationsActivity";
    private static final int LOCATION_PERMISSION_REQUEST = 100;
    private static final String[] CATEGORIES = {"Toate", "Sanatate", "Educatie", "Transport", "Asistenta", "Recreere"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_locations);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Locații Accesibile");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        spinnerCategory = findViewById(R.id.spinnerCategory);
        etLocationName = findViewById(R.id.etLocationName);
        etLocationDesc = findViewById(R.id.etLocationDesc);

        setupCategorySpinner();

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        Button btnAdd = findViewById(R.id.btnAddLocation);
        btnAdd.setOnClickListener(v -> addCurrentLocation());
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, CATEGORIES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
        spinnerCategory.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                if (googleMap != null) loadMarkersForCategory(CATEGORIES[position]);
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        Log.d(TAG, "onMapReady apelat - harta este disponibila");
        Toast.makeText(this, "Harta incarcata cu succes!", Toast.LENGTH_SHORT).show();
        googleMap = map;
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setCompassEnabled(true);

        checkLocationPermission();
        loadMarkersForCategory("Toate");

        googleMap.setOnMarkerClickListener(marker -> {
            String title = marker.getTitle();
            String snippet = marker.getSnippet();
            Toast.makeText(this, title + ": " + snippet, Toast.LENGTH_LONG).show();
            return false;
        });
    }

    private void loadMarkersForCategory(String category) {
        googleMap.clear();
        List<LocationItem> locations;

        if ("Toate".equals(category)) {
            locations = dbHelper.getAllLocations();
        } else {
            locations = dbHelper.getLocationsByCategory(category);
        }

        float[] categoryColors = {
                BitmapDescriptorFactory.HUE_RED,
                BitmapDescriptorFactory.HUE_BLUE,
                BitmapDescriptorFactory.HUE_GREEN,
                BitmapDescriptorFactory.HUE_ORANGE,
                BitmapDescriptorFactory.HUE_VIOLET
        };

        String[] cats = {"Sanatate", "Educatie", "Transport", "Asistenta", "Recreere"};

        for (LocationItem loc : locations) {
            LatLng position = new LatLng(loc.getLatitude(), loc.getLongitude());
            float color = BitmapDescriptorFactory.HUE_RED;
            for (int i = 0; i < cats.length; i++) {
                if (cats[i].equals(loc.getCategory())) {
                    color = categoryColors[i % categoryColors.length];
                    break;
                }
            }
            googleMap.addMarker(new MarkerOptions()
                    .position(position)
                    .title(loc.getName())
                    .snippet(loc.getDescription() + " [" + loc.getCategory() + "]")
                    .icon(BitmapDescriptorFactory.defaultMarker(color)));
        }

        if (!locations.isEmpty()) {
            LatLng first = new LatLng(locations.get(0).getLatitude(), locations.get(0).getLongitude());
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(first, 12f));
        }
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST);
        }
    }

    private void enableMyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            googleMap.setMyLocationEnabled(true);
            fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null) {
                    currentLocation = location;
                    LatLng myPos = new LatLng(location.getLatitude(), location.getLongitude());
                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(myPos, 14f));
                }
            });
        }
    }

    private void addCurrentLocation() {
        String name = etLocationName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "Introduceți un nume pentru locație!", Toast.LENGTH_SHORT).show();
            return;
        }

        double lat = 44.4268;
        double lng = 26.1025;
        if (currentLocation != null) {
            lat = currentLocation.getLatitude();
            lng = currentLocation.getLongitude();
        }

        String desc = etLocationDesc.getText().toString().trim();
        if (desc.isEmpty()) desc = "Locație adăugată manual";

        LocationItem newLoc = new LocationItem(name, desc, lat, lng, "Altele");
        dbHelper.addLocation(newLoc);

        etLocationName.setText("");
        etLocationDesc.setText("");
        loadMarkersForCategory(spinnerCategory.getSelectedItem().toString());
        Toast.makeText(this, "Locație adăugată: " + name, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
