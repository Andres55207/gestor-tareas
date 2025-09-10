package com.example.gestor_tareas.controller;

import com.example.gestor_tareas.model.Task;
import com.example.gestor_tareas.repository.TaskRepository;
import com.example.gestor_tareas.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/tasks")
public class TaskController {

    private final TaskRepository repo;
    private final UserRepository userRepo;

    public TaskController(TaskRepository repo, UserRepository userRepo) {
        this.repo = repo;
        this.userRepo = userRepo;
    }

    @GetMapping
    public String listTasks(@RequestParam(required = false) String status,
                            @RequestParam(required = false) String priority,
                            @RequestParam(required = false) String success, 
                            Model model,
                            Principal principal) {

        List<Task> tasks;
        if (status != null) {
            tasks = repo.findByStatus(Task.Status.valueOf(status.toUpperCase()));
        } else if (priority != null) {
            tasks = repo.findByPriority(Task.Priority.valueOf(priority.toUpperCase()));
        } else {
            tasks = repo.findAll();
        }

        model.addAttribute("tasks", tasks);
        model.addAttribute("success", success);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedPriority", priority);

        
        if (principal != null) {
            userRepo.findByEmail(principal.getName()).ifPresent(user ->
                model.addAttribute("username", user.getNombre() + " " + user.getApellido())
            );
        } else {
            model.addAttribute("username", "Invitado");
        }

        return "tasks";
    }

    @GetMapping("/new")
    public String showForm(Task task, Model model) {
        model.addAttribute("priorities", Task.Priority.values());
        model.addAttribute("statuses", Task.Status.values());
        return "task-form";
    }

    @PostMapping("/save")
    public String saveTask(@Valid Task task, BindingResult br, Model model) {
        if (br.hasErrors()) {
            model.addAttribute("priorities", Task.Priority.values());
            model.addAttribute("statuses", Task.Status.values());
            return "task-form";
        }
        repo.save(task);
        return "redirect:/tasks?success=created";
    }

    @GetMapping("/edit/{id}")
    public String editTask(@PathVariable Long id, Model model) {
        Task task = repo.findById(id).orElseThrow();
        model.addAttribute("task", task);
        model.addAttribute("priorities", Task.Priority.values());
        model.addAttribute("statuses", Task.Status.values());
        return "task-form";
    }

    @PostMapping("/update/{id}")
    public String updateTask(@PathVariable Long id,
                             @Valid Task task, BindingResult br, Model model) {
        if (br.hasErrors()) {
            model.addAttribute("priorities", Task.Priority.values());
            model.addAttribute("statuses", Task.Status.values());
            return "task-form";
        }
        task.setId(id);
        repo.save(task);
        return "redirect:/tasks?success=updated";
    }

    @GetMapping("/delete/{id}")
    public String deleteTask(@PathVariable Long id) {
        repo.deleteById(id);
        return "redirect:/tasks?success=deleted";
    }
}
