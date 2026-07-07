# Data Models (POJO Classes)

These are "Plain Old Java Objects" used to represent data. They don't have complex logic; they just hold information.

## 1. Class: Book
*   **Purpose:** Represents a single book from the library.
*   **Fields:** `id`, `title`, `authors` (List), `url` (download link), `localPath` (where it's saved on the phone).
*   **Analogy:** A digital library card.

## 2. Class: Place
*   **Purpose:** Represents a geographic location found in a book.
*   **Fields:** `name` (city name), `lat`/`lng` (coordinates), `mentions` (how many times it appeared).
*   **Analogy:** A pin on a map with a counter.

## 3. Class: BookApiResponse / BookDetails
*   **Purpose:** These are helper classes for the `Gson` library. When the app receives a text response from the API, Gson uses these classes to "translate" that text into Java objects.
*   **Analogy:** A translation dictionary for computer languages.
