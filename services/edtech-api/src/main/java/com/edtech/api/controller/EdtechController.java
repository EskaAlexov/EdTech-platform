package com.edtech.api.controller;

import com.edtech.api.dto.StudentRequest;
import com.edtech.api.dto.StudentResponse;
import com.edtech.api.dto.SubmissionResponse;
import com.edtech.api.service.EdtechService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "EdTech API", description = "Students and lab submissions management")
public class EdtechController {

    private final EdtechService edtechService;

    public EdtechController(EdtechService edtechService) {
        this.edtechService = edtechService;
    }

    @GetMapping("/students")
    @Operation(summary = "List all students")
    public List<StudentResponse> getStudents() {
        return edtechService.getAllStudents();
    }

    @PostMapping("/students")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new student")
    public StudentResponse createStudent(@Valid @RequestBody StudentRequest request) {
        return edtechService.createStudent(request);
    }

    @PostMapping(value = "/submissions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Upload student lab submission to S3 and save metadata")
    public SubmissionResponse uploadSubmission(
            @RequestParam("studentId") Long studentId,
            @RequestPart("file") MultipartFile file
    ) {
        return edtechService.uploadSubmission(studentId, file);
    }
}
