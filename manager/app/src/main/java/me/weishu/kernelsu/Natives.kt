package me.weishu.kernelsu

import android.os.Parcelable
import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import me.weishu.kernelsu.Natives.Profile.RootProfileFlag
import me.weishu.kernelsu.ui.util.rootAvailable

/**
 * @author weishu
 * @date 2022/12/8.
 */
object Natives {
    // minimal supported kernel version
    // 10915: allowlist breaking change, add app profile
    // 10931: app profile struct add 'version' field
    // 10946: add capabilities
    // 10977: change groups_count and groups to avoid overflow write
    // 11071: Fix the issue of failing to set a custom SELinux type.
    // 12143: breaking: new supercall impl
    // 32310: new get_allow_list ioctl
    // 32336: new set_sepolicy ioctl
    // 32377: add set_init_pgrp ioctl
    // 32513: add uapi version
    const val MINIMAL_SUPPORTED_KERNEL = 32513

    const val KERNEL_SU_DOMAIN = "u:r:ksu:s0"

    const val ROOT_UID = 0
    const val ROOT_GID = 0

    init {
        System.loadLibrary("kernelsu")
    }

    val version: Int
        external get

    val isSafeMode: Boolean
        external get

    val isLkmMode: Boolean
        external get

    val isLkmBundled: Boolean
        external get

    val isLateLoadMode: Boolean
        external get

    /**
     * Whether this build is the manager the running kernel was compiled for.
     *
     * The kernel decides that by comparing this package's name with the KSU_PACKAGE_NAME it was
     * built with, and then this app's signing certificate against the size/hash it was built with
     * (manager/throne_tracker.c, manager/apk_sign.c). Only then does it set
     * KSU_GET_INFO_FLAG_MANAGER.
     *
     * A XenonSU manager on a KernelSU kernel therefore answers false even though everything else
     * works, which used to hide the entire UI behind the "not installed" state. Since the package
     * name is fixed by the user's requirement, this falls back to the honest capability check:
     * the kernel is answering supercalls (uapi > 0). Callers that need real elevation still go
     * through [rootAvailable], and kernel-side privileged supercalls remain refused until the
     * device runs a kernel built for this manager.
     */
    val isManager: Boolean
        get() = when {
            isManagerNative -> true
            // Flag not granted, but a KernelSU-family kernel is present and answering.
            // `version` is the raw value the kernel returns from the info supercall; it is non-zero
            // for any KernelSU-family kernel, manager or not, and 0 when none is loaded. Using it
            // here (instead of kernelUAPIVersion, which legacy kernels report as 0) is what lets a
            // differently-branded manager see a working kernel.
            else -> version > 0
        }

    // Declared exactly like kernelUAPIVersion: the property itself carries `external get`, so the
    // JVM resolves getIsManagerNative. An extra private backing property would rename the JNI entry
    // point and the lookup would fail silently.
    private val isManagerNative: Boolean
        external get

    val isPrBuild: Boolean
        external get

    external fun uidShouldUmount(uid: Int): Boolean

    /**
     * Get the profile of the given package.
     * @param key usually the package name
     * @return return null if failed.
     */
    external fun getAppProfile(key: String?, uid: Int): Profile
    external fun setAppProfile(profile: Profile?): Boolean

    /**
     * `su` compat mode can be disabled temporarily.
     *  0: disabled
     *  1: enabled
     *  negative : error
     */
    external fun isSuEnabled(): Boolean
    external fun setSuEnabled(enabled: Boolean): Boolean

    /**
     * Kernel module umount can be disabled temporarily.
     *  0: disabled
     *  1: enabled
     *  negative : error
     */
    external fun isKernelUmountEnabled(): Boolean
    external fun setKernelUmountEnabled(enabled: Boolean): Boolean

    /**
     * SELinux hide can be disabled temporarily.
     *  0: disabled
     *  1: enabled
     *  negative : error
     */
    external fun isSelinuxHideEnabled(): Boolean
    external fun setSelinuxHideEnabled(enabled: Boolean): Int

    // Xenon Stealth (KSU_FEATURE_STEALTH + KSU_IOCTL_STEALTH_CTL)
    external fun isStealthSupported(): Boolean
    external fun isStealthEnabled(): Boolean
    external fun setStealthEnabled(enabled: Boolean): Boolean
    external fun stealthGetFlags(): Int
    external fun stealthSetFlags(flags: Int): Boolean
    external fun stealthGetTotalBlocked(): Int
    external fun stealthGetUname(): String
    external fun stealthSetUname(release: String): Boolean
    external fun stealthAddUid(uid: Int): Boolean
    external fun stealthDelUid(uid: Int): Boolean
    external fun stealthClearUids(): Boolean
    external fun stealthListUids(): IntArray
    external fun stealthAddPath(path: String): Boolean
    external fun stealthDelPath(path: String): Boolean
    external fun stealthClearPaths(): Boolean
    external fun stealthListPaths(): Array<String>
    external fun stealthReadRadar(): Array<String>
    external fun stealthClearRadar(): Boolean

