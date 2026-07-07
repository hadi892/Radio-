cmake_minimum_required(VERSION 3.22.1)

project("fmjni")

add_library(fmjni SHARED
        libfm_jni.cpp
        fmr_core.cpp
        fmr_err.cpp
        common.cpp
)

find_library(log-lib log)

target_link_libraries(fmjni
        ${log-lib}
)
