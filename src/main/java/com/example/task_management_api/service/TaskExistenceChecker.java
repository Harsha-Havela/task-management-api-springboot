package com.example.task_management_api.service;

/**
 * Interface for checking task existence without creating circular dependencies.
 * Follows the Interface Segregation Principle (ISP) and Dependency Inversion Principle (DIP).
 */
public interface TaskExistenceChecker {
    
    /**
     * Checks whether any tasks are assigned to the specified user.
     * 
     * @param userId the ID of the user to check
     * @return true if the user has assigned tasks, false otherwise
     */
    boolean hasTasksForUser(int userId);
}
