package task_planner.rest;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Сторінка результатів з метаданими пагінації")
public record PageResponse<T>(
        @Schema(description = "Елементи поточної сторінки")
        List<T> items,

        @Schema(description = "Номер поточної сторінки (починаючи з 0)", example = "0")
        int page,

        @Schema(description = "Розмір сторінки", example = "10")
        int size,

        @Schema(description = "Загальна кількість елементів після фільтрації", example = "3")
        long totalElements,

        @Schema(description = "Загальна кількість сторінок", example = "1")
        int totalPages,

        @Schema(description = "Чи є наступна сторінка", example = "false")
        boolean hasNext,

        @Schema(description = "Чи є попередня сторінка", example = "false")
        boolean hasPrevious
) {
}