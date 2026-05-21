package com.example.taskmanager.model;

import com.example.taskmanager.enums.TaskStatusEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name="tasks")
@Getter
@Setter
@NoArgsConstructor
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name="title")
    @NotBlank(message = "Title cannot be blank")
    private String title;

    @Column(name="description")
    private String description;

    @Column(name="status")
    @Enumerated(EnumType.STRING)
    private TaskStatusEnum status;

    //insertable = false,updatable = false --> system will store current time during insert and will not allow updating value
    @Column(name="created_at", insertable = false,updatable = false)
    private LocalDateTime createdAt;

    //Users can have many tasks
    //fetch=FetchType.LAZY --> only fetches needed info when needed
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_id")
    private User user;

}
