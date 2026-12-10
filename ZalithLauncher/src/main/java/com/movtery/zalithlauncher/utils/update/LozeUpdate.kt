/*
 * Loze Launcher
 * A fork of Zalith Launcher 2 (Copyright (C) 2025-2026 MovTery and contributors),
 * licensed under the GNU General Public License v3.0 or later.
 */

package com.movtery.zalithlauncher.utils.update

import android.content.Context
import android.content.pm.PackageInfo
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * A published Loze release, as described by latest.json in the public repo.
 */
data class LozeRelease(
    val versionName: String,
    val versionCode: Int,
    val apkUrl: String,
    val notes: String
)

/**
 * The update check.
 *
 * The published repo keeps one small file, latest.json, at its root. That file is
 * the only thing this reads: the version it names, the APK it points at, and a
 * short note. Publishing a new version is: build, create the release with the APK
 * attached, and rewrite latest.json. Nothing else in the app has to change.
 *
 * It runs off the main thread and fails quietly. An update check that cannot reach
 * the network must never get in the way of starting the game.
 */
object LozeUpdate {

    /** Where the published releases live. */
    const val REPO_URL = "https://github.com/Almohamady1832/Loze-Launcher"

    private const val LATEST_JSON =
        "https://raw.githubusercontent.com/Almohamady1832/Loze-Launcher/main/latest.json"

    private const val TIMEOUT_MS = 8000

    /** The versionCode of the running app. */
    fun installedVersionCode(context: Context): Int = runCatching {
        val info: PackageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        PackageInfoCompat.getLongVersionCode(info).toInt()
    }.getOrDefault(0)

    /**
     * @return the published release when it is newer than this build, otherwise null.
     */
    suspend fun checkForUpdate(context: Context): LozeRelease? = withContext(Dispatchers.IO) {
        val published = fetchLatest() ?: return@withContext null
        if (published.versionCode > installedVersionCode(context)) published else null
    }

    /** Reads latest.json. Returns null on any failure, by design. */
    suspend fun fetchLatest(): LozeRelease? = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(LATEST_JSON).openConnection() as HttpURLConnection).apply {
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("User-Agent", "LozeLauncher-UpdateCheck")
                setRequestProperty("Cache-Control", "no-cache")
            }
            try {
                if (connection.responseCode != HttpURLConnection.HTTP_OK) return@runCatching null
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val name = json.optString("versionName")
                val code = json.optInt("versionCode", 0)
                val apk = json.optString("apk")
                if (name.isBlank() || code <= 0 || apk.isBlank()) return@runCatching null
                LozeRelease(
                    versionName = name,
                    versionCode = code,
                    apkUrl = apk,
                    notes = json.optString("notes")
                )
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }
}
