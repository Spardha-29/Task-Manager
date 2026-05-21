package com.example.taskmanager.service;

import com.example.taskmanager.dto.TaskDto;
import com.example.taskmanager.dto.TaskWithUserDto;
import com.example.taskmanager.dto.UserWithTaskDto;
import com.example.taskmanager.exception.TaskNotFoundException;
import com.example.taskmanager.exception.UserNotFoundException;
import com.example.taskmanager.model.Task;
import org.springframework.data.domain.Page;
import com.example.taskmanager.model.User;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;


import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;


import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private TaskService taskService;

    @Test
    void createTask_shouldSaveAndReturnTaskDto(){

        TaskDto inputDto= new TaskDto();
        inputDto.setTitle("Learn Spring");

        Task taskEntity =new Task();
        Task savedTask = new Task();
        savedTask.setId(1);

        TaskDto returnedDto= new TaskDto();
        returnedDto.setTitle("Learn spring");

        when(modelMapper.map(inputDto, Task.class))
                .thenReturn(taskEntity);

        when(taskRepository.save(taskEntity))
                .thenReturn(savedTask);

        when(modelMapper.map(savedTask,TaskDto.class))
                .thenReturn(returnedDto);

        TaskDto result = taskService.createTask(inputDto);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Learn Spring");
        verify(taskRepository, times(1)).save(taskEntity);
    }

    @Test
    void createMultipleTasks_shouldSaveAllTasks() {

        TaskDto dto1 = new TaskDto();
        TaskDto dto2 = new TaskDto();

        Task task1 = new Task();
        Task task2 = new Task();

        when(modelMapper.map(dto1, Task.class)).thenReturn(task1);
        when(modelMapper.map(dto2, Task.class)).thenReturn(task2);

        taskService.createMultipleTasks(List.of(dto1, dto2));
        verify(taskRepository, times(1)).saveAll(List.of(task1, task2));
    }

        @Test
                void getAllTasks_shouldReturnMappedPage(){
            Pageable pageable= PageRequest.of(0,5, Sort.by("id"));

                    Task task = new Task();
               Page<Task> taskPage= new PageImpl<>(List.of(task));

                TaskDto dto = new TaskDto();

                when(taskRepository.findAll(pageable)).thenReturn(taskPage);

                when(modelMapper.map(task,TaskDto.class)).thenReturn(dto);

                Page<TaskDto> result= taskService.getAllTasks(pageable);

                assertThat(1).isEqualTo(result.getContent().size());
                verify(taskRepository, times(1)).findAll(pageable);
        }

        @Test
        void getTaskById_shouldReturnTaskWithUserDto(){
            Integer taskId=1;

            Task task = new Task();
            task.setId(taskId);

            TaskWithUserDto dto = new TaskWithUserDto();
            dto.setId(taskId);

            when(taskRepository.findById(taskId))
                    .thenReturn(Optional.of(task));

            when(modelMapper.map(task, TaskWithUserDto.class))
                    .thenReturn(dto);

            TaskDto result= taskService.getTaskById(taskId);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(taskId);
            verify(taskRepository, times(1)).findById(taskId);
        }

        @Test
        void getTaskById_shouldThrowException_whenTaskNotFound(){
            Integer taskId= 99;

            when(taskRepository.findById(taskId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(()->taskService.getTaskById(taskId))
                    .isInstanceOf(TaskNotFoundException.class)
                    .hasMessage("Task Not found with Id"+ taskId);

            verify(taskRepository,times(1)).findById(taskId);
        }

        @Test
    void updateTask_shouldUpdateAndReturnDto(){
        Integer taskId=1;
         Task existingTask =new Task();
         existingTask.setId(taskId);

         TaskDto updateDto=new TaskDto();
         updateDto.setTitle("Updated");

         Task updatedTask =new Task();
         updatedTask.setId(taskId);

         TaskDto returnedDto = new TaskDto();
         returnedDto.setTitle("Updated");

         when(taskRepository.findById(taskId))
                 .thenReturn(Optional.of(existingTask));

         when(taskRepository.save(existingTask))
                 .thenReturn(updatedTask);

         when(modelMapper.map(updatedTask , TaskDto.class))
                 .thenReturn(returnedDto);

         TaskDto result=taskService.updateTask(taskId,updateDto);

         assertThat(result.getTitle()).isEqualTo("Updated");
         verify(taskRepository, times(1)).findById(taskId);
         verify(taskRepository, times(1)).save(existingTask);
        }

        @Test
       void deleteTasks_shouldThrowException_whenTaskNotFound(){

        Integer taskId= 5;

        when(taskRepository.existsById(taskId))
                .thenReturn(false);

        assertThatThrownBy(()->taskService.deleteTask(taskId))
                .isInstanceOf(TaskNotFoundException.class);

        verify(taskRepository,times(1)).existsById(taskId);
        }
}
