package ru.AlexProgrammer.Java_HomeworkSem7_SpringSecurity;

import org.springframework.boot.test.autoconfigure.web.client.AutoConfigureWebClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.test.context.ActiveProfiles;
import ru.AlexProgrammer.Auth.JavaHomeworkSem7SpringSecurityApplication;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT, classes = JavaHomeworkSem7SpringSecurityApplication.class)
@AutoConfigureWebClient
public class JUnitSpringBootBase {
    @TestConfiguration
    static class TestSecurityConfiguration {
    }
}
