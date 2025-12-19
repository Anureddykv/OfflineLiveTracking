# 📍 OfflineLiveTracking
​
 **A robust, reliability-focused Android module for continuous live location tracking with zero data loss during offline periods.**
​
 ---
​
 ## 🎯 The Objective
 Modern tracking systems often fail in low-connectivity areas. This module ensures that every coordinate captured is locally persisted and guaranteed to reach the server, maintaining a perfect timeline regardless of the device's network state.
​
 ## 🛠 Tech Stack & Architecture
 - **Language**: Kotlin
 - **Architecture**: MVVM + Repository Pattern
 - **Persistence**: Room Database (SQLite)
 - **Networking**: Retrofit + Gson
 - **Background Processing**: Foreground Service + WorkManager
 - **Location**: FusedLocationProviderClient (Google Play Services)
​
 ---
​
 ## 🚀 Key Features
​
 ### 1. Reliable Foreground Tracking
 Uses a **Foreground Service** to maintain a persistent location listener. This prevents the Android OS from killing the tracking process, even when the app is in the background or the device is under memory pressure.
​
 ### 2. Smart Offline Storage (Local-First)
 Every location coordinate is first saved to a **Room Database** with a `synced` flag. This "Local-First" approach ensures that if a network call fails, the data is never lost.
​
 ### 3. Intelligent Sync Engine
 - **Network-Aware**: Utilizes `ConnectivityManager` to detect network recovery and trigger an immediate sync.
 - **Background Reliability**: Uses **WorkManager** to handle scheduled syncs and automatic retries with exponential backoff.
 - **FIFO Strategy**: Fetches unsynced data in **First-In-First-Out** order to maintain accurate chronological logs on the server.
​
 ### 4. Zero Data Loss
 Records are only marked as `synced = true` after the API returns a **200 OK** response. If the server is down, data remains in the local queue for the next sync attempt.
​
 ### 5. Reboot Recovery (Bonus)
 Included a `BootReceiver` that automatically resumes the tracking service after a device reboot, ensuring gaps in data are minimized.
​
 ---
​
 ## 📡 API Contract (JSON)
 Logs are batched and delivered in the following format:
​
 ```json
 [
   {
     "employeeId": "EMP001",
     "latitude": 28.6139,
     "longitude": 77.2090,
     "accuracy": 10.5,
     "timestamp": 1712230429000,
     "speed": 1.8
   }
 ]
 ```
​
 ## 📂 Project Structure
 - `ui`: Activity and UI logic.
 - `service`: Foreground Service and BroadcastReceivers.
 - `data/local`: Room Database, Entities, and DAOs.
 - `data/remote`: Retrofit interfaces and network clients.
 - `repository`: Single source of truth for data operations.
 - `worker`: WorkManager logic for background synchronization.
