package task_planner.rest;

import org.springframework.stereotype.Service;
import task_planner.model.Priority;
import task_planner.model.Task;
import task_planner.service.AuditLogger;
import task_planner.service.TaskService;
import task_planner.service.TaskValidator;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
public class TaskRestService {

    private final TaskService taskService;
    private final TaskValidator validator;
    private final AuditLogger auditLogger;

    public TaskRestService(TaskService taskService, TaskValidator validator, AuditLogger auditLogger) {
        this.taskService = taskService;
        this.validator = validator;
        this.auditLogger = auditLogger;
    }

    public PageResponse<TaskResponse> findFilteredAndPaged(
            Boolean done,
            Priority priority,
            String search,
            String sort,
            int page,
            int size
    ) {
        if (page < 0) {
            throw new IllegalArgumentException("Номер сторінки (page) не може бути від'ємним");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Розмір сторінки (size) має бути в межах від 1 до 100");
        }

        List<Task> tasks = new ArrayList<>(taskService.getAll(sort));

        if (done != null) {
            tasks = tasks.stream()
                    .filter(t -> t.isDone() == done)
                    .toList();
        }
        if (priority != null) {
            tasks = tasks.stream()
                    .filter(t -> t.getPriority() == priority)
                    .toList();
        }
        if (search != null && !search.isBlank()) {
            String needle = search.trim().toLowerCase(Locale.ROOT);
            tasks = tasks.stream()
                    .filter(t -> t.getTitle() != null && t.getTitle().toLowerCase(Locale.ROOT).contains(needle))
                    .toList();
        }

        long totalElements = tasks.size();
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        int fromIndex = Math.min(page * size, tasks.size());
        int toIndex = Math.min(fromIndex + size, tasks.size());

        List<TaskResponse> pageItems = tasks.subList(fromIndex, toIndex).stream()
                .map(TaskResponse::from)
                .toList();

        return new PageResponse<>(
                pageItems,
                page,
                size,
                totalElements,
                totalPages,
                page + 1 < totalPages,
                page > 0 && totalPages > 0
        );
    }

    public TaskResponse getById(Long id) {
        return TaskResponse.from(findTaskOrThrow(id));
    }

    public TaskResponse create(TaskCreateRequest request) {
        Priority effectivePriority = request.priority() != null ? request.priority() : Priority.MEDIUM;
        Task created = taskService.create(request.title(), request.dueDate(), effectivePriority);
        return TaskResponse.from(created);
    }

    public TaskResponse replace(Long id, TaskUpdateRequest request) {
        findTaskOrThrow(id);
        taskService.update(id, request.title(), request.dueDate(), request.priority());
        Task updated = findTaskOrThrow(id);
        updated.setDone(request.done());
        return TaskResponse.from(updated);
    }

    public TaskResponse mergePatch(Long id, Map<String, Object> patchFields) {
        if (patchFields == null) {
            throw new IllegalArgumentException("Тіло JSON Merge Patch має бути JSON-об'єктом");
        }
        Task task = findTaskOrThrow(id);

        if (patchFields.containsKey("title")) {
            Object rawTitle = patchFields.get("title");
            if (!(rawTitle instanceof String strTitle)) {
                throw new IllegalArgumentException("Поле 'title' має бути рядком");
            }
            validator.validate(strTitle);
            task.setTitle(strTitle);
        }

        if (patchFields.containsKey("dueDate")) {
            task.setDueDate(parseLocalDate(patchFields.get("dueDate")));
        }

        if (patchFields.containsKey("priority")) {
            Priority parsedPriority = parsePriority(patchFields.get("priority"));
            if (parsedPriority == null) {
                throw new IllegalArgumentException("Поле 'priority' не може бути null");
            }
            task.setPriority(parsedPriority);
        }

        if (patchFields.containsKey("done")) {
            Object rawDone = patchFields.get("done");
            if (!(rawDone instanceof Boolean boolDone)) {
                throw new IllegalArgumentException("Поле 'done' має бути булевим значенням (true/false)");
            }
            task.setDone(boolDone);
        }

        validator.validate(task.getTitle());
        auditLogger.log("Частково оновлено задачу #" + id + " (RFC 7386)");
        return TaskResponse.from(task);
    }

