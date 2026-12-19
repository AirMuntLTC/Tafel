cmake_minimum_required(VERSION 3.22.1)
project("tafel_engine")

add_library(tafel_engine SHARED tafel_engine.cpp)
find_library(log-lib log)
target_link_libraries(tafel_engine ${log-lib})
