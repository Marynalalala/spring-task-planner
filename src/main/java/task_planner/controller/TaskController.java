package task_planner.controller;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;
import task_planner.model.Priority;
import task_planner.model.Task;
import task_planner.service.AuditLogger;
import task_planner.service.OperationStamp;
import task_planner.service.TaskService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Controller
public class TaskController {

    private final TaskService taskService;
    private final AuditLogger auditLogger;
    private final DateTimeFormatter dateFormatter;
    private final ObjectProvider<OperationStamp> stampProvider;

    public TaskController(TaskService taskService,
                          AuditLogger auditLogger,
                          DateTimeFormatter dateFormatter,
                          ObjectProvider<OperationStamp> stampProvider) {
        this.taskService = taskService;
        this.auditLogger = auditLogger;
        this.dateFormatter = dateFormatter;
        this.stampProvider = stampProvider;
    }

    @GetMapping("/")
    public String list(@RequestParam(required = false) String sort, Model model) {
        model.addAttribute("tasks", taskService.getAll(sort));
        model.addAttribute("formatter", dateFormatter);
        model.addAttribute("sort", sort);
        return "tasks";
    }

    @GetMapping("/tasks/new")
    public String newForm(Model model) {
        model.addAttribute("task", new Task());
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("action", "/tasks/create");
        return "task-form";
    }

    @PostMapping("/tasks/create")
    public String create(@RequestParam String title,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                         @RequestParam Priority priority,
                         Model model) {
        try {
            taskService.create(title, dueDate, priority);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("task", new Task(null, title, dueDate, priority));
            model.addAttribute("priorities", Priority.values());
            model.addAttribute("action", "/tasks/create");
            return "task-form";
        }
        return "redirect:/";
    }

    @GetMapping("/tasks/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("task", taskService.getById(id));
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("action", "/tasks/" + id + "/update");
        return "task-form";
    }

    @PostMapping("/tasks/{id}/update")
    public String update(@PathVariable Long id,
                         @RequestParam String title,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                         @RequestParam Priority priority,
                         Model model) {
        try {
            taskService.update(id, title, dueDate, priority);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("task", new Task(id, title, dueDate, priority));
            model.addAttribute("priorities", Priority.values());
            model.addAttribute("action", "/tasks/" + id + "/update");
            return "task-form";
        }
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/done")
    public String done(@PathVariable Long id) {
        taskService.markDone(id);
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/delete")
    public String delete(@PathVariable Long id) {
        taskService.delete(id);
        return "redirect:/";
    }

    // Демонстрація singleton і prototype
    @GetMapping("/beans")
    public String beans(Model model) {
        OperationStamp p1 = stampProvider.getObject();
        OperationStamp p2 = stampProvider.getObject();
        model.addAttribute("prototype1", p1.getId());
        model.addAttribute("prototype2", p2.getId());
        model.addAttribute("loggerHash", System.identityHashCode(auditLogger));
        model.addAttribute("serviceHash", System.identityHashCode(taskService));
        model.addAttribute("entries", auditLogger.getEntries());
        return "beans";
    }
}
