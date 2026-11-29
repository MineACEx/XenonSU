package me.weishu.kernelsu

/**
 * Build-time switches that fake an installed state.
 *
 * These existed only while the COUI restyle was being developed: the tree is not registered in
 * SukiSU Nova's dynamic-manager allowlist, so the kernel never sets KSU_GET_INFO_FLAG_MANAGER and
 * every screen would have fallen back to the "not installed" state.
 *
 * They are now off, which is what a real build ships: the manager reports whatever the kernel
 * actually says, and an unrooted device correctly shows the install entry points instead of a
 * fabricated working state.
 */
object TestOverrides {
    /** Report the manager as recognised by the kernel. Off: the real JNI answer is used. */
    const val FAKE_INSTALLED = false
}
