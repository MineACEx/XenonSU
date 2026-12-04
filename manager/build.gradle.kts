plugins {
    alias(libs.plugins.agp.app) apply false
    alias(libs.plugins.kotlin) apply false
    alias(libs.plugins.compose.compiler) apply false
}

extra["androidMinSdkVersion"] = 33
extra["androidTargetSdkVersion"] = 37
extra["androidCompileSdkVersion"] = 37
// 1, not 0: COUI-Kit declares a minimum compile SDK of 37.1 and the AAR metadata check
// fails the build otherwise. targetSdk and minSdk are untouched.
extra["androidCompileSdkVersionMinor"] = 1
extra["androidBuildToolsVersion"] = "37.0.0"
extra["androidCompileNdkVersion"] = libs.versions.ndk.get()
extra["androidSourceCompatibility"] = JavaVersion.VERSION_21
extra["androidTargetCompatibility"] = JavaVersion.VERSION_21
extra["managerVersionCode"] = getVersionCode()
extra["managerVersionName"] = getVersionName()

// Version numbers are pinned rather than derived from git, so every build of this fork has the same
// release identity and an update always replaces the previous install.
//
// Bumping rule: versionCode = major * 10000 + minor * 100 + patch. The first stable release is
// 1.0.0, i.e. 10000; a beta would sit below it (beta 100, alpha 10).
fun getVersionCode(): Int = 10200

fun getVersionName(): String = "v1.2.0"
