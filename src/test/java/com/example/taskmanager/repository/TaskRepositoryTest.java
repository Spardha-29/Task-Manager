package com.example.taskmanager.repository;

import com.example.taskmanager.model.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
public class TaskRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Test
    void saveTask_shouldPersistsTaskInDatabase(){
        Task task = new Task();

    }
}
