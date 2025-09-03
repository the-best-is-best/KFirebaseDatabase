package io.github.tbib.kfirebase_database_app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.firebase_database.KFirebaseDatabase
import kotlinx.coroutines.launch
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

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