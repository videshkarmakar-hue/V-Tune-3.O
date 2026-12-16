package com.music.bitchord.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class GitHubApkDownloader(
    private val context: Context
) {
    private val client = OkHttpClient()

    suspend fun download(apkUrl: String): File = withContext(Dispatchers.IO) {

        if (!apkUrl.startsWith("https://")) {
            throw IllegalArgumentException("Only HTTPS downloads are allowed")
        }

        val request = Request.Builder().url(apkUrl).build()

        val response = client.newCall(request).execute()

        try {
            if (!response.isSuccessful) {
                throw RuntimeException("Download failed: ${response.code}")
            }

            val file = File(context.cacheDir, "vtune-update.apk")
            val input = response.body?.source() ?: throw RuntimeException("No body")

            val output = FileOutputStream(file)

            val buffer = ByteArray(8192)

            while (true) {
                val count = input.read(buffer)
                if (count == -1) break

                output.write(buffer, 0, count)
            }

            output.close()
            input.close()

            if (file.length() == 0L) {
                file.delete()
                throw RuntimeException("Downloaded APK is empty")
            }

            file
        } catch (e: IOException) {
            throw RuntimeException("Download error", e)
        } finally {
            response.close()
        }
    }

    fun installUpdate(file: File, packageName: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "$packageName.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(
                uri,
                "application/vnd.android.package-archive"
            )
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }

        context.startActivity(intent)
    }
}