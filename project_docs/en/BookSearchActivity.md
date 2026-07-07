# Class Description: BookSearchActivity

## 1. General Information
*   **Class Name:** `BookSearchActivity`
*   **Type:** Activity
*   **Assigning a class in an application:** This is the main search screen of the application. It allows users to search for classical books by language, author, and year using the Gutendex API. It is responsible for fetching a list of books and saving selected book details to the local database.
*   **How it interacts with other components:**
    *   **Starts from:** `Start` Activity.
    *   **Launches:** `PlacesActivity` after a book is selected.
    *   **Uses:** `DatabaseHelper` to save book information.
    *   **Models:** Uses `Book`, `BookApiResponse`, and `BookDetails` for data parsing (JSON).

## 2. Variables (Class Fields)

| Name | Type | Purpose | Where is it used |
| :--- | :--- | :--- | :--- |
| `spLanguage` | `Spinner` | Dropdown list for language selection | `initViews`, `setupSpinner`, `setupClickListeners` |
| `etAuthor` | `EditText` | Text field for entering author name | `initViews`, `setupClickListeners` |
| `etYears` | `EditText` | Text field for entering search year | `initViews`, `setupClickListeners` |
| `btnSearch` | `Button` | Button to trigger the search | `initViews`, `setupClickListeners`, `searchBooks` |
| `lvBooks` | `ListView` | List to display search results | `initViews`, `setupListView` |
| `progressBar` | `ProgressBar` | Visual indicator for background tasks | Throughout search and save methods |
| `adapter` | `ArrayAdapter<String>` | Connects the book list to the UI | `setupListView`, `updateListView` |
| `booksList` | `List<Book>` | Stores the list of `Book` objects from the API | `setupListView`, `searchBooks`, `updateListView` |
| `dbHelper` | `DatabaseHelper` | Interface for SQLite database operations | `onCreate`, `saveBookInfoAndProceed` |
| `executor` | `ExecutorService` | Manages background threads for network tasks | `searchBooks`, `saveBookInfoAndProceed`, `onDestroy` |
| `mainHandler` | `Handler` | Allows updating the UI from background threads | Throughout background tasks |

## 3. Classroom Methods

### Method name: `onCreate`
*   **Type:** `protected`
*   **Return value:** `void`
*   **Parameters:** `savedInstanceState` (`Bundle`) - stored state of the activity.
*   **Logic:** Sets the UI layout, initializes variables, and calls setup methods for the Spinner, ListView, and click listeners.
*   **When called:** When the Activity is first created.

### Method name: `searchBooks`
*   **Type:** `private`
*   **Return value:** `void`
*   **Parameters:** `lang` (String), `author` (String), `years` (String).
*   **Logic:**
    1. Shows the `ProgressBar`.
    2. Uses `executor` to run a network request to `gutendex.com`.
    3. Parses the JSON response into `BookApiResponse` using the `Gson` library.
    4. Updates the UI on the main thread via `mainHandler` to show the results in the `ListView`.
*   **When called:** When the user clicks the "Search" button.

### Method name: `saveBookInfoAndProceed`
*   **Type:** `private`
*   **Return value:** `void`
*   **Parameters:** `book` (`Book`) - the selected book.
*   **Logic:**
    1. Fetches detailed book info from the API.
    2. Selects the best text format URL using `findBestUrl`.
    3. Saves the book metadata to the local SQLite database via `dbHelper`.
    4. Navigates to `PlacesActivity`.
*   **When called:** When a user clicks on an item in the search results list.

## 4. Lifecycle
*   **`onCreate()`:** Called when the app starts. Initializes the screen and data connections.
*   **`onDestroy()`:** Called when the Activity is closed. Shuts down the `executor` to prevent memory leaks.

## 5. Interface Interaction (UI)
*   **`Spinner` (`sp_language`):** Used to pick a language code (e.g., "en", "ru").
*   **`EditText` (`et_author`, `et_years`):** User inputs search filters.
*   **`Button` (`btn_search`):** Starts the API request.
*   **`ListView` (`lv_books`):** Displays a scrollable list of books found.
*   **`ProgressBar` (`progress_bar`):** Spinny circle that shows "work in progress".

## 6. Interaction with other components
*   **Intents:** Uses `Intent` to pass the `bookId` and `bookTitle` to `PlacesActivity`.
*   **API:** Connects to `https://gutendex.com/books`.
*   **Database:** Saves book details so that the next screen knows what to download.

## 7. General logic of the class
1. User enters search criteria.
2. App asks the internet for books.
3. User picks a book.
4. App downloads extra details, saves them in a local "notebook" (database), and switches to the map screen.

## 8. Simplified explanation
Imagine you are at a huge library (the Internet). **BookSearchActivity** is the **Librarian**. You tell the librarian what you want (author, year), and they go to the back room (API) to bring you a list. When you point at a book you like, the librarian writes down its location in a logbook (Database) and gives you a ticket (Intent) to go to the next room where you can see a map of the book.
