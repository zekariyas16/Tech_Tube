# Tech_Tube

Tech_Tube is a feature-rich Android application designed for developers and technology enthusiasts to explore and discover high-quality tech content from YouTube. The app leverages AI to ensure search relevance and provides a specialized environment for tech-focused video consumption.

## 🚀 Features

-   **AI-Powered Search Validation**: Integrated with **Groq AI (Llama 3.1)** to intelligently classify search queries, ensuring only technology-related results are processed.
-   **AI Chat Assistant**: A built-in technology assistant that can answer your tech questions and discuss topics directly within the app.
-   **Category-Based Filtering**: Quick access to curated tech domains using a sleek Chip interface:
    -   Programming & Software Engineering
    -   Artificial Intelligence & Machine Learning
    -   Web & Mobile Development (Android/React)
    -   Data Science & Analytics
    -   Cybersecurity & Ethical Hacking
    -   DevOps & Cloud Computing (AWS/Azure)
-   **Dynamic Video Discovery**:
    -   **Infinite Scrolling**: Seamlessly load more videos as you explore.
    -   **Swipe-to-Refresh**: Quickly update the feed with the latest content.
    -   **Real-time Statistics**: View formatted view counts and relative upload times (e.g., "2 days ago").
-   **Seamless Integration**:
    -   Directly launches videos in the YouTube app for the best viewing experience.
    -   Fallback to web browser if the YouTube app is unavailable.
    -   External tool integration via a dedicated shortcut for additional video options.

## 🛠 Tech Stack

-   **Language**: Java
-   **Networking**:
    -   [Retrofit 2](https://square.github.io/retrofit/) & [OkHttp](https://square.github.io/okhttp/) for API communication.
-   **Image Loading**: [Glide](https://github.com/bumptech/glide) for efficient thumbnail caching and display.
-   **JSON Parsing**: [Gson](https://github.com/google/gson) for handling YouTube and Groq API responses.
-   **UI/UX**:
    -   [Material Design 3](https://m3.material.io/) Components.
    -   `SwipeRefreshLayout` for intuitive content refreshing.
    -   `RecyclerView` with custom adapters for smooth list performance.
-   **Architecture**: MVC (Model-View-Controller) pattern.

## 📂 Project Structure

```text
app/src/main/java/com/example/Tech_Tube/
├── adapter/          # RecyclerView adapters for Videos and Chat
├── model/            # Data models for YouTube and Groq API responses
├── network/          # Retrofit service interfaces and API clients
├── MainActivity.java # Main feed, search, and category logic
└── ChatActivity.java # AI Assistant chat interface and logic
```

## ⚙️ Setup Instructions

To run this project, you will need to provide your own API keys for the services used.

1.  **YouTube Data API Key**:
    -   Create a project in the [Google Cloud Console](https://console.cloud.google.com/).
    -   Enable the "YouTube Data API v3".
    -   Generate an API Key.

2.  **Groq API Key**:
    -   Sign up at the [Groq Cloud Console](https://console.groq.com/).
    -   Generate a new API Key for the Llama 3.1 model.

3.  **Local Configuration**:
    -   Create a `local.properties` file in the root directory of the project.
    -   Add your keys:
        ```properties
        API_KEY=YOUR_YOUTUBE_API_KEY
        GROQ_API_KEY=YOUR_GROQ_API_KEY
        ```

4.  **Build and Run**:
    -   Open the project in **Android Studio**.
    -   Sync the project with Gradle files.
    -   Run on an emulator or a physical Android device.

## 🧪 Testing

The project includes unit tests for core models and utilities. You can run them via Android Studio or the command line:

```bash
./gradlew test
```
