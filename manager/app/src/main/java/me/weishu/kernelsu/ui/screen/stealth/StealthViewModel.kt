package me.weishu.kernelsu.ui.screen.stealth

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.weishu.kernelsu.data.stealth.StealthFlags
import me.weishu.kernelsu.data.stealth.StealthRepository
import me.weishu.kernelsu.data.stealth.StealthSnapshot
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.ui.viewmodel.SuperUserViewModel

@Immutable
data class StealthAppEntry(
    val uid: Int,
    val label: String,
    val packageName: String,
    val isSystem: Boolean,
)

@Immutable
data class StealthUiState(
    val isLoading: Boolean = true,
    val snapshot: StealthSnapshot = StealthSnapshot(),
    val installedApps: List<StealthAppEntry> = emptyList(),
    val uidToApp: Map<Int, StealthAppEntry> = emptyMap(),
    val errorMessage: String? = null,
)

class StealthViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(
        StealthUiState(
            isLoading = false,
            snapshot = StealthRepository.readSnapshot(),
        )
    )
    val uiState: StateFlow<StealthUiState> = _uiState.asStateFlow()

    init {
        refresh(loadApps = true)
    }

    fun refresh(loadApps: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            val snap = StealthRepository.readSnapshot()
            _uiState.update { it.copy(isLoading = false, snapshot = snap) }
            if (loadApps || _uiState.value.installedApps.isEmpty()) {
                val apps = queryInstalledApps()
                val map = apps.associateBy { it.uid }
                _uiState.update {
                    it.copy(
                        installedApps = apps,
                        uidToApp = map,
                    )
                }
            }
        }
    }

    fun setEnabled(enabled: Boolean) {
        mutateAndPersist { StealthRepository.setEnabled(enabled) }
    }

    fun setFlag(flagBit: Int, enabled: Boolean) {
        val current = _uiState.value.snapshot.flags
        val next = if (enabled) current or flagBit else current and flagBit.inv()
        mutateAndPersist {
            if (flagBit == StealthFlags.PROP_SHADOW && enabled) {
                StealthRepository.syncPropertyShadow(ksuApp.cacheDir)
            }
            StealthRepository.setFlags(next)
        }
    }

    fun setUnameRelease(release: String) {
        mutateAndPersist {
            val trimmed = release.trim()
            val ok = StealthRepository.setUname(trimmed)
            if (ok) {
                val curFlags = _uiState.value.snapshot.flags
                val nextFlags = if (trimmed.isNotEmpty()) {
                    curFlags or StealthFlags.UNAME_SPOOF
                } else {
                    curFlags and StealthFlags.UNAME_SPOOF.inv()
                }
                StealthRepository.setFlags(nextFlags)
            }
            ok
        }
    }

    fun toggleTargetUid(uid: Int, add: Boolean) {
        mutateAndPersist {
            if (add) StealthRepository.addUid(uid) else StealthRepository.removeUid(uid)
        }
    }

    fun addCustomPath(path: String, onInvalid: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = StealthRepository.addPath(path)
            if (!ok) {
                onInvalid()
                return@launch
            }
            val snap = StealthRepository.readSnapshot()
            StealthRepository.persistCurrentConfig(snap)
            _uiState.update { it.copy(snapshot = snap) }
        }
    }

    fun removeCustomPath(path: String) {
        mutateAndPersist { StealthRepository.removePath(path) }
    }

    fun clearRadar() {
        viewModelScope.launch(Dispatchers.IO) {
            StealthRepository.clearRadar()
            val snap = StealthRepository.readSnapshot()
            _uiState.update { it.copy(snapshot = snap) }
        }
    }

    private fun mutateAndPersist(block: () -> Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            block()
            val snap = StealthRepository.readSnapshot()
            StealthRepository.persistCurrentConfig(snap)
            _uiState.update { it.copy(snapshot = snap) }
        }
    }

    private suspend fun queryInstalledApps(): List<StealthAppEntry> {
        val selfPkg = ksuApp.packageName
        val seenUids = HashSet<Int>()
        val result = ArrayList<StealthAppEntry>()

        // Prefer RootService via SuperUserViewModel so HyperOS/MIUI GET_INSTALLED_APPS restrictions
        // never hide third-party apps (e.g. WeChat, games, dual apps).
        val rootApps = runCatching {
            SuperUserViewModel.loadApps(useCache = true).getOrNull()?.first
        }.getOrNull().orEmpty()

        if (rootApps.isNotEmpty()) {
            for (app in rootApps) {
                if (app.special) continue
                val ai = app.packageInfo.applicationInfo ?: continue
                val uid = ai.uid
                if (uid < 10000) continue
                if (app.packageName == selfPkg) continue
                if (!seenUids.add(uid)) continue
                val isSystem = (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                result.add(
                    StealthAppEntry(
                        uid = uid,
                        label = app.label.ifBlank { app.packageName },
                        packageName = app.packageName,
                        isSystem = isSystem,
                    )
                )
            }
        } else {
            val pm = ksuApp.packageManager
            val packages = runCatching {
                pm.getInstalledApplications(PackageManager.GET_META_DATA)
            }.getOrDefault(emptyList())
            for (info in packages) {
                if (info.uid < 10000) continue
                if (info.packageName == selfPkg) continue
                if (!seenUids.add(info.uid)) continue
                val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val label = runCatching { pm.getApplicationLabel(info).toString() }
                    .getOrDefault(info.packageName)
                result.add(
                    StealthAppEntry(
                        uid = info.uid,
                        label = label,
                        packageName = info.packageName,
                        isSystem = isSystem,
                    )
                )
            }
        }

        return result.sortedWith(compareBy<StealthAppEntry> { it.isSystem }.thenBy { it.label.lowercase() })
    }
}
