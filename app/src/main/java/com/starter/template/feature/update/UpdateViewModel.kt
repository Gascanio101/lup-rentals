package com.starter.template.feature.update

import android.content.Context
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.starter.template.BuildConfig
import com.starter.template.data.preferences.UserPreferencesRepository
import com.starter.template.data.update.UpdateCheckException
import com.starter.template.data.update.UpdateRepository
import com.starter.template.domain.update.AppRelease
import com.starter.template.domain.update.isNewerVersion
import com.starter.template.domain.update.shouldCheckForUpdates
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class UpdateUiState(
    val availableUpdate: AppRelease? = null,
    val bannerDismissed: Boolean = false,
    val checking: Boolean = false,
    val downloading: Boolean = false,
    val progress: Int? = null,
    val status: UpdateStatus = UpdateStatus.Idle,
)

sealed interface UpdateStatus {
    data object Idle : UpdateStatus
    data object Checking : UpdateStatus
    data object UpToDate : UpdateStatus
    data class Available(val versionName: String) : UpdateStatus
    data object Unreachable : UpdateStatus
    data object Failed : UpdateStatus
}

sealed interface UpdateCommand {
    data object RequestInstallPermission : UpdateCommand
    data class InstallApk(val file: File) : UpdateCommand
}

class UpdateViewModel(
    private val updates: UpdateRepository,
    private val preferences: UserPreferencesRepository,
    private val appContext: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UpdateUiState())
    val uiState: StateFlow<UpdateUiState> = _uiState.asStateFlow()

    private val _commands = MutableSharedFlow<UpdateCommand>(extraBufferCapacity = 1)
    val commands: SharedFlow<UpdateCommand> = _commands.asSharedFlow()

    private var checkJob: Job? = null
    private var downloadJob: Job? = null

    init {
        checkForUpdates(manual = false)
    }

    fun checkForUpdates(manual: Boolean = true) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            if (!shouldCheckForUpdates(preferences.lastUpdateCheckEpochMs(), now, force = manual)) return@launch
            if (_uiState.value.checking) return@launch
            checkJob?.cancel()
            checkJob = viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        checking = true,
                        status = if (manual) UpdateStatus.Checking else it.status,
                    )
                }
                val result = updates.latestRelease()
                result.fold(
                    onSuccess = { release ->
                        preferences.setLastUpdateCheckEpochMs(System.currentTimeMillis())
                        val newer = release?.takeIf { isNewerVersion(it.tagName, BuildConfig.VERSION_NAME) }
                        _uiState.update {
                            it.copy(
                                checking = false,
                                availableUpdate = newer,
                                bannerDismissed = if (newer != null) false else it.bannerDismissed,
                                status = when {
                                    newer != null -> UpdateStatus.Available(newer.versionName)
                                    manual -> UpdateStatus.UpToDate
                                    else -> it.status
                                },
                            )
                        }
                    },
                    onFailure = { error ->
                        if (error is CancellationException) throw error
                        _uiState.update {
                            it.copy(
                                checking = false,
                                status = if (manual) statusFor(error) else it.status,
                            )
                        }
                    },
                )
            }
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(bannerDismissed = true) }
    }

    fun startUpdate() {
        val release = _uiState.value.availableUpdate ?: return
        if (_uiState.value.downloading) return
        if (!canInstallPackages()) {
            _commands.tryEmit(UpdateCommand.RequestInstallPermission)
            return
        }
        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            _uiState.update { it.copy(downloading = true, progress = 0) }
            val dir = File(appContext.cacheDir, "updates")
            dir.mkdirs()
            dir.listFiles()?.forEach { it.delete() }
            val apk = File(dir, "lup-rentals-update.apk")
            val result = updates.downloadApk(release.apkUrl, apk) { downloaded, total ->
                val knownTotal = total ?: release.apkSize
                val percent = if (knownTotal != null && knownTotal > 0L) {
                    ((downloaded * 100L) / knownTotal).toInt().coerceIn(0, 100)
                } else {
                    null
                }
                _uiState.update { it.copy(progress = percent) }
            }
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(downloading = false, progress = 100) }
                    _commands.emit(UpdateCommand.InstallApk(apk))
                },
                onFailure = { error ->
                    if (error is CancellationException) throw error
                    _uiState.update {
                        it.copy(
                            downloading = false,
                            status = statusFor(error),
                        )
                    }
                },
            )
        }
    }

    private fun canInstallPackages(): Boolean {
        if (Build.VERSION.SDK_INT < 26) return true
        return appContext.packageManager.canRequestPackageInstalls()
    }

    private fun statusFor(error: Throwable): UpdateStatus =
        if (error is UpdateCheckException && error.reason == UpdateCheckException.Reason.UNREACHABLE_OR_PRIVATE) {
            UpdateStatus.Unreachable
        } else {
            UpdateStatus.Failed
        }
}
