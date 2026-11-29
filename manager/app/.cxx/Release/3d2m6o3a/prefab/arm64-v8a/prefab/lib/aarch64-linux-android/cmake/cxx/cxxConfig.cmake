if(NOT TARGET cxx::cxx)
add_library(cxx::cxx STATIC IMPORTED)
set_target_properties(cxx::cxx PROPERTIES
    IMPORTED_LOCATION "D:/gradle_home/caches/9.7.1/transforms/343cf7b38391bb76200bc2bbb3bc7a80/transformed/libcxx-29.0.14206865/prefab/modules/cxx/libs/android.arm64-v8a/libcxx.a"
    INTERFACE_INCLUDE_DIRECTORIES "D:/gradle_home/caches/9.7.1/transforms/343cf7b38391bb76200bc2bbb3bc7a80/transformed/libcxx-29.0.14206865/prefab/modules/cxx/include"
    INTERFACE_LINK_LIBRARIES ""
)
endif()

