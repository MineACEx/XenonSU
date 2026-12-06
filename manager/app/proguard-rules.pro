# Protobuf
-shrinkunusedprotofields

# Commons-compress
-dontwarn com.github.luben.zstd.**

# XenonSU Plugin Engine v2: keep public DEX plugin SDK API un-obfuscated
-keep class me.weishu.kernelsu.plugin.api.** { *; }
-keep interface me.weishu.kernelsu.plugin.api.** { *; }
