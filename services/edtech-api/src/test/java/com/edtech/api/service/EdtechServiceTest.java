package com.edtech.api.service;

import com.edtech.api.dto.StudentRequest;
import com.edtech.api.dto.StudentResponse;
import com.edtech.api.dto.SubmissionResponse;
import com.edtech.api.entity.Student;
import com.edtech.api.entity.Submission;
import com.edtech.api.repository.StudentRepository;
import com.edtech.api.repository.SubmissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EdtechServiceTest {

    @Mock private StudentRepository studentRepository;
    @Mock private SubmissionRepository submissionRepository;
    @Mock private S3Client s3Client;

    private EdtechService service;

    @BeforeEach
    void setUp() {
        service = new EdtechService(studentRepository, submissionRepository, s3Client, "edtech-student-artifacts");
    }

    @Test
    void createStudent_savesAndReturnsDto() {
        when(studentRepository.save(any(Student.class))).thenReturn(new Student("Alice", "alice@edtech.io"));

        StudentResponse res = service.createStudent(new StudentRequest("Alice", "alice@edtech.io"));

        assertThat(res.fullName()).isEqualTo("Alice");
        assertThat(res.email()).isEqualTo("alice@edtech.io");
    }

    @Test
    void getAllStudents_returnsMappedList() {
        when(studentRepository.findAll()).thenReturn(List.of(new Student("Bob", "bob@edtech.io")));

        List<StudentResponse> list = service.getAllStudents();

        assertThat(list).hasSize(1);
        assertThat(list.getFirst().email()).isEqualTo("bob@edtech.io");
    }

    @Test
    void uploadSubmission_uploadsToS3AndSavesMetadata() {
        when(studentRepository.existsById(1L)).thenReturn(true);
        when(submissionRepository.save(any(Submission.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        MockMultipartFile file = new MockMultipartFile("file", "lab1.cpp", "text/plain", "int main(){}".getBytes());

        SubmissionResponse res = service.uploadSubmission(1L, file);

        verify(s3Client, times(1)).putObject(any(PutObjectRequest.class), any(RequestBody.class));
        assertThat(res.fileName()).isEqualTo("lab1.cpp");
        assertThat(res.s3Key()).startsWith("submissions/1/");
    }

    @Test
    void uploadSubmission_throwsWhenStudentNotFound() {
        when(studentRepository.existsById(99L)).thenReturn(false);
        MockMultipartFile file = new MockMultipartFile("file", "lab1.cpp", "text/plain", "code".getBytes());

        assertThrows(ResponseStatusException.class, () -> service.uploadSubmission(99L, file));
        verifyNoInteractions(s3Client);
    }
}
