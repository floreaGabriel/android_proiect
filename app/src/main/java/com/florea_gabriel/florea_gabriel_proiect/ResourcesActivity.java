package com.florea_gabriel.florea_gabriel_proiect;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class ResourcesActivity extends AppCompatActivity {

    private static final String TAG = "ResourcesActivity";
    /** Fallback public (demo) — se folosește dacă URL-ul tău lipsește sau eșuează */
    private static final String DEMO_JSON_URL = "https://jsonplaceholder.typicode.com/posts?_limit=10";

    private ListView listViewResources;
    private ProgressBar progressLoading;
    private TextView tvStatus;
    private ResourceAdapter adapter;
    private final List<ResourceItem> allResources = new ArrayList<>();
    private final List<ResourceItem> filteredResources = new ArrayList<>();

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build();

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resources);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Resurse");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        listViewResources = findViewById(R.id.listViewResources);
        progressLoading = findViewById(R.id.progressLoading);
        tvStatus = findViewById(R.id.tvStatus);

        adapter = new ResourceAdapter(this, filteredResources);
        listViewResources.setAdapter(adapter);

        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterResources(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        Button btnRefresh = findViewById(R.id.btnRefresh);
        btnRefresh.setOnClickListener(v -> loadResources());

        listViewResources.setOnItemClickListener((parent, view, position, id) -> {
            ResourceItem item = filteredResources.get(position);
            String url = item.getUrl() != null ? item.getUrl().trim() : "";
            if (!url.isEmpty()) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (Exception e) {
                    Toast.makeText(this, "Nu se poate deschide pagina web.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, item.getTitle() + ": " + item.getDescription(), Toast.LENGTH_LONG).show();
            }
        });

        loadResources();
    }

    private void loadResources() {
        progressLoading.setVisibility(View.VISIBLE);
        tvStatus.setText("Se încarcă date de pe internet...");
        tvStatus.setVisibility(View.VISIBLE);

        executor.execute(() -> {
            String error = null;
            List<ResourceItem> loaded = null;
            String sourceLabel = "";

            String customUrl = getString(R.string.remote_resources_json_url).trim();
            try {
                if (!customUrl.isEmpty()) {
                    Log.d(TAG, "Încerc JSON propriu: " + customUrl);
                    loaded = fetchAndParseCustomJson(customUrl);
                    if (loaded != null && !loaded.isEmpty()) {
                        sourceLabel = "GitHub / URL propriu";
                    }
                }

                if (loaded == null || loaded.isEmpty()) {
                    Log.d(TAG, "Fallback demo: " + DEMO_JSON_URL);
                    loaded = fetchAndParseDemoJson(DEMO_JSON_URL);
                    if (loaded != null && !loaded.isEmpty()) {
                        sourceLabel = "jsonplaceholder (demo)";
                    }
                }
            } catch (IOException e) {
                Log.e(TAG, "Eroare retea: " + e.getMessage(), e);
                error = "Fara conexiune internet: " + e.getMessage();
            } catch (Exception e) {
                Log.e(TAG, "Eroare parsare: " + e.getMessage(), e);
                error = "Eroare parsare JSON: " + e.getMessage();
            }

            final List<ResourceItem> finalLoaded = loaded;
            final String finalError = error;
            final String finalSource = sourceLabel;
            mainHandler.post(() -> {
                progressLoading.setVisibility(View.GONE);
                if (finalLoaded != null && !finalLoaded.isEmpty()) {
                    allResources.clear();
                    allResources.addAll(finalLoaded);
                    filteredResources.clear();
                    filteredResources.addAll(allResources);
                    adapter.notifyDataSetChanged();
                    tvStatus.setText("✓ " + finalLoaded.size() + " resurse · sursa: " + finalSource);
                    tvStatus.setVisibility(View.VISIBLE);
                } else {
                    loadDefaultResources();
                    tvStatus.setText("✗ " + (finalError != null ? finalError : "Date locale incarcate"));
                    tvStatus.setVisibility(View.VISIBLE);
                    Toast.makeText(ResourcesActivity.this,
                            finalError != null ? finalError : "Date locale folosite",
                            Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    /** Descarcă și parsează JSON-ul tău (array sau { "resources": [ ... ] } ). */
    private List<ResourceItem> fetchAndParseCustomJson(String url) throws IOException {
        Request request = new Request.Builder().url(url).build();
        try (Response response = httpClient.newCall(request).execute()) {
            Log.d(TAG, "URL propriu cod: " + response.code());
            if (!response.isSuccessful() || response.body() == null) {
                return null;
            }
            String json = response.body().string();
            Log.d(TAG, "JSON propriu (start): " + json.substring(0, Math.min(200, json.length())));
            try {
                return parseCustomResourcesArray(json);
            } catch (Exception e) {
                Log.e(TAG, "Parsare JSON propriu: " + e.getMessage(), e);
                return null;
            }
        }
    }

    private List<ResourceItem> fetchAndParseDemoJson(String url) throws IOException {
        Request request = new Request.Builder().url(url).build();
        try (Response response = httpClient.newCall(request).execute()) {
            Log.d(TAG, "Demo cod: " + response.code());
            if (!response.isSuccessful() || response.body() == null) {
                return null;
            }
            String json = response.body().string();
            try {
                return parseJsonPlaceholderPosts(json);
            } catch (Exception e) {
                Log.e(TAG, "Parsare demo JSON: " + e.getMessage(), e);
                return null;
            }
        }
    }

    /**
     * Acceptă:
     * - root JSONArray cu obiecte { title, description, category, url, rating }
     * - sau root JSONObject cu cheie "resources" (sau "items") care e array de același tip.
     */
    private List<ResourceItem> parseCustomResourcesArray(String json) throws Exception {
        String trimmed = json.trim();
        JSONArray array;
        if (trimmed.startsWith("[")) {
            array = new JSONArray(trimmed);
        } else if (trimmed.startsWith("{")) {
            JSONObject root = new JSONObject(trimmed);
            if (root.has("resources")) {
                array = root.getJSONArray("resources");
            } else if (root.has("items")) {
                array = root.getJSONArray("items");
            } else {
                return null;
            }
        } else {
            return null;
        }

        List<ResourceItem> list = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            String title = obj.optString("title", "Resursă");
            String description = obj.optString("description", obj.optString("body", ""));
            String category = obj.optString("category", "General");
            String itemUrl = obj.optString("url", "");
            float rating = (float) obj.optDouble("rating", obj.optDouble("stars", 4.0));
            list.add(new ResourceItem(title, description, category, itemUrl, rating));
        }
        return list.isEmpty() ? null : list;
    }

    private List<ResourceItem> parseJsonPlaceholderPosts(String json) throws Exception {
        List<ResourceItem> list = new ArrayList<>();
        String[] categories = {"Ghiduri web", "Căutări utile", "Sănătate", "Educație", "Legislație"};
        JSONArray array = new JSONArray(json);
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            String title = obj.optString("title", "Resursă " + (i + 1));
            String body = obj.optString("body", "");
            if (title.length() > 50) title = title.substring(0, 50) + "...";
            String searchUrl = "https://www.google.com/search?q=" + Uri.encode(title);
            ResourceItem item = new ResourceItem(
                    title,
                    body.replace("\n", " "),
                    categories[i % categories.length],
                    searchUrl,
                    3.5f + (i % 3) * 0.5f
            );
            list.add(item);
        }
        return list;
    }

    private void loadDefaultResources() {
        allResources.clear();
        allResources.add(new ResourceItem("Ghid accesibilitate Android (Google)", "Pagini oficiale Google despre accesibilitate pe telefon.", "Ghiduri web", "https://support.google.com/accessibility/android", 4.8f));
        allResources.add(new ResourceItem("Căutare: drepturi dizabilități România", "Rezultate despre legislație și sprijin social.", "Căutări utile", "https://www.google.com/search?q=drepturi+persoane+cu+dizabilit%C4%83%C8%9Bi+Rom%C3%A2nia", 4.5f));
        allResources.add(new ResourceItem("OMS — vedere și orbire", "Date și recomandări internaționale.", "Sănătate", "https://www.who.int/news-room/fact-sheets/detail/blindness-and-vision-impairment", 4.7f));
        allResources.add(new ResourceItem("UE — strategie egalitate dizabilități", "Documente ale Comisiei Europene.", "Legislație și standarde", "https://commission.europa.eu/strategy-and-policy/policies/justice-and-fundamental-rights/disability/union-equality-strategy-rights-persons-disabilities-2021-2030_en", 4.3f));
        allResources.add(new ResourceItem("Căutare: educație incluzivă România", "Materiale despre școli și adaptări.", "Educație", "https://www.google.com/search?q=educa%C8%9Bie+incluziv%C4%83+nev%C4%83z%C4%83tori+Rom%C3%A2nia", 4.2f));

        filteredResources.clear();
        filteredResources.addAll(allResources);
        adapter.notifyDataSetChanged();
    }

    private void filterResources(String query) {
        filteredResources.clear();
        if (query.isEmpty()) {
            filteredResources.addAll(allResources);
        } else {
            String lower = query.toLowerCase();
            for (ResourceItem item : allResources) {
                if (item.getTitle().toLowerCase().contains(lower) ||
                        item.getDescription().toLowerCase().contains(lower) ||
                        item.getCategory().toLowerCase().contains(lower)) {
                    filteredResources.add(item);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
