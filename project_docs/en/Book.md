# Class Description: Book

## 1. General Information
*   **Class Name:** `Book`
*   **Type:** Normal Class (POJO - Plain Old Java Object)
*   **Assigning a class in an application:** This class acts as a data container for a book's metadata. It stores the unique ID, title, author information, and the locations (both online and local) of the book's text.
*   **How it interacts with other components:**
    *   **Created by:** `BookSearchActivity` when parsing API results.
    *   **Stored by:** `DatabaseHelper` in the SQLite database.
    *   **Used by:** `PlacesActivity` to know which file to download or scan.

## 2. Variables (Class Fields)

| Name | Type | Purpose |
| :--- | :--- | :--- |
| `id` | `int` | Unique identifier from Project Gutenberg |
| `title` | `String` | The full title of the book |
| `authors` | `List<Author>` | A list of people who wrote the book |
| `url` | `String` | The web link to download the plain text |
| `localPath` | `String` | The address of the file on the phone's storage |

## 3. Classroom Methods
This class primarily uses **Getters and Setters**.
*   **Getters (e.g., `getTitle()`):** Used to "get" the value of a private variable.
*   **Setters (e.g., `setTitle()`):** Used to "set" or update the value of a private variable.

## 7. General logic of the class
It is a "passive" class. It doesn't perform actions like searching or downloading. It just holds the information so that other classes can pass it around easily.

## 8. Simplified explanation
**Book** is like a **Library Card**. It doesn't contain the whole story itself, but it has the title, the author's name, and a note saying exactly which shelf (URL or local path) the book is sitting on.