    public TaskResponse jsonPatch(Long id, List<JsonPatchOperation> operations) {
        if (operations == null || operations.isEmpty()) {
            throw new IllegalArgumentException("JSON Patch має містити щонайменше одну операцію");
        }
        Task task = findTaskOrThrow(id);

        Task working = new Task(task.getId(), task.getTitle(), task.getDueDate(), task.getPriority());
        working.setDone(task.isDone());

        for (JsonPatchOperation op : operations) {
            if (op == null || op.op() == null || op.path() == null) {
                throw new IllegalArgumentException("Кожна операція JSON Patch повинна містити 'op' та 'path'");
            }
            String action = op.op().toLowerCase(Locale.ROOT);
            String path = op.path();

            switch (action) {
                case "test" -> {
                    Object currentVal = getFieldValue(working, path);
                    Object expectedVal = normalizeExpectedForPath(path, op.value());
                    if (!Objects.equals(currentVal, expectedVal)) {
                        throw new PatchConflictException("Операція 'test' не пройшла для шляху: " + path);
                    }
                }
                case "replace", "add" -> setFieldValue(working, path, op.value(), action);
                case "remove" -> removeFieldValue(working, path);
                default -> throw new IllegalArgumentException("Непідтримувана операція JSON Patch: " + op.op());
            }
        }

        validator.validate(working.getTitle());
        if (working.getPriority() == null) {
            working.setPriority(Priority.MEDIUM);
        }

        task.setTitle(working.getTitle());
        task.setDueDate(working.getDueDate());
        task.setPriority(working.getPriority());
        task.setDone(working.isDone());

        auditLogger.log("Частково оновлено задачу #" + id + " (RFC 6902)");
        return TaskResponse.from(task);
    }

    public void delete(Long id) {
        findTaskOrThrow(id);
        taskService.delete(id);
    }

    private Task findTaskOrThrow(Long id) {
        return taskService.getAll("id").stream()
                .filter(t -> id.equals(t.getId()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Задачу не знайдено: " + id));
    }

    private Object getFieldValue(Task task, String path) {
        return switch (path) {
            case "/title" -> task.getTitle();
            case "/dueDate" -> task.getDueDate();
            case "/priority" -> task.getPriority();
            case "/done" -> task.isDone();
            default -> throw new IllegalArgumentException("Невідомий шлях поля: " + path);
        };
    }

    private Object normalizeExpectedForPath(String path, Object raw) {
        return switch (path) {
            case "/title" -> raw != null ? raw.toString() : null;
            case "/dueDate" -> parseLocalDate(raw);
            case "/priority" -> parsePriority(raw);
            case "/done" -> {
                if (raw == null) yield null;
                if (raw instanceof Boolean b) yield b;
                throw new IllegalArgumentException("Очікуване значення для /done має бути boolean");
            }
            default -> throw new IllegalArgumentException("Невідомий шлях поля: " + path);
        };
    }

    private void setFieldValue(Task task, String path, Object value, String action) {
        switch (path) {
            case "/title" -> {
                if (!(value instanceof String str)) {
                    throw new IllegalArgumentException("Поле /title має бути рядком");
                }
                validator.validate(str);
                task.setTitle(str);
            }
            case "/dueDate" -> task.setDueDate(parseLocalDate(value));
            case "/priority" -> {
                Priority p = parsePriority(value);
                if (p == null) {
                    throw new IllegalArgumentException("Поле /priority не може бути null");
                }
                task.setPriority(p);
            }
            case "/done" -> {
                if (!(value instanceof Boolean b)) {
                    throw new IllegalArgumentException("Поле /done має бути булевим значенням");
                }
                task.setDone(b);
            }
            default -> throw new IllegalArgumentException("Непідтримуваний шлях для '" + action + "': " + path);
        }
    }

    private void removeFieldValue(Task task, String path) {
        switch (path) {
            case "/dueDate" -> task.setDueDate(null);
            case "/done" -> task.setDone(false);
            default -> throw new IllegalArgumentException("Видалення (remove) підтримується лише для /dueDate та /done");
        }
    }

    private LocalDate parseLocalDate(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof LocalDate ld) {
            return ld;
        }
        if (raw instanceof String s) {
            if (s.isBlank()) {
                return null;
            }
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Некоректний формат дати (очікується YYYY-MM-DD): " + s);
            }
        }
        throw new IllegalArgumentException("Некоректне значення дати");
    }

    private Priority parsePriority(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof Priority p) {
            return p;
        }
        if (raw instanceof String s) {
            try {
                return Priority.valueOf(s.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Некоректний пріоритет (допустимі: LOW, MEDIUM, HIGH): " + s);
            }
        }
        throw new IllegalArgumentException("Некоректний тип пріоритету");
    }

    public record JsonPatchOperation(String op, String path, Object value) {
    }

    public static class PatchConflictException extends RuntimeException {
        public PatchConflictException(String message) {
            super(message);
        }
    }
}