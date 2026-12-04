package me.weishu.kernelsu.ui.screen.home

import androidx.compose.runtime.Immutable
import me.weishu.kernelsu.KernelVersion
import me.weishu.kernelsu.data.home.HomeCardEntry
import me.weishu.kernelsu.data.home.HomeCardLayout
import me.weishu.kernelsu.data.home.HomeCardSize
import me.weishu.kernelsu.data.home.HomeCardType
import me.weishu.kernelsu.ui.util.module.LatestVersionInfo

/** Snapshot of key kernel feature toggles shown in the optional Kernel Features Home card. */
@Immutable
data class KernelFeatureSummary(
    val suCompatEnabled: Boolean? = null,
    val kernelUmountEnabled: Boolean? = null,
    val selinuxHideEnabled: Boolean? = null,
    val sulogEnabled: Boolean? = null,
)

/** Live RAM, /data storage, and battery metrics for optional Home dashboard cards. */
@Immutable
data class DeviceMetrics(
    val ramUsedBytes: Long = 0L,
    val ramTotalBytes: Long = 0L,
    val storageUsedBytes: Long = 0L,
    val storageTotalBytes: Long = 0L,
    val batteryLevel: Int = -1,
    val batteryCharging: Boolean = false,
    val batteryTempC: Float? = null,
    val batteryVoltageMv: Int = 0,
)

/** A/B slot, uptime, CPU load, network, Android release, security patch, and verified boot info. */
@Immutable
data class BootSystemDetails(
    val slotSuffix: String = "",
    val uptimeMs: Long = 0L,
    val androidRelease: String = "",
    val securityPatch: String = "",
    val verifiedBootState: String = "",
    val cpuCores: Int = 0,
    val loadAvg1m: String = "",
    val abi: String = "",
    val sdkInt: Int = 0,
    val networkTransport: String = "",
    val localIp: String = "",
    val networkInterface: String = "",
)

/** Enabled/disabled module counts plus up to 3 modules exposing quick Action scripts. */
@Immutable
data class ModuleQuickItem(
    val id: String,
    val name: String,
)

@Immutable
data class ModuleQuickSummary(
    val total: Int = 0,
    val enabled: Int = 0,
    val disabled: Int = 0,
    val actionModules: List<ModuleQuickItem> = emptyList(),
)

@Immutable
data class HomeUiState(
    val kernelVersion: KernelVersion,
    val ksuVersion: Int?,
    val managerUAPIVersion: Int,
    val kernelUAPIVersion: Int?,
    val lkmMode: Boolean?,
    val isLkmBundled: Boolean,
    val isManager: Boolean,
    val isManagerPrBuild: Boolean,
    val isKernelPrBuild: Boolean,
    val requiresNewKernel: Boolean,
    val requiresNewManager: Boolean,
    val isRootAvailable: Boolean,
    val isSafeMode: Boolean,
    val isLateLoadMode: Boolean,
    val checkUpdateEnabled: Boolean,
    val latestVersionInfo: LatestVersionInfo,
    val currentManagerVersionCode: Long,
    val systemInfo: SystemInfo,
    /** Granted apps, from the kernel allowlist; null when it could not be read. */
    val superuserCount: Int? = null,
    /** Installed modules; null when ksud could not answer. */
    val moduleCount: Int? = null,
    /** Ordered list of visible Home cards (with sizes) customized by the user. */
    val cards: List<HomeCardEntry> = HomeCardLayout.DEFAULT_CARDS,
    /** Read-only summary of core kernel switches for the optional Kernel Features card. */
    val kernelFeatures: KernelFeatureSummary = KernelFeatureSummary(),
    val deviceMetrics: DeviceMetrics = DeviceMetrics(),
    val bootDetails: BootSystemDetails = BootSystemDetails(),
    val moduleSummary: ModuleQuickSummary = ModuleQuickSummary(),
    val customCards: Map<String, me.weishu.kernelsu.data.home.CustomHomeCardSpec> = emptyMap(),
    val customShellOutputs: Map<String, String> = emptyMap(),
) {
    val isSELinuxPermissive: Boolean
        get() = systemInfo.selinuxStatus == "Permissive"

    val showGkiWarning: Boolean
        get() = ksuVersion != null && lkmMode == false

    /**
     * Whether the loaded LKM is a different build from this manager.
     *
     * The two numbers are now the same sequence: kernel/Kbuild pins KSU_VERSION to
     * KSU_VERSION_OVERRIDE = 10000, matching this manager's versionCode, so a plain comparison is
     * meaningful again. It has to stay in the condition — without it every bundled-LKM device
     * reports "a newer LKM is available" forever.
     */
    val showLkmUpdate: Boolean
        get() = isManager &&
                lkmMode == true &&
                isLkmBundled &&
                ksuVersion?.toLong() != currentManagerVersionCode &&
                !requiresNewKernel &&
                !requiresNewManager

    // Jailbreak mode runs on locked bootloaders, so flashing a boot image would brick the device.
    val canInstallKernelUpdate: Boolean
        get() = lkmMode == true && !isLateLoadMode

    val showCustomLkmBadge: Boolean
        get() = lkmMode == true && !isLkmBundled

    val showRootWarning: Boolean
        get() = ksuVersion != null && !isRootAvailable

    val showManagerPrBuildWarning: Boolean
        get() = isManager && isManagerPrBuild

    val showKernelPrBuildWarning: Boolean
        get() = isManager && !isManagerPrBuild && isKernelPrBuild

    val hasUpdate: Boolean
        get() = latestVersionInfo.versionCode > currentManagerVersionCode
}

@Immutable
data class HomeActions(
    val onInstallClick: () -> Unit,
    val onOpenUrl: (String) -> Unit,
    val onJailbreakClick: () -> Unit = {},
    val onSuperuserClick: () -> Unit = {},
    val onModuleClick: () -> Unit = {},
    val onRemoveCard: (HomeCardType) -> Unit = {},
    val onAddCard: (HomeCardType) -> Unit = {},
    val onMoveCard: (Int, Int) -> Unit = { _, _ -> },
    val onResizeCard: (HomeCardType, HomeCardSize) -> Unit = { _, _ -> },
    val onToggleCardSize: (HomeCardType) -> Unit = {},
    val onResetCards: () -> Unit = {},
    val onOpenLab: () -> Unit = {},
    val onOpenStealth: () -> Unit = {},
    val onOpenZipAudit: () -> Unit = {},
    val onOpenSulog: () -> Unit = {},
    val onOpenPartitionBackup: () -> Unit = {},
    val onOpenTemplates: () -> Unit = {},
    val onOpenHiddenApps: () -> Unit = {},
    val onExecuteModuleAction: (String) -> Unit = {},
    val onSaveCustomCard: (me.weishu.kernelsu.data.home.CustomHomeCardSpec, HomeCardSize) -> Unit = { _, _ -> },
    val onOpenCustomCardEditor: (String) -> Unit = {},
    val onRunCustomShell: (String, String) -> Unit = { _, _ -> },
    val onReboot: (String) -> Unit = {},
)
