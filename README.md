<p align="center">
  <img src="docs/screenshots/feature_graphic.png" alt="Recipe Studio Banner" width="100%" />
</p>

<h1 align="center">Recipe Studio</h1>

<p align="center">
  A modern Android recipe &amp; guided cooking application built with <strong>Kotlin</strong>, <strong>Jetpack Compose</strong>, <strong>Ktor</strong>, and <strong>Firebase Firestore</strong>.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Min%20SDK-24-3DDC84?logo=android&logoColor=white" alt="Min SDK 24" />
  <img src="https://img.shields.io/badge/Target%20SDK-36-3DDC84?logo=android&logoColor=white" alt="Target SDK 36" />
  <img src="https://img.shields.io/badge/Firebase-Firestore-FFCA28?logo=firebase&logoColor=black" alt="Firebase Firestore" />
  <img src="https://img.shields.io/badge/License-MIT-blue" alt="MIT License" />
</p>

---

## Overview

**Recipe Studio** combines curated remote recipes from the DummyJSON REST API with user-created recipes synced through Firebase Firestore and cached locally for offline resilience. It includes dynamic ingredient scaling, a hands-free step-by-step cooking mode with smart timers, per-device private recipes, and a built-in grocery checklist.

---

## Screenshots

| Home & Discovery | Recipe Details & Scaling | Guided Cooking Timer |
| :---: | :---: | :---: |
| <img src="docs/screenshots/shot_1_home.png" alt="Home Screen" width="240" /> | <img src="docs/screenshots/shot_2_details.png" alt="Recipe Details" width="240" /> | <img src="docs/screenshots/shot_3_timer.png" alt="Cooking Mode Timer" width="240" /> |

| Grocery Checklist | Public & Private Recipes | Ratings & Reviews |
| :---: | :---: | :---: |
| <img src="docs/screenshots/shot_4_grocery.png" alt="Shopping List" width="240" /> | <img src="docs/screenshots/shot_5_privacy.png" alt="Privacy Controls" width="240" /> | <img src="docs/screenshots/shot_6_rating.png" alt="Ratings" width="240" /> |

---

## Key Features

- **Recipe Discovery, Search & Filtering:** Browse recipes by cuisine category, search by name/ingredients, apply quick filters (`Favorites`, `My Recipes`, `Private`, `< 30 Mins`, `< 400 Cal`, `4.5+ Rated`), and sort by time, rating, name, or calories.
- **Dynamic Ingredient Scaling:** Adjust serving sizes on the fly (`IngredientScaler`), accurately scaling whole numbers, fractions (`1/2`), mixed fractions (`1 1/2`), and prefixed ingredient labels.
- **Hands-Free Cooking Mode:** Step-by-step instruction walkthrough with automatic step duration parsing (e.g., `"15 mins"`) into an interactive countdown timer (`Start`, `Pause`, `Reset`).
- **Custom Recipes & Privacy Sync:** Create, edit, and delete custom recipes stored in **Firebase Firestore** (`custom_recipes`) with offline JSON caching and per-device `Public` / `Private` visibility.
- **Smart Grocery List:** Send scaled recipe ingredients directly to a locally persisted shopping checklist with check-off and clear-completed actions.
- **Favorites & Ratings:** Bookmark favorite recipes and submit ratings persisted locally and synced for custom recipes.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin `2.2.10` |
| **UI Framework** | Jetpack Compose + Material 3 |
| **Navigation** | Type-Safe Navigation Compose (`@Serializable` routes) |
| **Networking** | Ktor Client (`Android` engine + `ContentNegotiation`) |
| **Serialization** | `kotlinx.serialization` JSON |
| **Cloud Backend** | Firebase Firestore (`firebase-bom`) |
| **Image Loading** | Coil 3 (`coil-compose`, `coil-network-okhttp`) |
| **Local Storage** | App-private JSON file persistence & `SharedPreferences` |
| **Testing** | JUnit 4 unit tests & AndroidX Compose UI Test |

---

## Architecture & Project Structure

The project follows **MVVM** with a **Repository Pattern** separating data sources (`Remote API`, `Firestore`, `Local JSON Cache`) from UI state and Jetpack Compose screens:

```text
app/src/main/java/com/example/myrecipeapp/
├── data/
│   ├── local/               # Offline JSON persistence & ShoppingItem model
│   ├── remote/              # Ktor client, DummyJSON API service, Firestore service & DTOs
│   └── repository/          # RecipeRepositoryImpl (API + Firestore + local cache merge)
├── domain/
│   └── repository/          # RecipeRepository interface
├── presentation/
│   ├── componants/          # Reusable UI components (MyTopBar, LoadingIndicator, ErrorMessage)
│   ├── navigation/          # Type-safe Routes & RecipeNavHost
│   ├── screen/              # Splash, Home, RecipeDetails, CookingMode, ShoppingList, AddRecipe
│   ├── utils/               # IngredientScaler utility
│   └── viewmodels/          # Home, RecipeDetails, CookingMode, ShoppingList, AddRecipe ViewModels
├── ui/theme/                # Material 3 Colors, Typography & Theme
├── MainActivity.kt
└── RecipeApplication.kt
```

---

## Unit Tests

Core business logic is covered by JUnit unit tests under `app/src/test/java/com/example/myrecipeapp/`:

- [`IngredientScalerTest`](app/src/test/java/com/example/myrecipeapp/IngredientScalerTest.kt) — whole numbers, fractions, mixed fractions, prefixed strings, and edge cases
- [`FirestoreDataParserTest`](app/src/test/java/com/example/myrecipeapp/FirestoreDataParserTest.kt) — resilient parsing of messy Firestore numeric/string fields
- [`RatingCalculationTest`](app/src/test/java/com/example/myrecipeapp/RatingCalculationTest.kt) — new and updated average rating math
- [`RecipeFilterSortTest`](app/src/test/java/com/example/myrecipeapp/RecipeFilterSortTest.kt) — search, category/quick filters, privacy filtering, and sorting
- [`RecipeValidationTest`](app/src/test/java/com/example/myrecipeapp/RecipeValidationTest.kt) — custom recipe form validation rules

Run all unit tests locally:

```bash
./gradlew testDebugUnitTest
```

---

## Getting Started

### Prerequisites
- Android Studio (Ladybug / Meerkat or newer)
- JDK 11+ (CI uses JDK 17)
- Android SDK with API 36 / 37

### Build & Run
1. Clone the repository:
   ```bash
   git clone https://github.com/rutujasonawane0606-del/MyRecipeApp.git
   cd MyRecipeApp
   ```
2. Open the project in Android Studio and let Gradle sync.
   > **Note:** A sample Firebase configuration (`app/google-services.json`) is included for Firestore connectivity. To connect your own Firebase project, replace `app/google-services.json` from the Firebase Console and enable Cloud Firestore.
3. Build or run via Gradle:
   ```bash
   ./gradlew assembleDebug
   ```

---

## License

This project is licensed under the [MIT License](LICENSE).
