package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

// Label to minutes. WorkManager's shortest allowed period is 15 minutes.
val INTERVALS = listOf(
    "15 min" to 15L,
    "30 min" to 30L,
    "1 hour" to 60L,
    "3 hours" to 180L,
    "1 day" to 1440L
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Screen() } }
    }
}

fun scheduleRotation(ctx: Context) {
    val request = PeriodicWorkRequestBuilder<WallpaperWorker>(
        Prefs.intervalMinutes(ctx), TimeUnit.MINUTES
    ).build()
    WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
        "rotation",
        ExistingPeriodicWorkPolicy.UPDATE,
        request
    )
}

@Composable
fun Screen() {
    val ctx = LocalContext.current
    var selected by remember { mutableStateOf(Prefs.intervalMinutes(ctx)) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            ctx.contentResolver.takePersistableUriPermission(
                it, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            Prefs.saveFolder(ctx, it)
            scheduleRotation(ctx)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = { picker.launch(null) }) {
            Text("Choose wallpaper folder")
        }

        Spacer(Modifier.height(24.dp))
        Text("Change every:")
        Spacer(Modifier.height(8.dp))

        INTERVALS.forEach { (label, minutes) ->
            Button(onClick = {
                Prefs.saveInterval(ctx, minutes)
                selected = minutes
                scheduleRotation(ctx)
            }) {
                Text(if (selected == minutes) "✓ $label" else label)
            }
            Spacer(Modifier.height(6.dp))
        }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = {
            WorkManager.getInstance(ctx).enqueue(
                OneTimeWorkRequestBuilder<WallpaperWorker>().build()
            )
        }) {
            Text("Change wallpaper now")
        }
    }
}