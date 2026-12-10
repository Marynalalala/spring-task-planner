package task_planner.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import task_planner.model.Priority;
import task_planner.model.Task;
import task_planner.repository.TaskRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class TaskService {

    // 1. Ін'єкція через КОНСТРУКТОР
    private final TaskRepository repository;

    // 2. Ін'єкція через СЕТЕР
    private TaskValidator validator;

    // 3. Ін'єкція напряму в ПОЛЕ
    @Autowired
    private AuditLogger auditLogger;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    @Autowired
    public void setValidator(TaskValidator validator) {
        this.validator = validator;
    }

    public List<Task> getAll(String sortBy) {
        List<Task> tasks = repository.findAll();
        if ("priority".equals(sortBy)) {
            tasks.sort(Comparator.comparing(Task::getPriority).reversed());
        } else if ("date".equals(sortBy)) {
            tasks.sort(Comparator.comparing(Task::getDueDate,
                    Comparator.nullsLast(Comparator.naturalOrder())));
        } else {
            tasks.sort(Comparator.comparing(Task::getId));
        }
        return tasks;
    }

    public Task getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Задачу не знайдено: " + id));
    }

    public Task create(String title, LocalDate dueDate, Priority priority) {
        validator.validate(title);
        Task task = repository.save(new Task(null, title, dueDate, priority));
        auditLogger.log("Створено задачу: " + title);
        return task;
    }

    public void update(Long id, String title, LocalDate dueDate, Priority priority) {
        validator.validate(title);
        Task task = getById(id);
        task.setTitle(title);
        task.setDueDate(dueDate);
        task.setPriority(priority);
        repository.save(task);
        auditLogger.log("Змінено задачу #" + id);
    }

    public void markDone(Long id) {
        Task task = getById(id);
        task.setDone(true);
        repository.save(task);
        auditLogger.log("Задачу #" + id + " виконано");
    }

    public void delete(Long id) {
        repository.deleteById(id);
        auditLogger.log("Видалено задачу #" + id);
    }
}
