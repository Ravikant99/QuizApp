# Android Quiz App


A modern Android Quiz Application built with Kotlin, implementing MVVM architecture, Navigation Component, and Material Design principles.


## Screenshots
<p align="center">
  <img src="https://github.com/user-attachments/assets/7d5e6e3e-9012-46c8-aac4-bf2bcb215435" width="30%" />
  <img src="https://github.com/user-attachments/assets/39fef59f-a56d-4b73-893e-e05f45d02c95" width="30%" />
  <img src="https://github.com/user-attachments/assets/88ca0353-c7ea-4c4a-9fa0-7df0f3cec1e0" width="30%" />
</p>

## App Video Demo and Apk Link 
```bash
    https://drive.google.com/drive/folders/1lZK5DX6po9XP3SztP-4lROWP7oj7Tn1I?usp=sharing
```


## Prerequisites
- **Android Studio** Hedgehog (2023.1.1) or later
- **JDK** 11 or higher
- **Android SDK** API Level 24 or higher
- **Gradle** 8.11.2 or higher


### Installation


1. **Clone the repository**
   ```bash
   git clone https://github.com/Ravikant99/QuizApp.git
   cd QuizApp
   ```


2. **Open in Android Studio**
   - Open Android Studio
   - Select `File > Open`
   - Navigate to the cloned directory
   - Click `OK`


3. **Sync Project**
   - Android Studio will automatically sync Gradle
   - Wait for dependencies to download


4. **Run the app**
   - Connect an Android device or start an emulator
   - Click the `Run` button (▶️) or press `Shift + F10`


### Building APK


#### Debug Build
```bash
./gradlew assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`


#### Release Build
```bash
./gradlew assembleRelease
```
Output: `app/build/outputs/apk/release/app-release.apk`
## Features


### 1. Dynamic Quiz Engine
- Fetches questions from a remote API
- Multiple-choice questions with instant validation 
- Color-coded feedback (green = correct, red = wrong)


### 2. Smart Quiz Flow
- Auto-Skip questions after 2 seconds of option selection
- Skip questions without penalty and with smooth animations
- Visual progress indicator at the top bar of the application


### 3. Streak & Achievement System
- Tracks consecutive correct answers
- Animate the streak badge at 3+ correct
- Longest streak tracking using a counter


### 4. Results & Performance Insights
- Final score summary shown after the last question with Score percentage, skipped questions and streak.
- with an Interactive message and icon based on the percentage achieved
- Restart option with full state reset and an exit button to close the application


### 5. Modern UI/UX
- Used Material Design components
- Smooth animations and micro-interactions
- Responsive layout for all screen sizes
- State preserved on configuration changes using ViewModel








## Key Features Explanation


### 1. Streak Tracking System
```kotlin
// Tracks consecutive correct answers
- Correct answer → Streak increases
- Wrong answer → Streak resets to 0
- Skip question → Streak resets to 0
- Streak ≥ 3 → Badge lights up with animation
```


### 2. Auto-Skip Mechanism
```kotlin
// After answer selection:
1. Show correct/wrong feedback (instant)
2. Wait 2 seconds
3. Automatically move to next question
4. Cancelable by user action
```


### 3. Navigation Flow
```
Splash Screen → Quiz Screen → Results Screen
                     ↑              │
                     └──(Restart)───┘
```


### 4. State Management
All quiz state is stored inside a `QuizState` data class
```kotlin
data class QuizState(
    val currentQuestionIndex: Int,
    val correctAnswers: Int,
    val skippedQuestions: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val isAnswerRevealed: Boolean
)
```


## Dependencies


### Core Dependencies
```gradle
// Android Jetpack
androidx.core:core-ktx:1.17.0
androidx.appcompat:appcompat:1.7.1
androidx.constraintlayout:constraintlayout:2.2.1
androidx.fragment:fragment-ktx:1.8.9


// Material Design
com.google.android.material:material:1.13.0


// Navigation
androidx.navigation:navigation-fragment-ktx:2.8.7
androidx.navigation:navigation-ui-ktx:2.8.7


// Lifecycle
androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.4
androidx.lifecycle:lifecycle-livedata-ktx:2.9.4


// Networking
com.squareup.retrofit2:retrofit:2.9.0
com.squareup.retrofit2:converter-gson:2.9.0
com.squareup.okhttp3:okhttp:4.12.0
com.squareup.okhttp3:logging-interceptor:4.12.0


// JSON Parsing
com.google.code.gson:gson:2.13.2


// Coroutines
org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2


// Splash Screen
androidx.core:core-splashscreen:1.2.0
```


