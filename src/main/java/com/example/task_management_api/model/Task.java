package com.example.task_management_api.model;

import com.example.task_management_api.state.TaskState;
import com.example.task_management_api.state.TaskStateFactory;
import jakarta.persistence.*;
import java.time.LocalDate;

// Represents a task stored in the database
@Entity
@Table(
        name = "tasks",
        indexes = {
                @Index(
                        name = "idx_tasks_user_status",
                        columnList = "user_id, status"
                ),
                @Index(
                        name = "idx_tasks_user_priority",
                        columnList = "user_id, priority"
                ),
                @Index(
                        name = "idx_tasks_status_id",
                        columnList = "status, id"
                )
        }
)
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;

    // Many tasks can belong to one user
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskPriority priority;

    // State Pattern: Maintains the current state of the task (not persisted)
    @Transient
    private TaskState taskState;

    // Required by JPA
    protected Task() {
        this.taskState = TaskStateFactory.createState(this.status);
    }

    public Task(int id, String title, String description, User user,
                TaskStatus status, TaskPriority priority, LocalDate dueDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.user = user;
        this.status = status;
        this.priority = priority;
        this.dueDate = dueDate;
        this.taskState = TaskStateFactory.createState(status);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    // Keeps userId available to the API without storing a duplicate field
    public int getUserId() {
        return user != null ? user.getId() : 0;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
        // Always synchronize state with status to maintain consistency
        this.taskState = TaskStateFactory.createState(status);
    }

    // State Pattern: Get the task's state object
    public TaskState getTaskState() {
        if (taskState == null) {
            taskState = TaskStateFactory.createState(this.status);
        }
        return taskState;
    }

    // State Pattern: Set the task's state object
    public void setTaskState(TaskState taskState) {
        this.taskState = taskState;
    }

    // State Pattern: Transition to a new status with validation
    public void transitionTo(TaskStatus newStatus) {
        getTaskState().transitionTo(this, newStatus);
    }

    // State Pattern: Check if transition is valid
    public boolean canTransitionTo(TaskStatus newStatus) {
        return getTaskState().canTransitionTo(newStatus);
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
}
