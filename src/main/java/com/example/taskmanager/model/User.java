package com.example.taskmanager.model;

import com.example.taskmanager.enums.Role;
import com.example.taskmanager.enums.TaskStatusEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
    @Table(name="users")
    @Getter
    @Setter
    @NoArgsConstructor
    public class User {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer id;

        @Column(name="name")
        private String name;

        @Column(name="email",nullable = false,unique=true)
        private String email;

        @Column(name="password",nullable = false)
        private String password;

        @Enumerated(EnumType.STRING)
        @Column(name = "role" ,nullable = false)
        private Role role;

        @OneToMany(mappedBy = "user" , fetch=FetchType.LAZY)
        private List<Task> tasks;

    }
