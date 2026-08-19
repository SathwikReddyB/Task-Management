package com.example.task_management;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.example.task_management.entity.Task;
import com.example.task_management.repository.TaskRepository;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;


@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
public class TaskControllerIntegrationTest {

    @Autowired
    private TaskRepository taskRepository;

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createTask() throws Exception {

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"Test Task\", \"description\": \"This is a test task.\", \"completed\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Task"))
                .andExpect(jsonPath("$.description").value("This is a test task."))
                .andExpect(jsonPath("$.completed").value(false));
    }

  @Test
    void getAllTasks() throws Exception {

    taskRepository.save(
        new Task("Test Task", "This is a test task.", false)
    );

    mockMvc.perform(get("/api/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].title").value("Test Task"))
            .andExpect(jsonPath("$[0].description").value("This is a test task."))
            .andExpect(jsonPath("$[0].completed").value(false));
}

    @Test
    void getTaskById() throws Exception {
        Task task = taskRepository.save(
                new Task("Test Task", "This is a test task.", false)
        );

        mockMvc.perform(get("/api/tasks/" + task.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Task"))
                .andExpect(jsonPath("$.description").value("This is a test task."))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void updateTask() throws Exception {
        Task task = taskRepository.save(
                new Task("Test Task", "This is a test task.", false)
        );

        mockMvc.perform(put("/api/tasks/" + task.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"Updated Task\", \"description\": \"This is an updated test task.\", \"completed\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Task"))
                .andExpect(jsonPath("$.description").value("This is an updated test task."))
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void deleteTask() throws Exception {
        Task task = taskRepository.save(
                new Task("Test Task", "This is a test task.", false)
        );

        mockMvc.perform(delete("/api/tasks/" + task.getId()))
                .andExpect(status().isOk());
    }

    @Test
    void getTaskByIdNotFound() throws Exception {

    mockMvc.perform(get("/api/tasks/99999"))
            .andExpect(status().isNotFound())
            .andExpect(content().string("Task not found"));
}

    @Test
    void updateTaskNotFound() throws Exception {

        mockMvc.perform(put("/api/tasks/99999")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"Updated Task\", \"description\": \"This is an updated test task.\", \"completed\": true}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteTaskNotFound() throws Exception {

        mockMvc.perform(delete("/api/tasks/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createTaskValidationError() throws Exception {

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"\", \"description\": \"This is a test task.\", \"completed\": false}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTaskWithoutTitle() throws Exception{
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"description\": \"This is a test task.\", \"completed\": false}"))
                .andExpect(status().isBadRequest()); 
    }

    @Test
    void updateTaskValidationError() throws Exception {
        Task task = taskRepository.save(
                new Task("Test Task", "This is a test task.", false)
        );

        mockMvc.perform(put("/api/tasks/" + task.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"\", \"description\": \"This is an updated test task.\", \"completed\": true}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllTasksWhenEmpty() throws Exception {

        taskRepository.deleteAll();

        mockMvc.perform(get("/api/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
}

}