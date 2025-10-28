package zeev.fraiman.bookgeograph;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Imports for OkHttp
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PlacesActivity extends AppCompatActivity {

    private static final String TAG = "PlacesActivity";
    private ListView lvPlaces;
    private MapView mapView;
    private ArrayAdapter<String> adapter;
    private List<Place> placesList = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private final OkHttpClient client = new OkHttpClient();
    private int bookId;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getApplicationContext().getPackageName());
        setContentView(R.layout.activity_places);

        dbHelper = new DatabaseHelper(this);
        bookId = getIntent().getIntExtra("bookId", 0);
        String bookTitle = getIntent().getStringExtra("bookTitle");
        setTitle(bookTitle);

        lvPlaces = findViewById(R.id.lv_places);
        mapView = findViewById(R.id.map_view);
        progressBar = findViewById(R.id.progress_bar);

        setupMap();
        setupListView();
        startBookProcessing();
    }

    private void setupMap() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        IMapController mapController = mapView.getController();
        mapController.setZoom(4);
        mapController.setCenter(new GeoPoint(50.0, 15.0));
    }

    private void setupListView() {
        adapter = new ArrayAdapter<>(this, R.layout.item_place, R.id.tv_place_name, new ArrayList<>());
        lvPlaces.setAdapter(adapter);
        lvPlaces.setOnItemClickListener((parent, view, position, id) -> {
            Place place = placesList.get(position);
            updateMap(place);
        });
    }

    private void startBookProcessing() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        executor.execute(() -> {
            Map<String, String> bookInfo = dbHelper.getBookInfo(bookId);
            String localPath = bookInfo.get("local_path");
            String url = bookInfo.get("url");

            if (localPath != null && new File(localPath).exists()) {
                Log.d(TAG, "Book found locally: " + localPath);
                mainHandler.post(() -> Toast.makeText(this, "Searching local file...", Toast.LENGTH_SHORT).show());
                try (InputStream inputStream = new FileInputStream(localPath)) {
                    findMentionsInStream(inputStream);
                } catch (IOException e) {
                    Log.e(TAG, "Error reading local file", e);
                    mainHandler.post(() -> Toast.makeText(this, "File read error.", Toast.LENGTH_LONG).show());
                }
            } else if (!TextUtils.isEmpty(url)) {
                Log.d(TAG, "Starting book download from URL: " + url);
                mainHandler.post(() -> Toast.makeText(this, "Downloading book...", Toast.LENGTH_SHORT).show());
                downloadAndProcessBook(url);
            } else {
                Log.w(TAG, "No local path or URL for book ID: " + bookId);
                mainHandler.post(() -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    Toast.makeText(PlacesActivity.this, "No text source for this book.", Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void downloadAndProcessBook(String bookUrl) {
        Log.d(TAG, "Attempting to download from URL: '" + bookUrl + "'");
        Request request = new Request.Builder().url(bookUrl).build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                // <<<--- CHANGE FOR DIAGNOSTICS --- >>>
                throw new IOException("Error " + response.code() + " for URL: " + bookUrl);
            }

            ResponseBody body = response.body();
            if (body == null) {
                throw new IOException("Server response is empty.");
            }

            File file = new File(getFilesDir(), "book_" + bookId + ".txt");
            try (InputStream input = body.byteStream();
                 FileOutputStream output = new FileOutputStream(file)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = input.read(buffer)) != -1) {
                    output.write(buffer, 0, bytesRead);
                }
            }

            Log.d(TAG, "Book downloaded successfully: " + file.getAbsolutePath());
            dbHelper.updateBookLocalPath(bookId, file.getAbsolutePath());

            mainHandler.post(() -> Toast.makeText(this, "File downloaded, starting search...", Toast.LENGTH_SHORT).show());
            try (InputStream inputStream = new FileInputStream(file)) {
                findMentionsInStream(inputStream);
            }

        } catch (IOException e) {
            Log.e(TAG, "Error downloading or processing book", e);
            mainHandler.post(() -> {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                Toast.makeText(PlacesActivity.this, "Download error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
        }
    }

    private void findMentionsInStream(InputStream bookInputStream) throws IOException {
        placesList.clear();

        File tempFile = File.createTempFile("book_stream_cache", ".txt", getCacheDir());
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            byte[] buffer = new byte[4096];
            int read;
            while ((read = bookInputStream.read(buffer)) != -1) {
                fos.write(buffer, 0, read);
            }
        }

        try (InputStream citiesInputStream = getResources().openRawResource(R.raw.cities_europe);
             BufferedReader citiesReader = new BufferedReader(new InputStreamReader(citiesInputStream, StandardCharsets.UTF_8))) {

            String cityLine;
            while ((cityLine = citiesReader.readLine()) != null) {
                String[] values = cityLine.split(",");
                if (values.length != 3) continue;
                String cityName = values[0].trim();
                if (cityName.isEmpty()) continue;

                int mentions = 0;
                try (InputStream textInputStream = new FileInputStream(tempFile);
                     BufferedReader textReader = new BufferedReader(new InputStreamReader(textInputStream, StandardCharsets.UTF_8))) {
                    String bookLine;
                    while ((bookLine = textReader.readLine()) != null) {
                        if (bookLine.toLowerCase().contains(cityName.toLowerCase())) {
                            mentions++;
                        }
                    }
                }

                if (mentions > 0) {
                    double lat = Double.parseDouble(values[1]);
                    double lng = Double.parseDouble(values[2]);
                    Place place = new Place(bookId, cityName, lat, lng, mentions);
                    placesList.add(place);
                }
            }
        } catch (IOException | NumberFormatException e) {
            Log.e(TAG, "Error reading or parsing cities file", e);
            mainHandler.post(() -> Toast.makeText(PlacesActivity.this, "Error reading cities file", Toast.LENGTH_SHORT).show());
        }

        tempFile.delete();

        mainHandler.post(() -> {
            if (progressBar != null) progressBar.setVisibility(View.GONE);
            updateListView();
            if (!placesList.isEmpty()) {
                updateMap(placesList.get(0));
            } else {
                Toast.makeText(PlacesActivity.this, "No cities from the list were found in this book.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateListView() {
        adapter.clear();
        for (Place place : placesList) {
            adapter.add(place.getName() + " (" + place.getMentions() + ")");
        }
        adapter.notifyDataSetChanged();
    }

    private void updateMap(Place place) {
        mapView.getOverlays().clear();
        mapView.getController().setZoom(10);
        GeoPoint geoPoint = new GeoPoint(place.getLat(), place.getLng());
        Marker marker = new Marker(mapView);
        marker.setPosition(geoPoint);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setTitle(place.getName());
        mapView.getOverlays().add(marker);
        mapView.getController().animateTo(geoPoint);
        mapView.invalidate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) executor.shutdown();
    }
}
