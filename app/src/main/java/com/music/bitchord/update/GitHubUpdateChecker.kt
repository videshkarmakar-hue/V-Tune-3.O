package com.music.bitchord.update

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ReleaseInfo(
    val version: String,
    val notes: String,
    val apkUrl: String?
)

sealed class UpdateStatus {
    data class Available(val release: ReleaseInfo) : UpdateStatus()
    data object UpToDate : UpdateStatus()
    data object ApkMissing : UpdateStatus()
    data class Error(val message: String) : UpdateStatus()
}

class GitHubUpdateChecker {

    private val client = OkHttpClient()

    suspend fun check(installedVersion: String): UpdateStatus =
        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url(GitHubUpdateConfig.API_URL)
                    .header("Accept", "application/vnd.github+json")
                    .build()

                client.newCall(request).execute().use { response ->

                    if (!response.isSuccessful) {
                        return@withContext UpdateStatus.Error(
                            "GitHub error: ${response.code}"
                        )
                    }

                    val json = JSONObject(
                        response.body?.string() ?: ""
                    )

                    if (json.optBoolean("draft") ||
                        json.optBoolean("prerelease")) {
                        return@withContext UpdateStatus.UpToDate
                    }

                    val latest = json.optString("tag_name")
                        .removePrefix("v")

                    if (!isNewer(latest, installedVersion)) {
                        return@withContext UpdateStatus.UpToDate
                    }

                    val assets = json.getJSONArray("assets")
                    var apk: String? = null

                    for (i in 0 until assets.length()) {
                        val asset = assets.getJSONObject(i)

                        if (asset.optString("name")
                                .endsWith(".apk", true)) {
                            apk = asset.optString("browser_download_url")
                            break
                        }
                    }

                    if (apk.isNullOrBlank()) {
                        return@withContext UpdateStatus.ApkMissing
                    }

                    UpdateStatus.Available(
                        ReleaseInfo(
                            version = latest,
                            notes = json.optString("body"),
                            apkUrl = apk
                        )
                    )
                }
            } catch (e: Exception) {
                UpdateStatus.Error(
                    e.message ?: "Unable to check updates"
                )
            }
        }

    private fun isNewer(latest: String, current: String): Boolean {
        val a = latest.split(".").map { it.toLongOrNull() ?: 0L }
        val b = current.split(".").map { it.toLongOrNull() ?: 0L }

        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0L }
            val y = b.getOrElse(i) { 0L }

            if (x > y) return true
            if (x < y) return false
        }
        return false
    }
}