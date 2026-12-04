package me.weishu.kernelsu.ui.viewmodel

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.system.Os
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.BuildConfig
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.data.home.HomeCardEntry
import me.weishu.kernelsu.data.home.HomeCardLayout
import me.weishu.kernelsu.data.home.HomeCardSize
import me.weishu.kernelsu.data.home.HomeCardType
import me.weishu.kernelsu.data.repository.ModuleRepositoryImpl
import me.weishu.kernelsu.data.repository.SettingsRepository
import me.weishu.kernelsu.data.repository.SettingsRepositoryImpl
import me.weishu.kernelsu.getKernelVersion
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.ui.screen.home.BootSystemDetails
import me.weishu.kernelsu.ui.screen.home.DeviceMetrics
import me.weishu.kernelsu.ui.screen.home.HomeUiState
import me.weishu.kernelsu.ui.screen.home.KernelFeatureSummary
import me.weishu.kernelsu.ui.screen.home.ModuleQuickItem
import me.weishu.kernelsu.ui.screen.home.ModuleQuickSummary
import me.weishu.kernelsu.ui.screen.home.SystemInfo
import me.weishu.kernelsu.ui.screen.home.getManagerVersion
import me.weishu.kernelsu.ui.util.checkNewVersion
import me.weishu.kernelsu.ui.util.getSELinuxStatusRaw
import me.weishu.kernelsu.ui.util.module.LatestVersionInfo
import me.weishu.kernelsu.ui.util.resolveDeviceName
import me.weishu.kernelsu.ui.util.getModuleCount
import me.weishu.kernelsu.ui.util.getSuperuserCount
import me.weishu.kernelsu.ui.util.rootAvailable

