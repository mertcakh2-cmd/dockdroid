cmake_minimum_required(VERSION 3.22.1)
project(dockdroid C CXX)
add_library(dockdroid SHARED jni.cpp demux.c)
