package com.example.task_management.service;

import org.springframework.stereotype.Service;
import com.example.task_management.repository.TaskRepository;
import com.example.task_management.entity.Task;
import java.util.List;
import com.example.task_management.exception.TaskNotFoundException;


@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task createTask(Task task){
        return taskRepository.save(task);
    }

    public List<Task> getAllTasks(){
        return taskRepository.findAll();
    }

    public Task getTaskById(Long id){
        return taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException("Task not found"));
    }

    public Task updateTask(Long id , Task updatedTask){
        Task existingTask = getTaskById(id);
        existingTask.setTitle(updatedTask.getTitle());
        existingTask.setDescription(updatedTask.getDescription());
        existingTask.setCompleted(updatedTask.isCompleted());
        return taskRepository.save(existingTask);
    }

    public void deleteTask(Long id){
        Task existingTask = getTaskById(id);
        taskRepository.delete(existingTask);
    }


}
