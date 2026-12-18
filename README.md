# YouTube Video Search

Android application built with Java and XML. It searches YouTube videos through YouTube Data API v3 and displays results in a RecyclerView.

## Requirements
- Android Studio with Android SDK Platform 35 installed
- JDK 17 (Android Studio's Embedded JDK is recommended)
- YouTube Data API v3 enabled in a Google Cloud project

## Setup
1. Extract the ZIP and open the `YouTubeVideoSearchApp_FIXED` folder in Android Studio.
2. Set **Gradle JDK** to **Embedded JDK (JDK 17)** under Settings > Build, Execution, Deployment > Build Tools > Gradle.
3. Open `app/src/main/java/com/example/youtubesearch/ApiConfig.java`.
4. Replace `YOUR_API_KEY_HERE` with your own YouTube Data API key.
5. Sync Gradle and run the app.

Do not publish your API key in a public GitHub repository. Restrict the key in Google Cloud Console and keep it out of source control.

## Features
- Search by keyword using a button or keyboard search action.
- RecyclerView results showing title, description, channel, publication date, and thumbnail.
- Glide image loading.
- ProgressBar while the request is running.
- Empty-input, empty-result, network, and API error handling.
- Cancels a previous request when a new search starts.

## Libraries
- AndroidX AppCompat
- Material Components
- RecyclerView
- Retrofit + Gson
- Glide
