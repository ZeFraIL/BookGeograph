# Project Defense Guide: BookGeograph

This document will help you successfully present your project to the examiners.

## 1. Class Interaction Scheme (How everything is connected)
1.  **Entry Point:** The app starts with the `Start` class, which acts as the front door.
2.  **Search:** In `BookSearchActivity`, the user makes a request. The class uses `BookApiResponse` and `Book` as templates to understand the server's answer (API).
3.  **Memory:** The selected book is saved in `DatabaseHelper` (SQLite). This ensures the app doesn't forget the choice when moving between screens.
4.  **Analysis:** The magic happens in `PlacesActivity`. The class downloads the book text (using `OkHttp`), reads it, and looks for cities from the `cities_europe.csv` list.
5.  **Result:** Found cities (`Place`) are displayed on the map using the `OsmDroid` library.

## 2. Key Technologies (What to say when asked "What did you use?")
*   **Language:** Java.
*   **Database:** SQLite (via `SQLiteOpenHelper`).
*   **Networking:** `HttpURLConnection` and `OkHttp` for data downloading.
*   **Data Parsing:** `Gson` library (converts JSON text into Java objects).
*   **Maps:** `OsmDroid` (a free alternative to Google Maps).
*   **Threading:** `ExecutorService` (so that heavy tasks run "behind the scenes" and the screen doesn't freeze).

## 3. Potential Questions and Answers
**Q: Why doesn't the app freeze during searching or downloading?**
*A:* Because we don't perform network operations on the main thread (UI Thread). We use `ExecutorService` to create a separate worker thread for heavy tasks.

**Q: Why do you need SQLite if the data is on the internet?**
*A:* To save data and time for the user. If a book has already been downloaded once, we get its path from the database and open the file instantly.

**Q: How does the city search work in the text?**
*A:* We have a list of known cities with their coordinates. We read the book line by line and check if a city name is contained in that line. If it is, we increase the mention count.

## 4. Expansion Ideas (For an "A+" grade)
If asked how to develop the project further:
1.  Add support for more languages for city detection.
2.  Use more advanced text search algorithms (like regular expressions).
3.  Add city information (population, description) when a marker on the map is clicked.
