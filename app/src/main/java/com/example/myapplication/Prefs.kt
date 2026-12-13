package com.example.myapplication

import android.content.Context
import android.net.Uri

object Prefs {
    private const val NAME = "wallpaper_prefs"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun folderUri(ctx: Context): Uri? =
        prefs(ctx).getString("folder", null)?.let(Uri::parse)

    fun saveFolder(ctx: Context, uri: Uri) =
        prefs(ctx).edit().putString("folder", uri.toString()).apply()

    fun lastImage(ctx: Context): String? = prefs(ctx).getString("last", null)

    fun saveLastImage(ctx: Context, uri: String) =
        prefs(ctx).edit().putString("last", uri).apply()

    fun intervalMinutes(ctx: Context): Long =
        prefs(ctx).getLong("interval", 60L)

    fun saveInterval(ctx: Context, minutes: Long) =
        prefs(ctx).edit().putLong("interval", minutes).apply()
}