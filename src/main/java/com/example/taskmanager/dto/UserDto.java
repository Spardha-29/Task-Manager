package com.example.taskmanager.dto;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class UserDto {

    private Integer id;

    @NotBlank
    private String name;

    @NotBlank
    private String email;

}
