package task_planner.rest;

import io.swagger.v3.oas.annotations.media.Schema;
import task_planner.model.Priority;
import task_planner.model.Task;

import java.time.LocalDate;

@Schema(description = "Представлення задачі у відповіді REST API")
public record TaskResponse(
        @Schema(description = "Ідентифікатор задачі", example = "1")
        Long id,

        @Schema(description = "Назва задачі", example = "Підготувати лабораторну з Spring")
        String title,

        @Schema(description = "Дата виконання", example = "2026-12-13", nullable = true)
        LocalDate dueDate,

        @Schema(description = "Пріоритет задачі", example = "HIGH")
        Priority priority,

        @Schema(description = "Статус виконання", example = "false")
        boolean done
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDueDate(),
                task.getPriority(),
                task.isDone()
        );
    }
}