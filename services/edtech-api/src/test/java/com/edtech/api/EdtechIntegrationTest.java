package com.edtech.api;

import com.edtech.api.dto.StudentRequest;
import com.edtech.api.dto.StudentResponse;
import com.edtech.api.repository.StudentRepository;
import com.edtech.api.service.EdtechService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import software.amazon.awssdk.services.s3.S3Client;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.s3.bucket=test-bucket"
})
class EdtechIntegrationTest {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.4");

    @MockBean
    private S3Client s3Client;

    @Autowired
    private EdtechService edtechService;

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void containerStartsAndPersistsStudentInRealMySQL() {
        assertThat(mysql.isRunning()).isTrue();

        StudentResponse created = edtechService.createStudent(new StudentRequest("Ivan Petrov", "ivan@edtech.io"));

        assertThat(created.id()).isNotNull();
        assertThat(studentRepository.findById(created.id())).isPresent();
    }

    @Test
    void listStudentsReadsFromMySQL() {
        edtechService.createStudent(new StudentRequest("Anna Kim", "anna@edtech.io"));

        assertThat(edtechService.getAllStudents())
                .extracting(StudentResponse::email)
                .contains("anna@edtech.io");
    }
}
