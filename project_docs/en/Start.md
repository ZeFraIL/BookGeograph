# Class Description: Start

## 1. General Information
*   **Class Name:** `Start`
*   **Type:** Activity
*   **Assigning a class in an application:** This is the entry point (Splash Screen) of the app. It displays the branding and provides a simple "Start" button to enter the main functionality.
*   **How it interacts with other components:**
    *   **Launches:** `BookSearchActivity`.

## 2. Variables (Class Fields)
| Name | Type | Purpose |
| :--- | :--- | :--- |
| `bStart` | `Button` | The main button to enter the app |

## 3. Classroom Methods
### Method name: `onCreate`
*   **Logic:**
    1. Installs the `SplashScreen` (a modern Android feature for app startup).
    2. Enables `EdgeToEdge` display (making the app go behind the status bar).
    3. Sets up a click listener on `bStart` to open the search screen.

## 8. Simplified explanation
**Start** is like the **Front Door** of a house. It welcomes you and has one big handle (the button) that lets you inside.
