package com.example.taskmanager.dto;

import com.example.taskmanager.enums.TaskStatusEnum;
import com.example.taskmanager.model.User;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public class TaskWithUserDto {

        private Integer id;

        @NotBlank
        private String title;

        @NotBlank
        private String description;

        private TaskStatusEnum status;

        private UserDto user;
}
