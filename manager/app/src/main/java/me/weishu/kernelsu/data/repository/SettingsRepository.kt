package me.weishu.kernelsu.data.repository

interface SettingsRepository {
    var uiMode: String
    var checkUpdate: Boolean
    var checkModuleUpdate: Boolean
    var themeMode: Int

    /** Key of the [LauncherIcon] the user picked for the home screen icon. */
    var launcherIcon: String

    /** Packages kept out of the superuser list, so their entries stay private. */
    var hiddenApps: Set<String>
    var miuixMonet: Boolean
    var keyColor: Int
    var colorStyle: String
    var colorSpec: String
    var enablePredictiveBack: Boolean
    var enableSwipeDismiss: Boolean
    var pagerInterceptionMode: Int
    var enableBlur: Boolean
    var enableFloatingBottomBar: Boolean
    var enableFloatingBottomBarBlur: Boolean
    var enableNavigationBadge: Boolean
    var navigationRailExpanded: Boolean
    var pageScale: Float

    /** Mask the middle of the fingerprint on the home card until it is long-pressed. */
    var hideFingerprint: Boolean

    /**
     * Take the accent colour from the chosen launcher icon instead of the manual key colour.
     *
     * Only meaningful for the non-spectrum icons: Xenon is a gradient with no single brand colour,
     * so the switch is hidden while it is selected.
     */
    var accentFollowsIcon: Boolean
    var moduleDescriptionMaxLines: Int
    var enableWebDebugging: Boolean
    /** Route GitHub downloads through a public mirror; off by default. */
    var githubMirror: Boolean
    /** Serialized Home dashboard card order/visibility; null means default layout. */
    var homeCardsLayout: String?
    /** Serialized JSON of user-defined custom Home cards. */
    var homeCustomCardsJson: String?
    /** Enable user-chosen custom background image across pages. */
    var customBackgroundEnabled: Boolean
    /** Enable GPU Gaussian blur on cards over the custom background. */
    var customBackgroundCardBlur: Boolean
    /** Adaptive scrim opacity over the custom background (0f..0.75f). */
    var customBackgroundDim: Float
    /** Card mask/overlay opacity over the custom background (0.10f..0.95f). */
    var customBackgroundCardOpacity: Float
    /** Card Gaussian blur radius in px over the custom background (10f..90f). */
    var customBackgroundCardBlurRadius: Float
    /** Show subtle G2 hairline border on cards when custom background is active. */
    var customBackgroundCardBorder: Boolean
    /** Bottom navigation tab bar surface opacity (0.10f..1.0f). */
    var tabBarOpacity: Float
    /** Bottom navigation tab bar blur radius in px (0f..80f). */
    var tabBarBlurRadius: Float
    /** Timestamp bumped when the stored custom background file changes or is cleared. */
    var customBackgroundVersion: Long
    /** Enable custom background image on the Home Hero (Working) card. */
    var heroBgEnabled: Boolean
    /** Dim scrim alpha on the Home Hero custom background (0f..0.75f). */
    var heroBgDim: Float
    /** Timestamp bumped when the stored Hero card background changes or is cleared. */
    var heroBgVersion: Long
    var moduleSortEnabledFirst: Boolean
    var moduleSortActionFirst: Boolean
    /** Name of the [me.weishu.kernelsu.ui.screen.modulerepo.RepoSort] entry. */
    var moduleRepoSortOrder: String
    var superuserShowSystemApps: Boolean
    var superuserShowOnlyPrimaryUserApps: Boolean
    var superuserSortOption: Int
    var suLogFilters: Set<String>?
    var autoJailbreak: Boolean
    var useSoftReboot: Boolean
    val intentToken: String

    suspend fun getSuCompatStatus(): String
    suspend fun getSuCompatPersistValue(): Long?
    fun isSuEnabled(): Boolean
    fun setSuEnabled(enabled: Boolean): Boolean
    fun setSuCompatModePref(mode: Int)
    fun getSuCompatModePref(): Int

    suspend fun getKernelUmountStatus(): String
    fun isKernelUmountEnabled(): Boolean
    fun setKernelUmountEnabled(enabled: Boolean): Boolean

    suspend fun getSelinuxHideStatus(): String
    fun isSelinuxHideEnabled(): Boolean
    fun setSelinuxHideEnabled(enabled: Boolean): Int

    suspend fun getSulogStatus(): String
    suspend fun getSulogPersistValue(): Long?
    suspend fun getSulogValue(): Long?
    fun setSulogEnabled(enabled: Boolean): Boolean

    suspend fun getAdbRootStatus(): String
    suspend fun getAdbRootPersistValue(): Long?
    suspend fun getAdbRootValue(): Long?
    fun setAdbRootEnabled(enabled: Boolean): Boolean
    suspend fun getShellSuAdbOnlyStatus(): String
    suspend fun getShellSuAdbOnlyPersistValue(): Long?
    suspend fun getShellSuAdbOnlyValue(): Long?
    fun setShellSuAdbOnlyEnabled(enabled: Boolean): Boolean

    fun isDefaultUmountModules(): Boolean
    fun setDefaultUmountModules(enabled: Boolean): Boolean

    fun isLkmMode(): Boolean

    fun execKsudFeatureSave()
}
