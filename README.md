<h1 align="center">KFirebaseDatabase</h1><br>
<div align="center">
<a href="https://opensource.org/licenses/Apache-2.0"><img alt="License" src="https://img.shields.io/badge/License-Apache%202.0-blue.svg"/></a>
<a href="https://android-arsenal.com/api?level=21" rel="nofollow">
    <img alt="API" src="https://img.shields.io/badge/API-21%2B-brightgreen.svg?style=flat" style="max-width: 100%;">
</a>
  <img src="https://img.shields.io/badge/Platform-Android-brightgreen.svg?logo=android" alt="Badge Android" />
  <img src="https://img.shields.io/badge/iOS-15%2B-blue.svg?logo=apple" alt="iOS 15+ Badge" />

<a href="https://github.com/the-best-is-best/"><img alt="Profile" src="https://img.shields.io/badge/github-%23181717.svg?&style=for-the-badge&logo=github&logoColor=white" height="20"/></a>
</div>

<br>

### KFirebaseDatabase is a Kotlin Multiplatform library designed to streamline the integration of Firebase services in your mobile applications. With this library, developers can effortlessly initialize Firebase for both Android and iOS, enabling a unified and efficient development experience

<hr>

[![Maven Central](https://img.shields.io/maven-central/v/io.github.the-best-is-best/kfirebase-database)](https://central.sonatype.com/artifact/io.github.the-best-is-best/kfirebase-database)

KFirebaseDatabase is available on `mavenCentral()`.

## Installation

```kotlin
implementation("io.github.the-best-is-best:kfirebase-database:2.0.0")
```

### iOS (Using Swift Package Manager - SPM)

Make sure to add Firebase as a dependency using Swift Package Manager (SPM).

1. Open your Xcode project.
2. Navigate to `File > Add Packages...`.
3. Enter Firebase repository URL: `https://github.com/firebase/firebase-ios-sdk`
4. Choose `FirebaseRemoteConfig` and add it to your project.

### iosApp

```swift
import Firebase

FirebaseApp.configure()
```

## Usage

```kotlin

@OptIn(ExperimentalTime::class)
@Composable
@Preview
fun App() {
    MaterialTheme {
        val firebaseDatabase = KFirebaseDatabase()
        var readValue by remember { mutableStateOf<String?>(null) }
        var listenValue by remember { mutableStateOf<String?>(null) }

        val scope = rememberCoroutineScope()
        LaunchedEffect(Unit) {
            firebaseDatabase.addObserveValueListener("message").collect {
                val result = it.getOrNull()
                listenValue = result?.toString()
            }
        }

        Scaffold {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeContentPadding()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ElevatedButton(
                    onClick = {
                        // Write a new value to the database
                        val newValue =
                            "Hello, KFirebase! ${Clock.System.now().toEpochMilliseconds()}"
                        scope.launch {
                            firebaseDatabase.write("message", mapOf("text" to newValue))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Text("Write to Database")
                }


                ElevatedButton(
                    onClick = {
                        // Write a new value to the database
                        scope.launch {
                            val value = firebaseDatabase.read("message")
                            value.onSuccess {
                                readValue = it?.toString()
                            }.onFailure {
                                readValue = "Error: ${it.message}"
                            }

                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Text("read to Database")
                }

                Text("Read Value: ${readValue ?: "No data"}", modifier = Modifier.fillMaxWidth())
                Text(
                    "Listen Value: ${listenValue ?: "No data"}",
                    modifier = Modifier.fillMaxWidth()
                )
            }

        }
    }
}
```

## API

```kotlin
expect class KFirebaseDatabase() {
    suspend fun write(path: String, data: Map<String, Any>): Result<Boolean?>
    suspend fun read(path: String): Result<Any?>
    suspend fun writeList(path: String, dataList: List<Map<String, Any>>): Result<Boolean>
    suspend fun readList(path: String): Result<List<Any?>>
    suspend fun delete(path: String): Result<Boolean?>
    suspend fun update(path: String, data: Map<String, Any>): Result<Boolean?>

    // Listen for real-time changes at the specified path
    fun addObserveValueListener(path: String): Flow<Result<Any?>>
}
```
