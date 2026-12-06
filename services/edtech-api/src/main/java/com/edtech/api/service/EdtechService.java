package com.edtech.api.service;

import com.edtech.api.dto.StudentRequest;
import com.edtech.api.dto.StudentResponse;
import com.edtech.api.dto.SubmissionResponse;
import com.edtech.api.entity.Student;
import com.edtech.api.entity.Submission;
import com.edtech.api.repository.StudentRepository;
import com.edtech.api.repository.SubmissionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
public class EdtechService {

    private final StudentRepository studentRepository;
    private final SubmissionRepository submissionRepository;
    private final S3Client s3Client;
    private final String bucket;

    public EdtechService(
            StudentRepository studentRepository,
            SubmissionRepository submissionRepository,
            S3Client s3Client,
            @Value("${app.s3.bucket}") String bucket
    ) {
        this.studentRepository = studentRepository;
        this.submissionRepository = submissionRepository;
        this.s3Client = s3Client;
        this.bucket = bucket;
    }

    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(s -> new StudentResponse(s.getId(), s.getFullName(), s.getEmail(), s.getCreatedAt()))
                .toList();
    }

    public StudentResponse createStudent(StudentRequest request) {
        Student saved = studentRepository.save(new Student(request.fullName(), request.email()));
        return new StudentResponse(saved.getId(), saved.getFullName(), saved.getEmail(), saved.getCreatedAt());
    }

    public SubmissionResponse uploadSubmission(Long studentId, MultipartFile file) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        }
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "submission.bin";
        String s3Key = "submissions/" + studentId + "/" + UUID.randomUUID() + "_" + originalName;

        try {
            s3Client.putObject(
                    PutObjectRequest.builder().bucket(bucket).key(s3Key).build(),
                    RequestBody.fromBytes(file.getBytes())
            );
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to read file", e);
        }

        Submission saved = submissionRepository.save(new Submission(studentId, originalName, s3Key));
        return new SubmissionResponse(saved.getId(), saved.getStudentId(), saved.getFileName(), saved.getS3Key(), saved.getSubmittedAt());
    }
}
