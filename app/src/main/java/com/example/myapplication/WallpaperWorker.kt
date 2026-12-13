package com.example.myapplication

import android.app.WallpaperManager
import android.content.Context
import androidx.documentfile.provider.DocumentFile
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WallpaperWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val ctx = applicationContext
        val folderUri = Prefs.folderUri(ctx) ?: return@withContext Result.success()
        val folder = DocumentFile.fromTreeUri(ctx, folderUri)
            ?: return@withContext Result.failure()

        val images = folder.listFiles().filter { it.type?.startsWith("image/") == true }
        if (images.isEmpty()) return@withContext Result.success()

        val candidates = images.filter { it.uri.toString() != Prefs.lastImage(ctx) }
            .ifEmpty { images }
        val pick = candidates.random()

        ctx.contentResolver.openInputStream(pick.uri)?.use { stream ->
            WallpaperManager.getInstance(ctx).setStream(
                stream,
                null,
                true,
                WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
            )
        }
        Prefs.saveLastImage(ctx, pick.uri.toString())
        Result.success()
    }
}