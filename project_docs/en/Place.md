# Class Description: Place

## 1. General Information
*   **Class Name:** `Place`
*   **Type:** Normal Class
*   **Assigning a class in an application:** This class represents a geographic location (usually a city) that was discovered within the text of a book. It stores the name, coordinates, and how many times it was mentioned.
*   **How it interacts with other components:**
    *   **Created by:** `PlacesActivity` during the text scanning process.
    *   **Used by:** `PlacesActivity` to draw markers on the map.
    *   **Stored by:** `DatabaseHelper` (optionally) for caching.

## 2. Variables (Class Fields)

| Name | Type | Purpose |
| :--- | :--- | :--- |
| `bookId` | `int` | Connects this place to a specific book |
| `name` | `String` | The name of the city (e.g., "London") |
| `lat` | `double` | Latitude (North/South coordinate) |
| `lng` | `double` | Longitude (East/West coordinate) |
| `mentions` | `int` | Count of how many times the city appeared in the text |

## 8. Simplified explanation
**Place** is like a **Push-pin** with a note attached. The pin tells you exactly where on the globe to look (coordinates), and the note tells you the name of the city and how many times the author talked about it.
