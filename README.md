# Tech_Tube

Tech_Tube is an Android application designed for exploring technology-related YouTube videos. It features AI-powered search validation, category-based filtering, and a smooth user experience for discovering tech content.

## Features

- **AI-Powered Search**: Uses Groq AI (Llama 3.1) to classify search queries and ensure only technology-related searches are processed.
- **Category Filtering**: Quick access to various tech domains including:
    - Programming
    - AI
    - Web Development
    - Android Development
    - Data Science
    - Cybersecurity
    - DevOps
    - Cloud Computing
- **Infinite Scrolling**: Automatically loads more videos as you scroll down the list.
- **Video Details**: Displays essential information such as channel name, view counts (formatted), and how long ago the video was published.
- **Seamless Integration**:
    - Opens videos directly in the YouTube app (or browser if the app is not installed).
    - Includes a shortcut to external video tools for additional options.
- **Swipe-to-Refresh**: Easily refresh the video list with a simple pull-down gesture.

## Tech Stack

- **Language**: Java
- **Networking**: [Retrofit 2](https://square.github.io/retrofit/) & [OkHttp](https://square.github.io/okhttp/)
- **Image Loading**: [Glide](https://github.com/bumptech/glide)
- **JSON Parsing**: [Gson](https://github.com/google/gson)
- **UI Components**: [Material Design Components](https://material.io/develop/android)
- **Architecture**: MVC (Model-View-Controller) pattern

## Project Structure

- `app/src/main/java/com/example/Tech_Tube/`
    - `network/`: Retrofit clients and service interfaces for YouTube and Groq APIs.
    - `model/`: Data models for API responses.
    - `adapter/`: RecyclerView adapter for the video list.
    - `MainActivity.java`: Main entry point and UI logic.
- `app/src/main/res/`: Layout files and resources.

## Setup Instructions

To run this project, you will need to provide your own API keys.

1.  **YouTube Data API Key**: Obtain a key from the [Google Cloud Console](https://console.cloud.google.com/).
2.  **Groq API Key**: Obtain a key from the [Groq Cloud Console](https://console.groq.com/).
3.  **Local Configuration**: Create a `local.properties` file in the root directory of the project (if it doesn't already exist) and add the following lines:

    ```properties
    API_KEY=YOUR_YOUTUBE_API_KEY
    GROQ_API_KEY=YOUR_GROQ_API_KEY
    ```

4.  **Build and Run**: Open the project in Android Studio, sync Gradle, and run the app on an emulator or physical device.

## Testing

You can run the unit tests using the following command:

```bash
./gradlew test
```
