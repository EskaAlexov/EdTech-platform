#include "../src/grader.cpp"
#include <cassert>
#include <filesystem>
#include <fstream>
#include <iostream>

namespace fs = std::filesystem;

static std::string write_temp(const std::string& name, const std::string& content) {
    fs::path p = fs::temp_directory_path() / name;
    std::ofstream out(p);
    out << content;
    return p.string();
}

int main() {
    // 1. Valid submission
    auto valid = write_temp("edtech_valid.cpp", "int main() {\n    return 0;\n}\n");
    auto r1 = grade_file(valid);
    assert(r1.status == "PASS" && r1.exit_code == 0 && r1.score == 100 && r1.lines == 3);

    // 2. Forbidden system() call
    auto bad = write_temp("edtech_bad.cpp", "#include <cstdlib>\nint main(){ system(\"rm -rf /\"); }\n");
    auto r2 = grade_file(bad);
    assert(r2.status == "FAIL" && r2.exit_code == 1 && r2.score == 0);

    // 3. Empty file
    auto empty = write_temp("edtech_empty.cpp", "");
    auto r3 = grade_file(empty);
    assert(r3.status == "FAIL" && r3.exit_code == 1);

    // 4. Oversized file (limit 10 bytes)
    auto big = write_temp("edtech_big.cpp", "0123456789abcdef");
    auto r4 = grade_file(big, 10);
    assert(r4.status == "ERROR" && r4.exit_code == 2);

    // 5. Non-existent file
    auto r5 = grade_file("/non/existent/path/file.cpp");
    assert(r5.status == "ERROR" && r5.exit_code == 2);

    fs::remove(valid);
    fs::remove(bad);
    fs::remove(empty);
    fs::remove(big);

    std::cout << "All 5 legacy-grader unit tests passed!\n";
    return 0;
}
