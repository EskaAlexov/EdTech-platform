#include "grader.hpp"
#include <filesystem>
#include <fstream>
#include <sstream>

namespace fs = std::filesystem;

static std::string escape_json(const std::string& input) {
    std::string out;
    out.reserve(input.size());
    for (char c : input) {
        if (c == '\\') out += "\\\\";
        else if (c == '"') out += "\\\"";
        else if (c == '\n') out += "\\n";
        else out += c;
    }
    return out;
}

GradeResult grade_file(const std::string& path, std::size_t max_bytes) {
    GradeResult res;
    res.file = path;

    std::error_code ec;
    if (!fs::exists(path, ec) || !fs::is_regular_file(path, ec)) {
        res.status = "ERROR";
        res.message = "File not found or not a regular file";
        res.exit_code = 2;
        return res;
    }

    auto size = fs::file_size(path, ec);
    if (ec || size > max_bytes) {
        res.status = "ERROR";
        res.message = "File exceeds maximum allowed size limit";
        res.exit_code = 2;
        return res;
    }

    std::ifstream in(path);
    if (!in.is_open()) {
        res.status = "ERROR";
        res.message = "Cannot open file for reading";
        res.exit_code = 2;
        return res;
    }

    res.bytes = static_cast<std::size_t>(size);
    std::string line;
    bool has_forbidden_call = false;

    while (std::getline(in, line)) {
        res.lines++;
        if (line.find("system(") != std::string::npos) {
            has_forbidden_call = true;
        }
    }

    if (res.bytes == 0 || res.lines == 0) {
        res.status = "FAIL";
        res.message = "Submission file is empty";
        res.score = 0;
        res.exit_code = 1;
        return res;
    }

    if (has_forbidden_call) {
        res.status = "FAIL";
        res.message = "Forbidden system() call detected";
        res.score = 0;
        res.exit_code = 1;
        return res;
    }

    res.status = "PASS";
    res.message = "All checks passed";
    res.score = 100;
    res.exit_code = 0;
    return res;
}

std::string to_json(const GradeResult& r) {
    std::ostringstream oss;
    oss << "{"
        << "\"status\":\"" << escape_json(r.status) << "\","
        << "\"message\":\"" << escape_json(r.message) << "\","
        << "\"file\":\"" << escape_json(r.file) << "\","
        << "\"lines\":" << r.lines << ","
        << "\"bytes\":" << r.bytes << ","
        << "\"score\":" << r.score
        << "}";
    return oss.str();
}
