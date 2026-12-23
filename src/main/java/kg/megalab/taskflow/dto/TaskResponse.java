package kg.megalab.taskflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import kg.megalab.taskflow.model.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
        @Schema(description = "Уникальный идентификатор задачи", example = "1")
        Long id,

        @Schema(description = "Название задачи", example = "Подготовить отчёт за октябрь")
        String title,

        @Schema(description = "Описание задачи", example = "Собрать данные и подготовить отчёт")
        String description,

        @Schema(description = "Статус задачи", example = "NEW")
        TaskStatus status,

        @Schema(description = "Дата и время создания задачи", example = "2026-12-19T12:00:00")
        LocalDateTime createdAt,

        @Schema(description = "Срок выполнения задачи", example = "2026-12-31")
        LocalDate deadline,

        @Schema(description = "Имя исполнителя", example = "Иван")
        String assignee) {
}
