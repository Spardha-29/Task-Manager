package com.example.taskmanager.controller;

import com.example.taskmanager.dto.TaskDto;
import com.example.taskmanager.dto.TaskWithUserDto;
import com.example.taskmanager.exception.InvalidFileFormatException;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.security.AuthenticatedUser;
import com.example.taskmanager.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@Slf4j
@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @PostMapping(value="/upload" ,consumes="multipart/form-data")
    public ResponseEntity<String> uploadTask(@RequestParam("file") MultipartFile file){

        log.info("POST /tasks /upload called with file :{}",file.getOriginalFilename());
        try{
            String json =new String(file.getBytes());
            List<TaskDto> tasks= Arrays.asList(objectMapper.readValue(json, TaskDto.class));

            List<String> violationMessage =
                            tasks.stream().flatMap(dto -> validator.validate(dto).stream())
                                    .map(v->v.getPropertyPath() + ": " +v.getMessage())
                                    .toList();

            if(!violationMessage.isEmpty()){
                log.warn("Validation failed while uploading tasks");
                return ResponseEntity.badRequest().body(String.join("\n",violationMessage));
            }
            taskService.createMultipleTasks(tasks);
            log.info("Successfully uploaded {} tasks" ,tasks.size());
            return ResponseEntity.ok("Uploaded" + tasks.size() +"tasks");
        } catch (Exception e) {
            log.error("Failed to upload tasks file");
            throw new InvalidFileFormatException("Invalid File format");
        }
    }

    @PostMapping
    public ResponseEntity<TaskDto> createTask(@Valid @RequestBody TaskDto taskdto){
        return new ResponseEntity<>(taskService.createTask(taskdto), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<TaskDto>> getAllTasks(@PageableDefault(page =0,size=5,sort ="title")Pageable pageable){
        return ResponseEntity.ok(taskService.getAllTasks(pageable));
    }

    @GetMapping("/gemini")
    public ResponseEntity<String> getGeminiRecommendation(@AuthenticationPrincipal AuthenticatedUser authenticatedUser){
        return ResponseEntity.ok(taskService.getGeminiRecommendation(authenticatedUser));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskWithUserDto> getTasksById(@AuthenticationPrincipal AuthenticatedUser authenticatedUser,
                                                @PathVariable Integer id){
        return ResponseEntity.ok(taskService.getTaskById(authenticatedUser,id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> updateTask(
            @PathVariable Integer id, @Valid @RequestBody TaskDto taskDto){
        return  ResponseEntity.ok(taskService.updateTask(id,taskDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Integer id){
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