## App Flow


```
1. Launch App
   ↓
2. Splash Screen will appear
   ↓
3. Fetch Questions from API
   ↓
   ├─ Success → Show Quiz Questions with 4 options
   └─ Error → Show Error on Screen with Retry Button 
   ↓
4. Quiz Screen
   - Display a question with 4 options
   - User selects answer
   - Show correct/wrong answer with green and red border colour
   - Also updated the streak badge on the upper-right corner of the quiz screen
   - Auto-Skip the questions after 2s of options selected, OR the user can skip
   ↓
5. Repeat for all questions and after the last question
   ↓
6. Results Screen Appears
   - Interactive Dynamic Icon and Message based on percentage achieved
   - Which Display score (correct/total) and percentage
   - Display statistics:
     • Correct answers
     • Skipped questions
     • Longest streak
   - Also, there are options to restart or exit
```


## Network Configuration
- **Timeout:** 30 seconds (connect, read, write) - configured with 30-second timeouts for stable API communication.
- **Logging:** A logging interceptor (BODY level) is enabled to print full HTTP requests and responses for debugging.
- **Error Handling:** Graceful error handling with a retry mechanism.




## Configuration


### Changing API Endpoint
Update the base URL in `RetrofitClient.kt`:
```kotlin
private const val BASE_URL = "https://your-api-url.com/"
```


### Adjusting Auto-Skip Questions Delay
Modify the constant in `QuizFragment.kt`:
```kotlin
companion object {
    private const val AUTO_SKIP_TIMER_DELAY = 2000L // milliseconds
}
```




## Architecture Overview


The app follows a clean **MVVM (Model–View–ViewModel)** architecture with a **Repository-based data layer**.  
The View (Fragment) only handles UI and user interaction, while the ViewModel manages all quiz logic.  
The Repository fetches questions from a remote API using Retrofit.


  


```
   View (Quiz Fragment, Result Fragment)
     ↓ observes LiveData
   ViewModel (QuizViewModel)
     ↓ interacts with
   Repository (QuizRepository)
     ↓ calls
   Data Sources (Remote API - Retrofit)
```


## Layers Explained


### **1. View Layer (UI)**
The View layer includes:
- **MainActivity** → Hosts fragments (Single Activity Architecture) - Handle Navigation
- **QuizFragment** → Displays the current question, options, streak badge, skip button  
- **ResultsFragment** → Shows final score, skipped count, longest streak  


### **2. ViewModel Layer**
- **QuizViewModel** → Contains Core logic of the entire quiz  
  - Loads questions from the repository  
  - Tracks current question index  
  - Validates answers  
  - Updates streak count  
  - Handles auto-skip questions after option selection with (2-second delay)  
  - Tracks skipped questions  
  - Exposes LiveData for the UI(quiz fragments) 


- **QuizViewModelFactory**  
  - Supplies the repository dependency to the ViewModel
  - Holds UI state  
  - Makes decisions (correct/wrong, next question)  
  - Survives configuration changes (rotation)  
  - Does not reference Android UI elements 


