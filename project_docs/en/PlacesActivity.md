# Class Description: PlacesActivity

## 1. General Information
*   **Class Name:** `PlacesActivity`
*   **Type:** Activity
*   **Assigning a class in an application:** This is the visualization screen. It downloads the full text of a book, scans it for mentions of European cities, and displays these cities on an interactive map.
*   **How it interacts with other components:**
    *   **Receives data from:** `BookSearchActivity` (via Intent).
    *   **Uses:** `DatabaseHelper` to get the book's URL or local path.
    *   **Maps:** Uses the `OsmDroid` library to render the map.
    *   **Network:** Uses `OkHttp` to download the book file.

## 2. Variables (Class Fields)

| Name | Type | Purpose | Where is it used |
| :--- | :--- | :--- | :--- |
| `lvPlaces` | `ListView` | Displays names of cities found in the book | `onCreate`, `setupListView`, `updateListView` |
| `mapView` | `MapView` | Interactive map component (OsmDroid) | `onCreate`, `setupMap`, `updateMap` |
| `placesList` | `List<Place>` | Stores objects representing found cities and their coordinates | `startBookProcessing`, `findMentionsInStream`, `updateListView` |
| `executor` | `ExecutorService` | Background thread for downloading and scanning text | `startBookProcessing`, `downloadAndProcessBook` |
| `client` | `OkHttpClient` | Tool for making HTTP requests to download the book | `downloadAndProcessBook` |

## 3. Classroom Methods

### Method name: `startBookProcessing`
*   **Type:** `private`
*   **Return value:** `void`
*   **Parameters:** None.
*   **Logic:**
    1. Checks the database to see if the book is already downloaded.
    2. If downloaded, starts scanning the local file.
    3. If not, starts the download process.
*   **When called:** When the Activity starts (`onCreate`).

### Method name: `downloadAndProcessBook`
*   **Type:** `private`
*   **Return value:** `void`
*   **Parameters:** `bookUrl` (String).
*   **Logic:**
    1. Downloads the book text using `OkHttp`.
    2. Saves the file to internal storage.
    3. Updates the database with the new local file path.
    4. Calls `findMentionsInStream` to start scanning.
*   **When called:** If the book text is not available locally.

### Method name: `findMentionsInStream`
*   **Type:** `private`
*   **Return value:** `void`
*   **Parameters:** `bookInputStream` (`InputStream`) - source of the book text.
*   **Logic:**
    1. Reads a list of cities from a resource file (`cities_europe.csv`).
    2. For each city, scans the entire book text to count mentions.
    3. If a city is found, adds it to `placesList`.
    4. Updates the UI (list and map) when finished.
*   **When called:** After the book text is ready for processing.

## 4. Lifecycle
*   **`onCreate()`:** Sets up the map and starts the analysis logic.
*   **`onResume()` / `onPause()`:** Notifies the `mapView` to start/stop rendering to save resources.
*   **`onDestroy()`:** Shuts down background threads.

## 5. Interface Interaction (UI)
*   **`MapView` (`map_view`):** The main visual component. Users can zoom and pan.
*   **`ListView` (`lv_places`):** Shows the list of cities. Clicking a city centers the map on it.
*   **`ProgressBar`:** Shows that the app is "thinking" while scanning the text.

## 6. Interaction with other components
*   **Resources:** Opens `R.raw.cities_europe` to get geographic data.
*   **Storage:** Saves downloaded books to the app's private folder (`getFilesDir()`).

## 7. General logic of the class
1. Get the book's download link.
2. Download the book (if needed).
3. Read the book line by line and look for city names like "Paris" or "London".
4. Every time a city is found, create a "Pin" (Marker) for the map.

## 8. Simplified explanation
Imagine you have a big book and a world map. **PlacesActivity** is like a **Detective**. The detective reads the whole book very quickly and every time they see a city name, they put a pin on the map. At the end, you can see all the places the characters in the book "visited".
