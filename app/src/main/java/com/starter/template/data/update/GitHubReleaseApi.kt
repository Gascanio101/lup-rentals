package com.starter.template.data.update

import com.starter.template.domain.update.AppRelease
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class GitHubReleaseApi(
    client: OkHttpClient,
    private val versionName: String,
    private val latestUrl: String = GitHubReleaseConfig.latestUrl,
) {
    private val client = client
    private val downloadClient = client.newBuilder()
        .callTimeout(10, TimeUnit.MINUTES)
        .readTimeout(2, TimeUnit.MINUTES)
        .build()

    suspend fun latestRelease(): AppRelease? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(latestUrl)
            .header("User-Agent", userAgent(versionName))
            .header("Accept", "application/vnd.github+json")
            .header("Cache-Control", "no-cache")
            .build()
        client.newCall(request).execute().use { response ->
            when (response.code) {
                404, 401, 403 -> throw UpdateCheckException(UpdateCheckException.Reason.UNREACHABLE_OR_PRIVATE)
                else -> if (!response.isSuccessful) {
                    throw UpdateCheckException(UpdateCheckException.Reason.HTTP, response.code)
                }
            }
            parseGithubRelease(response.body.string())
        }
    }

    suspend fun downloadApk(
        url: String,
        destination: File,
        onProgress: (downloaded: Long, total: Long?) -> Unit,
    ) = withContext(Dispatchers.IO) {
        destination.parentFile?.mkdirs()
        if (destination.exists()) destination.delete()
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent(versionName))
            .header("Accept", "application/octet-stream")
            .build()
        downloadClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw UpdateCheckException(UpdateCheckException.Reason.HTTP, response.code)
            }
            val body = response.body
            val total = body.contentLength().takeIf { it > 0L }
            destination.outputStream().use { output ->
                body.byteStream().use { input ->
                    val buffer = ByteArray(16 * 1024)
                    var downloaded = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        onProgress(downloaded, total)
                    }
                }
            }
        }
        if (!destination.isFile || destination.length() <= 0L) {
            throw UpdateCheckException(UpdateCheckException.Reason.EMPTY_DOWNLOAD)
        }
    }

    companion object {
        fun userAgent(versionName: String): String = "LupRentals/$versionName"
    }
}

class UpdateCheckException(
    val reason: Reason,
    val httpCode: Int? = null,
) : IOException(reason.name) {
    enum class Reason { UNREACHABLE_OR_PRIVATE, HTTP, EMPTY_DOWNLOAD }
}
