package com.starter.template.data.update

import com.starter.template.domain.update.AppRelease
import java.io.File

interface UpdateRepository {
    suspend fun latestRelease(): Result<AppRelease?>
    suspend fun downloadApk(
        url: String,
        destination: File,
        onProgress: (downloaded: Long, total: Long?) -> Unit,
    ): Result<Unit>
}

class GitHubUpdateRepository(
    private val api: GitHubReleaseApi,
) : UpdateRepository {
    override suspend fun latestRelease(): Result<AppRelease?> = runCatching { api.latestRelease() }

    override suspend fun downloadApk(
        url: String,
        destination: File,
        onProgress: (downloaded: Long, total: Long?) -> Unit,
    ): Result<Unit> = runCatching { api.downloadApk(url, destination, onProgress) }
}
