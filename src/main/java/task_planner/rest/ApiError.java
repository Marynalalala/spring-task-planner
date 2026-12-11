package task_planner.rest;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Стандартна структура помилки REST API")
public record ApiError(
        @Schema(description = "Час виникнення помилки")
        Instant timestamp,

        @Schema(description = "HTTP-статус код", example = "404")
        int status,

        @Schema(description = "Назва HTTP-статусу", example = "Not Found")
        String error,

        @Schema(description = "Повідомлення про помилку", example = "Задачу не знайдено: 99")
        String message,

        @Schema(description = "Шлях запиту", example = "/api/tasks/99")
        String path,

        @Schema(description = "Деталі помилок валідації або патчу")
        List<String> details
) {
}