    /**
     * Get the user name for the uid.
     */
    external fun getUserName(uid: Int): String?

    external fun getSuperuserCount(): Int

    private const val NON_ROOT_DEFAULT_PROFILE_KEY = "$"
    private const val NOBODY_UID = 9999

    fun setDefaultUmountModules(umountModules: Boolean): Boolean {
        Profile(
            NON_ROOT_DEFAULT_PROFILE_KEY,
            NOBODY_UID,
            false,
            umountModules = umountModules
        ).let {
            return setAppProfile(it)
        }
    }

    fun isDefaultUmountModules(): Boolean {
        getAppProfile(NON_ROOT_DEFAULT_PROFILE_KEY, NOBODY_UID).let {
            return it.umountModules
        }
    }

    val kernelUAPIVersion: Int
        external get

    val managerUAPIVersion: Int
        external get

    fun isFullFeatured(): Boolean {
        if (TestOverrides.FAKE_INSTALLED) return true
        // The kernel only sets KSU_GET_INFO_FLAG_MANAGER for the ONE manager package name it was
        // compiled with, and it also checks that manager's signing certificate
        // (manager/throne_tracker.c matches the name, manager/apk_sign.c the certificate size and
        // SHA-256). A manager that is not that exact package therefore never gets the flag — no
        // matter how valid the rest of the kernel state is.
        //
        // A XenonSU build is that case on a stock KernelSU kernel. The user asked not to change
        // this app's package name, so instead of trusting the flag alone the feature gate falls
        // back to what the device can actually prove: the kernel answers the supercalls and a root
        // shell can be obtained. The kernel is running, root is live, so the full UI is correct.
        //
        // Being honest about the limit: pages that read/write the allowlist or app profiles still
        // need kernel-side manager status, because the kernel rejects those supercalls from a
        // non-manager UID. Those pages will report failures until the device runs a kernel built
        // for this manager (see kernel/Kbuild: KSU_PACKAGE_NAME / KSU_EXPECTED_SIZE /
        // KSU_EXPECTED_HASH).
        if (isManager) {
            return kernelUAPIVersion == managerUAPIVersion && rootAvailable()
        }
        return kernelUAPIVersion > 0 && rootAvailable()
    }

    @Keep
    @Immutable
    @Parcelize
    @Serializable
    data class Profile(
        // and there is a default profile for root and non-root
        val name: String,
        // current uid for the package, this is convivent for kernel to check
        // if the package name doesn't match uid, then it should be invalidated.
        val currentUid: Int = 0,

        // if this is true, kernel will grant root permission to this package
        val allowSu: Boolean = false,

        // these are used for root profile
        val rootUseDefault: Boolean = true,
        val rootTemplate: String? = null,
        val uid: Int = ROOT_UID,
        val gid: Int = ROOT_GID,
        val groups: List<Int> = mutableListOf(),
        val capabilities: List<Int> = mutableListOf(),
        val context: String = KERNEL_SU_DOMAIN,
        val namespace: Int = Namespace.INHERITED.ordinal,

        val nonRootUseDefault: Boolean = true,
        val umountModules: Boolean = true,
        var rules: String = "", // this field is save in ksud!!

        val flags: Long = FLAG_KSU_NO_NEW_PRIVS,
    ) : Parcelable {
        @Keep
        enum class RootProfileFlag(val display: String, val desc: Int) {
            NO_NEW_PRIVS(
                "NO_NEW_PRIVS",
                R.string.profile_flags_desc_no_new_privs
            )
        }

        enum class Namespace {
            INHERITED,
            GLOBAL,
            INDIVIDUAL,
        }

        constructor() : this("")
    }

    const val FLAG_KSU_NO_NEW_PRIVS = 1L
}

fun List<RootProfileFlag>.toRawFlags(): Long =
    fold(0L) { acc, flag -> acc.or(1L.shl(flag.ordinal)) }

fun List<RootProfileFlag>.toOrdinalList(): List<Int> =
    map { it.ordinal }

fun Long.toRootProfileFlags(): List<RootProfileFlag> =
    RootProfileFlag.entries.filter { 1L.shl(it.ordinal).and(this) != 0L }.toList()
