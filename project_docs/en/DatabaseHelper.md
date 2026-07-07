# Class Description: DatabaseHelper

## 1. General Information
*   **Class Name:** `DatabaseHelper`
*   **Type:** Normal Class (extends `SQLiteOpenHelper`)
*   **Assigning a class in an application:** This class manages the local SQLite database. It is responsible for creating tables, upgrading the database schema, and performing operations like inserting and retrieving book and place information.
*   **How it interacts with other components:**
    *   **Used by:** `BookSearchActivity` to save books and `PlacesActivity` to retrieve book data.
    *   **Data Models:** It uses `Book` and `Place` objects to map data between the Java code and SQL tables.

## 2. Variables (Class Fields)

| Name | Type | Purpose | Where is it used |
| :--- | :--- | :--- | :--- |
| `DATABASE_NAME` | `String` | The filename of the database on disk | `super` constructor |
| `TABLE_BOOKS` | `String` | Name of the table that stores books | `onCreate`, `insertBook`, `getBookInfo` |
| `COLUMN_ID` | `String` | ID column name | Table creation and queries |
| `COLUMN_LOCAL_PATH` | `String` | Stores where the downloaded book file is kept | `insertBook`, `updateBookLocalPath` |

## 3. Classroom Methods

### Method name: `onCreate`
*   **Type:** `public`
*   **Return value:** `void`
*   **Parameters:** `db` (`SQLiteDatabase`).
*   **Logic:** Runs SQL commands to create two tables: `books` (for metadata) and `places` (for geographic mentions).
*   **When called:** When the app is opened for the very first time.

### Method name: `insertBook`
*   **Type:** `public`
*   **Return value:** `long` (the row ID)
*   **Parameters:** `book` (`Book`).
*   **Logic:**
    1. Opens the database for writing.
    2. Packages book data into `ContentValues`.
    3. Saves the data using `insertWithOnConflict` (which updates the record if the ID already exists).
*   **When called:** When a user selects a book from the search results.

## 7. General logic of the class
It acts as the "Memory" of the application. Without this class, the app would forget every book you searched for as soon as you closed it.

## 8. Simplified explanation
**DatabaseHelper** is like a **Filing Cabinet**. It creates drawers (tables) and provides tools (methods) to put files in or take them out. It makes sure that your data is organized and stays safe even if the phone is turned off.
