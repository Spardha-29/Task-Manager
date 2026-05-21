package com.example.taskmanager.security;

import com.example.taskmanager.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class AuthenticatedUser {
    private final String email;
    private final Role role;
}
