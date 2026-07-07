# Networking Classes: BookApiResponse, BookDetails, Formats

## 1. General Information
These classes are "Data Transfer Objects" (DTOs). They are specifically designed to match the structure of the data coming from the **Gutendex API**. They help the **Gson** library convert JSON text from the web into Java objects.

## 2. Detailed Breakdown

### BookApiResponse
*   **Purpose:** The top-level container for a search result.
*   **Fields:** `results` (A list of `Book` objects).
*   **Logic:** When you search for "Shakespeare", the API sends back one big package containing many books. This class represents that package.

### BookDetails
*   **Purpose:** Holds the specific "Formats" (links) for a single book.
*   **Fields:** `formats` (A Map/Dictionary of links).
*   **Logic:** Once you click a book, the app asks for its specific download links.

### Formats
*   **Purpose:** Filters the many links provided by the API.
*   **Methods:** `getPotentialPlainTextUrls()`.
*   **Logic:** The API provides links for PDF, EPub, and Text. This class looks through them and ignores "ZIP" files or "HTML" files, focusing only on "Plain Text" which the app can easily read.

## 8. Simplified explanation
These classes are like **Translation Templates**. The Internet speaks one language (JSON), and our app speaks another (Java). These templates tell the app: "When you see the word 'results' in the internet text, put it into our Java list of books."