### **3. Model Layer**
- **QuestionModel** - This layer contains plain Kotlin data classes that represent the API data.
  ```kotlin
  data class QuestionModel(
      val id: Int,
      val question: String,
      val options: List<String>,
      val correctOptionIndex: Int
  )
 


## Architecture Components


- **Single Activity Architecture** — The app uses one Activity (`MainActivity`) and multiple Fragments for clean navigation and better performance.
- **Navigation Component** — Handles screen transitions safely and easily.
- **ViewModel** — Stores and manages UI data (questions, answers, streaks) even when the screen rotates.
- **LiveData** — Automatically updates the UI when quiz data changes.
- **Repository Pattern** — Keeps API logic separate from UI logic, making the app easier to maintain and a data source from where data needs to be fetched either from DB or api.
- **Coroutines** — Runs API calls on background thread using Dispathers.IO and timers (e.g., auto-advance 2 seconds) on background threads.
- **ViewBinding** — Gives type-safe access to XML views without `findViewById()`.


---


##  Tech Stack


### Languages & Frameworks
- **Kotlin** — The entire app is written in Kotlin for cleaner, safer, and modern Android development.
- **Android SDK** — Target SDK 36 with support for devices running Android 7.0+ (API 24 and above).
- **XML** — All UI screens are built using XML layouts for precise control over design, structure, and compatibility across devices.


### Architecture & Patterns
- **MVVM** — The UI (Fragment) only displays data, while the ViewModel handles quiz logic, state updates, and communicates with the Repository.
- **Repository Pattern** — `QuizRepository` acts as the single source of truth for fetching quiz questions and handling network results cleanly.
- **Factory Pattern** — `QuizViewModelFactory` provides the required repository dependency to the ViewModel.
- **Observer Pattern** — The UI observes LiveData (quiz state, loading, errors) to update automatically without manual UI refresh.
- **Single Activity Structure** — The app uses one Activity (`MainActivity`) with multiple fragments, keeping navigation simple and lifecycle handling clean.
- **Singleton Pattern** — `RetrofitClient` is implemented as a Kotlin `object` to ensure a single shared Retrofit instance for all API calls, improving performance and reducing memory overhead.




### Networking
- **Retrofit** — Handles the API requests to fetch quiz questions from the remote JSON endpoint.
- **OkHttp** — Used internally by Retrofit for HTTP communication and logging.
- **Gson** — Converts API JSON responses into Kotlin data classes (`QuestionModel`).




### UI/UX
- **Material Components** — Used for polished UI elements like buttons, progress bars, and cards.
- **ConstraintLayout** — Ensures responsive and flexible layouts for different screen sizes.
- **CardView** — Used for question card and structured option layout.
- **Custom Animations** — Smooth fade-in, slide-in, and scale animations enhance the quiz flow and streak badge effect.




### Development Tools
- **Gradle (Kotlin DSL)** — Manages dependencies and build configuration using modern Kotlin-based scripting.
- **Safe Args** — Provides type-safe argument passing between fragments (Quiz → Results).








## 📁 Project Structure


```
QuizApp/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/ravi/quizapp/
│   │   │   │   ├── data/
│   │   │   │   │   ├── api/
│   │   │   │   │   │   ├── QuizApiService.kt          # get/post request
│   │   │   │   │   │   └── RetrofitClient.kt          # retrofit and okhttp builder
│   │   │   │   │   └── repository/
│   │   │   │   │       └── QuizRepository.kt          # Data Source - Api/Db
│   │   │   │   ├── model/
│   │   │   │   │   └── QuestionModel.kt               # data class of Api response
│   │   │   │   ├── ui/
│   │   │   │   │   ├── QuizFragment.kt                # Ui of Quiz Screen
│   │   │   │   │   └── ResultsFragment.kt             # Ui of Quiz Result Screen
│   │   │   │   ├── viewmodel/
│   │   │   │   │   ├── QuizViewModel.kt              # Handle Sate and Configurations
│   │   │   │   │   └── QuizViewModelFactory.kt       # Supplies the repository dependency
│   │   │   │   └── MainActivity.kt                   # Entry Point of Application
│   │   │   ├── res/
│   │   │   │   ├── anim/              # Animations
│   │   │   │   ├── drawable/          # Graphics & shapes
│   │   │   │   ├── layout/            # XML layouts
│   │   │   │   ├── navigation/        # Navigation graph
│   │   │   │   └── values/            # Colors, strings, themes
│   │   │   └── AndroidManifest.xml
│   │   └── test/                      # Unit tests
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml             # Version catalog
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```


## Known Issues


- Gesture Swipping Not Handled Yet
- Not working without Internet Since database(RoomDb) not integrated yet. 


## Future Enhancements


- **Room Database Integration** — Cache questions locally and refresh them from the API periodically for offline functionality.
- **Category & Difficulty Levels** — Add module-wise question sets and difficulty options (Easy, Medium, Hard).
- **User Accounts & Profiles** — Enable login and track user progress, history, and scores.
- **Question & Section Timers** — Introduce countdown timers for questions or entire quiz sections.
- **Social Media Sharing** — Allow users to share their quiz results with an interactive result screen.
- **Dark Mode Support** — Automatically adapt to system theme (light/dark).
- **Multi-Language Support** — Provide localized quiz content in multiple languages.
- **Sound & Haptic Feedback** — Add sound effects, timer beeps (like KBC), and subtle vibrations to enhance the experience.


## Author


**RaviKant Sharma**
- GitHub: [@Ravikant99](https://github.com/ravikant99)
- Email: post2ravikant@gmail.com






