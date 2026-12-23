package kg.megalab.taskflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kg.megalab.taskflow.model.TaskStatus;
import kg.megalab.taskflow.validation.AssigneeRequiredForDone;

import java.time.LocalDate;

@AssigneeRequiredForDone
public record TaskUpdateRequest(
        @Schema(description = "Название задачи", example = "Подготовить отчёт за октябрь")
        @NotBlank(message = "Название не может быть пустым!")
        @Size(min = 3, max = 100, message = "Название должно содержать от {min} до {max} символов!")
        String title,

        @Schema(description = "Описание задачи", example = "Собрать данные и подготовить отчёт")
        @Size(max = 1000, message = "Описание не длиннее {max} символов!")
        String description,

        @Schema(description = "Статус задачи", example = "IN_PROGRESS")
        @NotNull(message = "Статус обязателен!")
        TaskStatus status,

        @Schema(description = "Срок выполнения задачи", example = "2026-12-31")
        LocalDate deadline,

        @Schema(description = "Имя исполнителя", example = "Иван")
        @Size(max = 100, message = "Имя исполнителя не длиннее {max} символов!")
        String assignee
) {
}
