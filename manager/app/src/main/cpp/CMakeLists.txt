
# For more information about using CMake with Android Studio, read the
# documentation: https://d.android.com/studio/projects/add-native-code.html

# Sets the minimum version of CMake required to build the native library.
cmake_minimum_required(VERSION 3.18.1)

project("kernelsu")

find_package(cxx REQUIRED CONFIG)
link_libraries(cxx::cxx)

add_library(kernelsu
        SHARED
        jni.cc
        ksu.cc
        )

# Resolve the shared uapi headers from the repository root by relative path, the same way the
# upstream manager does. Junctioning uapi/ into cpp/ made AGP dereference the link while packaging
# native sources, and the copy it produced could carry an older ksu_get_info_cmd without the
# uapi_version field (12 bytes), so _IOR('K', 2, ...) built the wrong request number, the kernel
# answered -ENOTTY, the legacy fallback ran, and kernelUAPIVersion read 0 forever.
target_include_directories(kernelsu PRIVATE . ${CMAKE_CURRENT_SOURCE_DIR}/../../../../..)

find_library(log-lib log)

target_link_libraries(kernelsu ${log-lib})

add_library(adbroot SHARED adbroot.cc)
target_link_libraries(adbroot ${log-lib})
