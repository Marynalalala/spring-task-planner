package task_planner.rest;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import task_planner.model.Priority;

import java.time.LocalDate;

@Schema(description = "Дані для створення нової задачі")
public record TaskCreateRequest(
        @Schema(description = "Назва задачі", example = "Здати 4 лабораторну роботу", maxLength = 100)
        @NotBlank(message = "Назва задачі не може бути порожньою")
        @Size(max = 100, message = "Назва задачі занадто довга (максимум 100 символів)")
        String title,

        @Schema(description = "Дата виконання (ISO YYYY-MM-DD)", example = "2026-12-20", nullable = true)
        LocalDate dueDate,

        @Schema(description = "Пріоритет задачі", example = "HIGH", defaultValue = "MEDIUM")
        Priority priority
) {
}