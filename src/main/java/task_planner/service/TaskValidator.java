package task_planner.service;

import org.springframework.stereotype.Component;

@Component
public class TaskValidator {

    public void validate(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Назва задачі не може бути порожньою");
        }
        if (title.length() > 100) {
            throw new IllegalArgumentException("Назва задачі занадто довга (максимум 100 символів)");
        }
    }
}