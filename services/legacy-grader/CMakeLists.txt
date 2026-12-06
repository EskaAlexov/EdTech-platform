cmake_minimum_required(VERSION 3.16)

project(edtech-grader LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)

set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(grader_lib STATIC src/grader.cpp)
target_include_directories(grader_lib PUBLIC src)
target_compile_options(grader_lib PRIVATE -Wall -Wextra)

add_executable(edtech-grader src/main.cpp)
target_link_libraries(edtech-grader PRIVATE grader_lib)
target_compile_options(grader_lib PRIVATE -Wall -Wextra)

enable_testing()

add_executable(test_grader tests/test_grader.cpp)
target_link_libraries(test_grader PRIVATE grader_lib)
add_test(NAME grader_unit_tests COMMAND test_grader)
