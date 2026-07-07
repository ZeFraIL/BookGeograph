# 📱 Android Application Documentation (LEVEL 10/10)

________________________________________

## 🧾 General Information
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
minSdk: 28 / targetSdk: 36

________________________________________

## 🎯 Project Goal
•	**Problem the app solves:** It allows users to search for classic books via the Gutendex API and visualize the geographic locations mentioned in those books on an interactive map.
•	**Why this task is important:** It helps readers better understand the geographic context of literary works and visually track the "routes" or settings of the books.
•	**Target Audience:** Students, literature teachers, classic book enthusiasts, and researchers.

________________________________________

## 📌 Application Requirements
**Functional Requirements**
•	Search for books by language, author, and year.
•	Download full-text versions of books.
•	Automatically search for city mentions (from a database of European cities) within the book's text.
•	Display found locations on a map (OSMDroid).
•	Save information about found books in a local database.

**Non-functional Requirements**
•	**Performance:** Fast text search utilizing background threads.
•	**Usability:** Simple interface that minimizes the actions needed to get results.
•	**Reliability:** Handling of network errors and data absence.

________________________________________

## 🧠 General Architecture
•	**Chosen Approach:**
–	Layered Architecture (with MVC elements).

•	**Why it was chosen:** This approach ensures a clear separation of concerns between the display (Activities), business logic, and data, making it easier to debug and maintain a small-scale project.

•	**System Components:**
–	**UI Layer:** Activities (Start, BookSearchActivity, PlacesActivity).
–	**Data Layer:** DatabaseHelper (SQLite), Models (Book, Place).
–	**Network Layer:** Interaction with Gutendex API and file downloading.

________________________________________

## 🧩 UML Diagram (Description)
[Start] –> [BookSearchActivity]
[BookSearchActivity] –> [DatabaseHelper] & [Gutendex API]
[BookSearchActivity] –> [PlacesActivity]
[PlacesActivity] –> [DatabaseHelper] & [Local Files] & [OSMDroid Map]

**Package Structure:**
`zeev.fraiman.bookgeograph` — contains all main classes.
- **Why these packages are separated:** To group the logic for books, maps, and data.
- **Scaling:** Allows for easy addition of new features (e.g., new book sources) without affecting core navigation.

________________________________________

## 🧩 Detailed Class Description

### 📌 Class: Start
**Role:** Initial screen (Splash/Welcome).
**Responsibility:** App initialization and transition to the main functionality.
**Main Methods:**
- `onCreate()` — sets the layout and handles the "Start" button click.

### 📌 Class: BookSearchActivity
**Role:** Book search screen.
**Responsibility:** Interaction with the Gutendex API, displaying search results, selecting a book.
**Main Methods:**
- `searchBooks()` — asynchronous API request.
- `saveBookInfoAndProceed()` — saving metadata to the DB and proceeding to location analysis.

### 📌 Class: PlacesActivity
**Role:** Analytical screen with a map.
**Responsibility:** Downloading book text, parsing city names, visualization on the OSMDroid map.
**Main Methods:**
- `findMentionsInStream()` — algorithm for searching city name occurrences in text.
- `updateMap()` — placing markers on the map.

### 📌 Class: DatabaseHelper
**Role:** Data Layer (SQLite).
**Responsibility:** Storing book information (ID, titles, file paths) and found places.

________________________________________

## 🔄 Application Workflow Diagram
**Scenario:**
1. User launches the app.
2. Enters an author's name or selects a language.
3. Receives a list of books, selects one.
4. The app downloads the book's text.
5. The app compares words in the text with a list of cities from resources.
6. Found cities are displayed in a list and with markers on the map.

________________________________________

## 🎨 UI/UX Analysis
•	**Why the interface is designed this way:** Focus on functionality. The map occupies the main part of the screen in PlacesActivity for easy navigation.
•	**Principles used:**
–	Simplicity: No redundant menus.
–	Logic: Linear process from search to result.
•	**Improvements:** Add city filtering by country or more advanced NLP text analysis.

________________________________________

## ⚙️ Threading
**Used:**
- `ExecutorService` (single-threaded) for background work.
- `Handler` (main looper) to return results to the UI.
•	**Why this method was chosen:** Simple implementation in Java without bloating the project with complex libraries.
•	**Prevention of:**
–	**ANR (Application Not Responding):** All network requests and file reads are moved out of the Main Thread.
–	**Memory Leaks:** Shutting down executors in `onDestroy()`.

________________________________________

## 💾 Data Management
•	**Storage locations:** SQLite (metadata), Internal Memory (.txt texts).
•	**Why this method was chosen:** SQLite is ideal for structured data, while the file system is best for large texts.
•	**Ensuring:**
–	Safety: Use of transactions and file existence checks.

________________________________________

## 🌐 Networking
•	**Request execution:** HttpURLConnection (in search) and OkHttp (in PlacesActivity).
•	**Error handling:** Checking status codes, notifying the user via Toasts.
•	**Offline behavior:** The app reports an error but allows working with already downloaded books.

________________________________________

## 🔐 Security (Basic Level)
•	No sensitive user data is present in the app. Only public APIs are used.

________________________________________

## 🧪 Testing
•	**Unit Tests:** Data model verification.
•	**UI Tests:** Basic navigation checks (Espresso).
•	**Checked items:** JSON parsing correctness and DB operation.

________________________________________

## 🐞 Error Handling
•	Checks for empty API responses, missing files, and coordinate parsing errors are implemented.

________________________________________

## ⚡ Performance
•	**Optimizations:** Buffered file reading, result caching in the DB.
•	**Bottlenecks:** Very large text files may take longer to process.

________________________________________

## 🚀 Expansion Possibilities
•	Adding support for more languages for city search.
•	Integration with Google Books API.
•	Offline map mode.
