package com.example.taskmanager.service;

import com.example.taskmanager.dto.TaskDto;
import com.example.taskmanager.dto.TaskWithUserDto;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.example.taskmanager.enums.Role;
import com.example.taskmanager.exception.TaskNotFoundException;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.boot.autoconfigure.pulsar.PulsarProperties;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final ModelMapper modelMapper;

    @Value("${google.api.key:}")
    private String googleApiKey;

    public TaskDto createTask(TaskDto taskDto){

        log.info("Creating new task with title: "+ taskDto.getTitle());
        Task task = modelMapper.map(taskDto,Task.class);
        Task savedTask=taskRepository.save(task);

        log.info("Task saved successfully with id {} ",savedTask.getId());
        return modelMapper.map(savedTask,TaskDto.class);
    }

    public void createMultipleTasks(List<TaskDto> taskDtos){

        log.info("Creating {} tasks in bulk", taskDtos.size());
        List<Task> tasks =taskDtos.stream()
                .map(taskDto -> modelMapper.map(taskDto,Task.class))
                .toList();

        log.info("Bulk task creation done successfully");
        taskRepository.saveAll(tasks);
    }

    public String getGeminiRecommendation(AuthenticatedUser authenticatedUser){
        if(googleApiKey == null || googleApiKey.isBlank()){
            throw new RuntimeException("Google API key is not configured. Set the GOOGLE_KEY environment variable.");
        }
        Client client= Client.builder().apiKey(googleApiKey).build();

        String query="Can you recommend what task should I start?\n";

        String tasksAsText = taskRepository
                .findByUser_Email(authenticatedUser.getEmail())
                .stream()
                .map(task->"task : " + task.getTitle())
                .collect(Collectors.joining("\n"));

                GenerateContentResponse response=
                        client.models.generateContent(
                                "gemini-2.0-flash",
                                query+ tasksAsText,
                                null);
                        return response.text();
    }
    public Page<TaskDto> getAllTasks(Pageable pageable){

        Sort forcedSort=Sort.by("title").descending();

        log.info("Fetching tasks with page:{} size:{} ,sort:{}",
                pageable.getPageNumber(),
                pageable.getPageSize(),
                pageable.getSort());
             return taskRepository.findAll(pageable)
                     .map(task -> modelMapper.map(task,TaskDto.class));
    }

    public TaskWithUserDto getTaskById(AuthenticatedUser currentUser, Integer id)  {

        log.info("Fetching tasks by id: {}", id);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        AuthenticatedUser authenticatedUser = (AuthenticatedUser) authentication.getPrincipal();

        //Fetch the task or throw exception if not found
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Tasks with id {} not found", id);
                    return new TaskNotFoundException("Task not found with id " + id);
                });

        //Enforce ownership: only the owner or ADMIN can access
        if (authenticatedUser.getRole() != Role.ADMIN && task.getUser() != null &&
                !task.getUser().getEmail().equals(authenticatedUser.getEmail())) {
            log.warn("User {} is not found to access task {}", authenticatedUser.getEmail(), id);
            throw new TaskNotFoundException("You donot own this task");
        }

        //Map Entity to DTO
        TaskWithUserDto taskDto = modelMapper.map(task, TaskWithUserDto.class);
        taskDto.setStatus(taskDto.getStatus());

        log.debug("Returning task DTO for task id {}", task.getId());
        return taskDto;
    }

    public TaskDto updateTask(Integer id, TaskDto taskDto){
        Task existingTask=taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found at"+ id));
        existingTask.setTitle(taskDto.getTitle());
        existingTask.setDescription(taskDto.getDescription());
        existingTask.setStatus(taskDto.getStatus());

        Task updatedTask= taskRepository.save(existingTask);
        return modelMapper.map(updatedTask,TaskDto.class);

    }

    public void deleteTask(Integer id){
        log.info("Deleting task with id {} ",id);
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException("Task not found at"+ id);
        }
        taskRepository.deleteById(id);
        log.info("Task deleted successfully with id{}", id);
    }
}
