package com.example.taskmanager.controller;

import com.example.taskmanager.dto.UserDto;
import com.example.taskmanager.dto.UserWithTaskDto;
import com.example.taskmanager.model.User;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.service.UserService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<UserWithTaskDto> getUserById(@PathVariable Integer id){
        User user= (User) userRepository.findUserById(id);

        return ResponseEntity.ok(modelMapper.map(user, UserWithTaskDto.class));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<UserWithTaskDto>> getAllUsers(){
        return ResponseEntity.ok(userService.getAllUsers());
    }
}
