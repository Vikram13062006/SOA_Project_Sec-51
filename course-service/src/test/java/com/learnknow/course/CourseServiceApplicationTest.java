package com.learnknow.course;

import com.learnknow.course.repository.CourseRepository;
import com.learnknow.course.repository.ModuleRepository;
import com.learnknow.course.repository.ResourceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class CourseServiceApplicationTest {
    @Test
    void reportsThePortOfTheCurrentServiceInstance() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("server.port", "8082")
                .withProperty("local.server.port", "8087");
        CourseServiceApplication.Controller controller = new CourseServiceApplication.Controller(
                mock(CourseRepository.class),
                mock(ModuleRepository.class),
                mock(ResourceRepository.class),
                environment);

        assertThat(controller.currentInstance())
                .containsEntry("service", "COURSE-SERVICE")
                .containsEntry("port", "8087");
    }
}
