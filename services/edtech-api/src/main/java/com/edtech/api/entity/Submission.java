package com.edtech.api.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "submissions")
public class Submission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long studentId;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String s3Key;

    @Column(nullable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();

    public Submission() {}

    public Submission(Long studentId, String fileName, String s3Key) {
        this.studentId = studentId;
        this.fileName = fileName;
        this.s3Key = s3Key;
    }

    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public String getFileName() { return fileName; }
    public String getS3Key() { return s3Key; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
}
