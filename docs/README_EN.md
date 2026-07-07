# 📱 Android Application Documentation (Level 10/10)

________________________________________
🧾 **General Information**

**Project Name:**
BookGeograph

**Author(s):**
Zeev Fraiman

**Date:**
May 2024

**Language:**
Java

**Development Environment:**
Android Studio

**Android Version (minSdk / targetSdk):**
28 / 36
________________________________________
🎯 **Project Goal**
*   **What problem does the app solve?**
    It bridges the gap between literature and geography by allowing users to search for classic books and visualize the geographic locations (European cities) mentioned within their texts.
*   **Why is this task important?**
    It provides a unique educational tool for students, researchers, and book enthusiasts to explore the spatial context of literary works.
*   **Target Audience:**
    Students, teachers, geographers, and classic literature lovers.
________________________________________
📌 **Application Requirements**

**Functional Requirements**
*   Search for books using the Gutendex API (Project Gutenberg).
*   Filter search by language, author, and year.
*   Download and process book texts locally.
*   Identify mentions of European cities within the text.
*   Display identified locations on an interactive map.
*   Store book metadata and local paths in a local database.

**Non-functional Requirements**
*   **Performance:** Background processing for downloading and text analysis to keep the UI responsive.
*   **Usability:** Simple, intuitive search interface and interactive map controls.
*   **Reliability:** Robust error handling for network requests and file I/O.
________________________________________
🧠 **General Architecture**
*   **Selected Approach:**
    MVC (Model-View-Controller)
*   **Why this approach?**
    For a project of this scale, MVC provides a clear separation between data (SQLite/Models), UI (XML/Activities), and logic (Activities acting as Controllers).
*   **Main System Components:**
    *   **View:** XML layouts (`activity_book_search`, `activity_places`).
    *   **Controller:** `BookSearchActivity`, `PlacesActivity`.
    *   **Model:** `Book`, `Place`, `DatabaseHelper`.
________________________________________
🧩 **UML Diagram**
`[BookSearchActivity] -> [DatabaseHelper] -> [SQLite]`
`[BookSearchActivity] -> [Gutendex API]`
`[PlacesActivity] -> [OkHttp] -> [Text Processing]`
`[PlacesActivity] -> [OsmDroid Map]`
`[PlacesActivity] -> [DatabaseHelper]`

**Package Structure:**
*   `zeev.fraiman.bookgeograph`: Contains all logic and data classes.
*   **Reasoning:** Keeping classes in a single feature-oriented package simplifies access and initial development for this specific utility.
*   **Scaling:** As the app grows, it can be refactored into `ui`, `data`, and `domain` packages.
________________________________________
🧩 **Detailed Class Description**

📌 **Class: BookSearchActivity**
*   **Role:** Main search hub.
*   **Responsibility:** Interacting with Gutendex API, handling user input for book discovery.
*   **Main Methods:**
    *   `searchBooks()`: Fetches book list from API using `ExecutorService`.
    *   `saveBookInfoAndProceed()`: Fetches full details and saves to DB.
*   **Interaction:** Communicates with `DatabaseHelper` and starts `PlacesActivity`.

📌 **Class: PlacesActivity**
*   **Role:** Analysis and Visualization.
*   **Responsibility:** Downloading book text, scanning for city mentions, and managing the `OsmDroid` map.
*   **Main Methods:**
    *   `downloadAndProcessBook()`: Uses `OkHttp` to get text.
    *   `findMentionsInStream()`: Scans text for cities listed in `cities_europe.csv`.
    *   `updateMap()`: Places markers on the map.

📌 **Class: DatabaseHelper**
*   **Role:** Data Layer.
*   **Responsibility:** CRUD operations for books and their local file paths in SQLite.
________________________________________
🔄 **Application Workflow Diagram**
1.  User searches for a book in `BookSearchActivity`.
2.  App fetches results from Gutendex API.
3.  User selects a book; app saves metadata to SQLite.
4.  `PlacesActivity` opens, downloads the book text.
5.  App scans the text against a local database of European cities.
6.  Found cities are listed and marked on the interactive map.
________________________________________
🎨 **UI/UX Analysis**
*   **Interface Choice:** Material Design components (Buttons, Spinners, ListViews) for a familiar Android feel.
*   **Principles:**
    *   **Simplicity:** Minimalist search form.
    *   **Logicity:** Linear flow from search to results to map.
    *   **Accessibility:** Clear text and interactive markers.
*   **Improvements:** Could add a search bar for the map and more detailed city information.
________________________________________
⚙️ **Threading**
*   **Tools Used:** `ExecutorService` (SingleThreadExecutor), `Handler` (MainLooper).
*   **Why?** Provides a simple and efficient way to offload I/O and CPU-intensive tasks (like text scanning) from the UI thread.
*   **Prevention:**
    *   **ANR:** All network and file operations are moved to background threads.
    *   **Memory Leaks:** Proper shutdown of executors in `onDestroy()`.
________________________________________
💾 **Data Management**
*   **Storage:** SQLite (local metadata) and Internal Storage (book text files).
*   **Reasoning:** SQLite is efficient for structured data; internal storage provides security for downloaded files.
*   **Ensuring Correctness:** Use of transactions and careful stream handling.
________________________________________
🌐 **Networking**
*   **Tools:** `HttpURLConnection` and `OkHttp`.
*   **Error Handling:** Try-catch blocks for I/O exceptions, checking response codes.
*   **Offline Mode:** App can work with previously downloaded books from local storage.
________________________________________
🔐 **Security**
*   **Sensitive Data:** None (public domain books).
*   **Protection:** Files are stored in the app's internal directory, inaccessible to other apps.
________________________________________
🧪 **Testing**
*   **Unit Tests:** Logic for URL selection and CSV parsing.
*   **UI Tests:** Verifying search results display.
________________________________________
🐞 **Error Handling**
*   Network timeouts, missing book formats, and file I/O errors are handled via Toasts and logging.
________________________________________
⚡ **Performance**
*   **Optimizations:** Stream-based text processing to avoid loading huge files into RAM.
*   **Bottlenecks:** Scanning very large books against a large city database (mitigated by background threads).
________________________________________
🚀 **Expansion Possibilities**
*   Adding more geographic databases (USA, Asia).
*   Natural Language Processing (NLP) for better location detection.
*   Social sharing of "literary maps".
________________________________________
📊 **Self-Assessment**

| Criterion | Score (1–10) |
| :--- | :--- |
| Architecture | 8 |
| Code Quality | 9 |
| UI/UX | 8 |
| Reliability | 9 |
| **Overall Level** | **8.5** |
________________________________________
🏁 **Conclusion**
*   **Best Achievement:** Successful integration of live API data with local text processing and mapping.
*   **Challenges:** Efficiently scanning large text files for thousands of possible city names.
*   **Skills Mastered:** Advanced threading, API integration, Map integration (OsmDroid), SQLite management.
________________________________________
📎 **Appendices**
*   **Screenshots:** [Search Screen], [Map Screen]
*   **Repository:** [Link to GitHub]
