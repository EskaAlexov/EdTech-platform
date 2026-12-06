#pragma once
#include <string>

struct GradeResult {
    std::string status; // "PASS", "FAIL", "ERROR"
    std::string message;
    std::string file;
    std::size_t lines = 0;
    std::size_t bytes = 0;
    int score = 0;
    int exit_code = 0;  // 0 = PASS, 1 = FAIL, 2 = ERROR
};

GradeResult grade_file(const std::string& path, std::size_t max_bytes = 1048576);
std::string to_json(const GradeResult& result);