class HomeViewModel(
    private val settingsRepo: SettingsRepository = SettingsRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(buildState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            val baseState = withContext(Dispatchers.IO) { buildState() }
            val features = withContext(Dispatchers.IO) { readKernelFeatures() }
            val metrics = withContext(Dispatchers.IO) { readDeviceMetrics() }
            val boot = withContext(Dispatchers.IO) { readBootDetails() }
            val modules = withContext(Dispatchers.IO) { readModuleSummary() }
            _uiState.update {
                baseState.copy(
                    latestVersionInfo = it.latestVersionInfo,
                    kernelFeatures = features,
                    deviceMetrics = metrics,
                    bootDetails = boot,
                    moduleSummary = modules,
                    customShellOutputs = it.customShellOutputs,
                )
            }
            if (baseState.checkUpdateEnabled) {
                val latestVersionInfo = withContext(Dispatchers.IO) { checkNewVersion() }
                _uiState.update { it.copy(latestVersionInfo = latestVersionInfo) }
            }
        }
    }

    fun removeCard(card: HomeCardType) {
        updateCards { HomeCardLayout.remove(it, card) }
    }

    fun addCard(card: HomeCardType) {
        updateCards { HomeCardLayout.add(it, card) }
    }

    fun moveCard(fromIndex: Int, toIndex: Int) {
        updateCards { HomeCardLayout.move(it, fromIndex, toIndex) }
    }

    fun resizeCard(card: HomeCardType, targetSize: HomeCardSize) {
        updateCards { HomeCardLayout.resize(it, card, targetSize) }
    }

    fun toggleCardSize(card: HomeCardType) {
        updateCards { HomeCardLayout.toggleSize(it, card) }
    }

    fun resetCards() {
        settingsRepo.homeCardsLayout = null
        _uiState.update { it.copy(cards = HomeCardLayout.DEFAULT_CARDS) }
    }

    fun saveCustomCard(spec: me.weishu.kernelsu.data.home.CustomHomeCardSpec, size: HomeCardSize) {
        val cardType = HomeCardType.fromId(spec.slotId) ?: return
        val nextSpecs = _uiState.value.customCards.toMutableMap().apply {
            put(spec.slotId, spec)
        }
        settingsRepo.homeCustomCardsJson = me.weishu.kernelsu.data.home.CustomHomeCardsCodec.encode(nextSpecs)
        val nextCards = HomeCardLayout.addWithSize(_uiState.value.cards, cardType, size)
        settingsRepo.homeCardsLayout = HomeCardLayout.encode(nextCards)
        _uiState.update { it.copy(cards = nextCards, customCards = nextSpecs) }
    }

    fun runCustomCardShell(slotId: String, command: String) {
        if (command.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val out = runCatching {
                val res = me.weishu.kernelsu.ui.util.getRootShell().newJob().add(command).to(ArrayList(), ArrayList()).exec()
                val text = res.out.joinToString("\n").trim().ifEmpty { res.err.joinToString("\n").trim() }
                text.ifEmpty { if (res.isSuccess) "OK" else "Exit ${res.code}" }
            }.getOrElse { it.message ?: "Error" }
            _uiState.update {
                it.copy(customShellOutputs = it.customShellOutputs + (slotId to out.take(160)))
            }
        }
    }

    private fun updateCards(transform: (List<HomeCardEntry>) -> List<HomeCardEntry>) {
        val next = transform(_uiState.value.cards)
        settingsRepo.homeCardsLayout = HomeCardLayout.encode(next)
        _uiState.update { it.copy(cards = next) }
    }

    private suspend fun readKernelFeatures(): KernelFeatureSummary {
        if (!Natives.isManager) return KernelFeatureSummary()
        val suCompat = runCatching {
            if (settingsRepo.getSuCompatStatus() == "unsupported") null else settingsRepo.isSuEnabled()
        }.getOrNull()
        val kernelUmount = runCatching {
            if (settingsRepo.getKernelUmountStatus() == "unsupported") null else settingsRepo.isKernelUmountEnabled()
        }.getOrNull()
        val selinuxHide = runCatching {
            if (settingsRepo.getSelinuxHideStatus() == "unsupported") null else settingsRepo.isSelinuxHideEnabled()
        }.getOrNull()
        val sulog = runCatching {
            val status = settingsRepo.getSulogStatus()
            if (status == "unsupported") {
                null
            } else if (status == "forced") {
                settingsRepo.getSulogValue() == 1L
            } else {
                settingsRepo.getSulogPersistValue() == 1L
            }
        }.getOrNull()
        return KernelFeatureSummary(
            suCompatEnabled = suCompat,
            kernelUmountEnabled = kernelUmount,
            selinuxHideEnabled = selinuxHide,
            sulogEnabled = sulog,
        )
    }

    private fun readDeviceMetrics(): DeviceMetrics {
        val am = ksuApp.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        val ramTotal = if (am != null) {
            am.getMemoryInfo(memInfo)
            memInfo.totalMem
        } else {
            0L
        }
        val ramUsed = (ramTotal - memInfo.availMem).coerceAtLeast(0L)

        var storageTotal = 0L
        var storageUsed = 0L
        runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            storageTotal = stat.totalBytes
            storageUsed = (stat.totalBytes - stat.availableBytes).coerceAtLeast(0L)
        }

        val batteryIntent = runCatching {
            ksuApp.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else -1
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
            ?: Int.MIN_VALUE
        val tempC = if (tempTenths != Int.MIN_VALUE) tempTenths / 10f else null
        val voltage = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0

        return DeviceMetrics(
            ramUsedBytes = ramUsed,
            ramTotalBytes = ramTotal,
            storageUsedBytes = storageUsed,
            storageTotalBytes = storageTotal,
            batteryLevel = pct,
            batteryCharging = charging,
            batteryTempC = tempC,
            batteryVoltageMv = voltage,
        )
    }

    private fun readBootDetails(): BootSystemDetails {
        fun prop(name: String): String = runCatching {
            val p = ProcessBuilder("getprop", name).redirectErrorStream(true).start()
            val out = p.inputStream.bufferedReader().use { it.readText().trim() }
            p.waitFor()
            out
        }.getOrDefault("")

        val loadAvg1m = runCatching {
            java.io.File("/proc/loadavg").readText().trim().split(Regex("\\s+")).firstOrNull().orEmpty()
        }.getOrDefault("")

        var transport = ""
        var localIp = ""
        var ifaceName = ""
        runCatching {
            val cm = ksuApp.getSystemService(Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
            val activeNet = cm?.activeNetwork
            val caps = activeNet?.let { cm.getNetworkCapabilities(it) }
            transport = when {
                caps == null -> ""
                caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
                caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
                caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET) -> "ethernet"
                else -> ""
            }
            val linkProps = activeNet?.let { cm.getLinkProperties(it) }
            ifaceName = linkProps?.interfaceName.orEmpty()
            localIp = linkProps?.linkAddresses
                ?.mapNotNull { it.address }
                ?.firstOrNull { it is java.net.Inet4Address && !it.isLoopbackAddress }
                ?.hostAddress
                .orEmpty()
        }
        if (localIp.isBlank()) {
            runCatching {
                val ifaces = java.net.NetworkInterface.getNetworkInterfaces()
                while (ifaces != null && ifaces.hasMoreElements()) {
                    val nif = ifaces.nextElement()
                    if (!nif.isUp || nif.isLoopback) continue
                    val addrs = nif.inetAddresses
                    while (addrs.hasMoreElements()) {
                        val addr = addrs.nextElement()
                        if (addr is java.net.Inet4Address && !addr.isLoopbackAddress) {
                            localIp = addr.hostAddress.orEmpty()
                            if (ifaceName.isBlank()) ifaceName = nif.name.orEmpty()
                            break
                        }
                    }
                    if (localIp.isNotBlank()) break
                }
            }
        }

        return BootSystemDetails(
            slotSuffix = prop("ro.boot.slot_suffix"),
            uptimeMs = SystemClock.elapsedRealtime(),
            androidRelease = Build.VERSION.RELEASE.orEmpty(),
            securityPatch = Build.VERSION.SECURITY_PATCH.orEmpty(),
            verifiedBootState = prop("ro.boot.verifiedbootstate"),
            cpuCores = Runtime.getRuntime().availableProcessors(),
            loadAvg1m = loadAvg1m,
            abi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty(),
            sdkInt = Build.VERSION.SDK_INT,
            networkTransport = transport,
            localIp = localIp,
            networkInterface = ifaceName,
        )
    }

    private suspend fun readModuleSummary(): ModuleQuickSummary {
        if (!Natives.isManager) return ModuleQuickSummary()
        val list = ModuleRepositoryImpl().getModules().getOrNull().orEmpty()
        val active = list.filter { !it.remove }
        val enabled = active.filter { it.enabled }
        val actionMods = enabled
            .filter { it.hasActionScript }
            .take(3)
            .map { ModuleQuickItem(id = it.id, name = it.name.ifBlank { it.id }) }
        return ModuleQuickSummary(
            total = active.size,
            enabled = enabled.size,
            disabled = (active.size - enabled.size).coerceAtLeast(0),
            actionModules = actionMods,
        )
    }

    private fun buildState(): HomeUiState {
        val kernelVersion = getKernelVersion()
        val isManager = Natives.isManager
        // The kernel reports its version through the same supercall that carries the manager flag,
        // so gating the read on isManager threw the answer away even when the kernel was answering.
        // Read it unconditionally: a KernelSU-family kernel returns a non-zero version whether or
        // not this particular manager is the one it was compiled for, and 0 when there is no
        // kernel at all. That value is what distinguishes "rooted" from "not installed".
        val rawKsuVersion = Natives.version
        val ksuVersion = if (isManager || rawKsuVersion > 0) rawKsuVersion else null
        val rawKernelUapi = Natives.kernelUAPIVersion
        val kernelUAPIVersion = if (isManager || rawKernelUapi > 0) rawKernelUapi else null
        val managerUAPIVersion = Natives.managerUAPIVersion
        val lkmMode = ksuVersion?.let { if (kernelVersion.isGKI()) Natives.isLkmMode else null }
        val isRootAvailable = rootAvailable()
        val managerVersion = getManagerVersion(ksuApp)

        return HomeUiState(
            kernelVersion = kernelVersion,
            ksuVersion = ksuVersion,
            lkmMode = lkmMode,
            isLkmBundled = lkmMode == true && Natives.isLkmBundled,
            isManager = isManager,
            isManagerPrBuild = BuildConfig.IS_PR_BUILD,
            isKernelPrBuild = Natives.isPrBuild,
            // The kernel's KSU_VERSION is 30000 + its git commit count, while this manager's
            // versionCode is 10000 (v1.0.0). They are deliberately different sequences, so comparing
            // them would report "kernel needs an update" forever on a perfectly matched pair.
            // The real compatibility contract is KERNEL_SU_UAPI_VERSION
            // (uapi/supercall.h), which both sides carry as the same small integer.
            requiresNewKernel = isManager && Natives.managerUAPIVersion > Natives.kernelUAPIVersion,
            requiresNewManager = isManager && Natives.managerUAPIVersion < Natives.kernelUAPIVersion,
            kernelUAPIVersion = kernelUAPIVersion,
            managerUAPIVersion = managerUAPIVersion,
            isRootAvailable = isRootAvailable,
            isSafeMode = Natives.isSafeMode,
            isLateLoadMode = Natives.isLateLoadMode,
            checkUpdateEnabled = settingsRepo.checkUpdate,
            latestVersionInfo = LatestVersionInfo(),
            currentManagerVersionCode = managerVersion.versionCode,
            // Read once on IO: both values come from outside the process (kernel allowlist and
            // ksud), and a failure must show no card rather than a wrong 0.
            superuserCount = runCatching { getSuperuserCount() }.getOrNull(),
            moduleCount = runCatching { getModuleCount() }.getOrNull(),
            cards = HomeCardLayout.decode(settingsRepo.homeCardsLayout),
            customCards = me.weishu.kernelsu.data.home.CustomHomeCardsCodec.decode(settingsRepo.homeCustomCardsJson),
            systemInfo = SystemInfo(
                kernelVersion = Os.uname().release,
                managerVersion = "${managerVersion.versionName} (${managerVersion.versionCode}-${managerUAPIVersion})",
                deviceModel = resolveDeviceName(),
                fingerprint = Build.FINGERPRINT,
                selinuxStatus = getSELinuxStatusRaw(),
                seccompStatus = runCatching {
                    Os.prctl(21 /* PR_GET_SECCOMP */, 0, 0, 0, 0)
                }.getOrDefault(-1),
            ),
        )
    }
}
