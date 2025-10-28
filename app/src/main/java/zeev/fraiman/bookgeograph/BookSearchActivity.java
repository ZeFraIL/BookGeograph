package zeev.fraiman.bookgeograph;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookSearchActivity extends AppCompatActivity {

    private static final String TAG = "BookSearchActivity";
    private Spinner spLanguage;
    private EditText etAuthor, etYears;
    private Button btnSearch;
    private ListView lvBooks;
    private ProgressBar progressBar;
    private ArrayAdapter<String> adapter;
    private List<Book> booksList = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_search);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupSpinner();
        setupListView();
        setupClickListeners();
    }

    private void initViews() {
        spLanguage = findViewById(R.id.sp_language);
        etAuthor = findViewById(R.id.et_author);
        etYears = findViewById(R.id.et_years);
        btnSearch = findViewById(R.id.btn_search);
        lvBooks = findViewById(R.id.lv_books);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this,
                R.array.languages, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLanguage.setAdapter(spinnerAdapter);
    }

    private void setupListView() {
        adapter = new ArrayAdapter<>(this, R.layout.item_book, R.id.tv_title, new ArrayList<>());
        lvBooks.setAdapter(adapter);
        lvBooks.setOnItemClickListener((parent, view, position, id) -> {
            Book book = booksList.get(position);
            saveBookInfoAndProceed(book);
        });
    }

    private void setupClickListeners() {
        btnSearch.setOnClickListener(v -> {
            String lang = spLanguage.getSelectedItem().toString();

            if (lang.isEmpty()) {
                Toast.makeText(this, "Please select a language from the list", Toast.LENGTH_SHORT).show();
                return;
            }

            String author = etAuthor.getText().toString();
            String years = etYears.getText().toString();
            searchBooks(lang, author, years);
        });
    }

    private void searchBooks(String lang, String author, String years) {
        progressBar.setVisibility(View.VISIBLE);
        btnSearch.setEnabled(false);

        executor.execute(() -> {
            try {
                Uri.Builder builder = Uri.parse("https://gutendex.com/books").buildUpon();
                builder.appendQueryParameter("languages", lang);
                if (!author.isEmpty()) {
                    builder.appendQueryParameter("search", author);
                }
                if (!years.isEmpty()) {
                    builder.appendQueryParameter("author_year_start", years);
                    builder.appendQueryParameter("author_year_end", years);
                }

                URL url = new URL(builder.build().toString());
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                Gson gson = new Gson();
                BookApiResponse apiResponse = gson.fromJson(response.toString(), BookApiResponse.class);
                List<Book> result = (apiResponse != null) ? apiResponse.getResults() : new ArrayList<>();

                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    btnSearch.setEnabled(true);
                    if (result == null || result.isEmpty()) {
                        Toast.makeText(this, "Books not found", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    booksList.clear();
                    booksList.addAll(result);
                    updateListView();
                });
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    btnSearch.setEnabled(true);
                    Toast.makeText(this, "Search error", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void updateListView() {
        adapter.clear();
        for (Book book : booksList) {
            String authorName = (book.getAuthors() != null && !book.getAuthors().isEmpty())
                    ? book.getAuthors().get(0).getName()
                    : "Unknown";
            adapter.add(book.getTitle() + " - " + authorName);
        }
        adapter.notifyDataSetChanged();
    }

    private void saveBookInfoAndProceed(Book book) {
        progressBar.setVisibility(View.VISIBLE);
        executor.execute(() -> {
            try {
                URL detailsUrl = new URL("https://gutendex.com/books/" + book.getId());
                HttpURLConnection connDetails = (HttpURLConnection) detailsUrl.openConnection();
                connDetails.setRequestMethod("GET");

                BufferedReader readerDetails = new BufferedReader(new InputStreamReader(connDetails.getInputStream()));
                StringBuilder responseDetails = new StringBuilder();
                String lineDetails;
                while ((lineDetails = readerDetails.readLine()) != null) {
                    responseDetails.append(lineDetails);
                }
                readerDetails.close();

                Gson gson = new Gson();
                BookDetails bookDetails = gson.fromJson(responseDetails.toString(), BookDetails.class);

                String bestUrl = findBestUrl(bookDetails.getFormats());

                if (TextUtils.isEmpty(bestUrl)) {
                    throw new Exception("Could not find a suitable URL to download the book's text.");
                }

                book.setUrl(bestUrl);
                book.setLocalPath(null);

                dbHelper.insertBook(book);

                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    Intent intent = new Intent(BookSearchActivity.this, PlacesActivity.class);
                    intent.putExtra("bookId", book.getId());
                    intent.putExtra("bookTitle", book.getTitle());
                    startActivity(intent);
                });
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error getting book information: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    // ===== IMPROVED URL SELECTION LOGIC =====
    private String findBestUrl(Map<String, String> formats) {
        if (formats == null || formats.isEmpty()) {
            Log.e(TAG, "The formats map from the server is empty.");
            return null;
        }

        // FULL LOGGING of all available formats
        Log.d(TAG, "=== All available formats for the book ===");
        for (Map.Entry<String, String> entry : formats.entrySet()) {
            Log.d(TAG, "Format: '" + entry.getKey() + "' -> URL: '" + entry.getValue() + "'");
        }
        Log.d(TAG, "========================================");

        // Priority 1: text/plain; charset=utf-8
        String url = formats.get("text/plain; charset=utf-8");
        if (isValidTextUrl(url)) {
            Log.i(TAG, "✓ Selected UTF-8 URL: " + url);
            return url;
        }

        // Priority 2: text/plain; charset=us-ascii
        url = formats.get("text/plain; charset=us-ascii");
        if (isValidTextUrl(url)) {
            Log.i(TAG, "✓ Selected US-ASCII URL: " + url);
            return url;
        }

        // Priority 3: text/plain; charset=iso-8859-1
        url = formats.get("text/plain; charset=iso-8859-1");
        if (isValidTextUrl(url)) {
            Log.i(TAG, "✓ Selected ISO-8859-1 URL: " + url);
            return url;
        }

        // Priority 4: text/plain (without charset)
        url = formats.get("text/plain");
        if (isValidTextUrl(url)) {
            Log.i(TAG, "✓ Selected plain text URL: " + url);
            return url;
        }

        // Priority 5: Any text/plain with /files/ in the URL (most reliable)
        for (Map.Entry<String, String> entry : formats.entrySet()) {
            if (entry.getKey().startsWith("text/plain") && isValidTextUrl(entry.getValue())) {
                if (entry.getValue().contains("/files/")) {
                    Log.i(TAG, "✓ Selected URL with /files/: " + entry.getValue());
                    return entry.getValue();
                }
            }
        }

        // Priority 6: Any other text/plain URL
        for (Map.Entry<String, String> entry : formats.entrySet()) {
            if (entry.getKey().startsWith("text/plain") && isValidTextUrl(entry.getValue())) {
                Log.w(TAG, "⚠ Selected fallback text/plain URL: " + entry.getValue());
                return entry.getValue();
            }
        }

        Log.e(TAG, "✗ No suitable text URL found!");
        return null;
    }

    // NEW helper method for URL validation
    private boolean isValidTextUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }

        // Excluding ZIP archives
        if (url.endsWith(".zip")) {
            Log.d(TAG, "Skipped ZIP: " + url);
            return false;
        }

        // Checking if the URL actually points to a text file
        String lowerUrl = url.toLowerCase();
        boolean isValid = lowerUrl.contains("/files/") ||
                lowerUrl.endsWith(".txt") ||
                lowerUrl.matches(".*/(\\d+)$") ||
                lowerUrl.contains("/cache/epub/");

        if (!isValid) {
            Log.d(TAG, "Dubious URL (may not work): " + url);
        }

        return true;
    }

    // OPTIONAL method for testing URL availability (for debugging)
    private void testUrlAvailability(String url) {
        executor.execute(() -> {
            try {
                URL testUrl = new URL(url);
                HttpURLConnection conn = (HttpURLConnection) testUrl.openConnection();
                conn.setRequestMethod("HEAD");
                conn.setConnectTimeout(5000);
                int responseCode = conn.getResponseCode();

                Log.d(TAG, "URL Test: " + url + " -> Response: " + responseCode);

                if (responseCode == 200) {
                    Log.i(TAG, "✓ URL is available!");
                } else {
                    Log.e(TAG, "✗ URL not available! Code: " + responseCode);
                }
            } catch (Exception e) {
                Log.e(TAG, "✗ URL check error: " + e.getMessage());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) {
            executor.shutdown();
        }
    }
}