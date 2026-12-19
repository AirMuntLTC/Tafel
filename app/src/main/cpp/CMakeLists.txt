cmake_minimum_required(VERSION 3.22.1)
project("tafel_native")

add_library(tafel_native SHARED tafel_native.cpp)
find_library(log-lib log)
target_link_libraries(tafel_native ${log-lib})
