package task_planner.rest;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import task_planner.model.Priority;

import java.time.LocalDate;

@Schema(description = "Дані для повного оновлення задачі (PUT)")
public record TaskUpdateRequest(
        @Schema(description = "Назва задачі", example = "Оновлена назва задачі", maxLength = 100)
        @NotBlank(message = "Назва задачі не може бути порожньою")
        @Size(max = 100, message = "Назва задачі занадто довга (максимум 100 символів)")
        String title,

        @Schema(description = "Дата виконання (ISO YYYY-MM-DD)", example = "2026-12-25", nullable = true)
        LocalDate dueDate,

        @Schema(description = "Пріоритет задачі", example = "MEDIUM")
        @NotNull(message = "Пріоритет не може бути порожнім")
        Priority priority,

        @Schema(description = "Чи виконана задача", example = "false")
        boolean done
) {
}