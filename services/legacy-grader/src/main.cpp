#include "grader.hpp"
#include <csignal>
#include <iostream>

static volatile std::sig_atomic_t g_interrupted = 0;

static void handle_signal(int) {
    g_interrupted = 1;
}

int main(int argc, char* argv[]) {
    std::signal(SIGINT, handle_signal);
    std::signal(SIGTERM, handle_signal);

    if (argc != 2) {
        GradeResult err{"ERROR", "Usage: edtech-grader <submission-file>", "", 0, 0, 0, 2};
        std::cout << to_json(err) << "\n";
        return err.exit_code;
    }

    if (g_interrupted) {
        GradeResult err{"ERROR", "Interrupted by signal", argv[1], 0, 0, 0, 2};
        std::cout << to_json(err) << "\n";
        return err.exit_code;
    }

    GradeResult result = grade_file(argv[1]);
    std::cout << to_json(result) << "\n";
    return result.exit_code;
}
