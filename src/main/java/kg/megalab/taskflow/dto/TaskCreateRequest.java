package kg.megalab.taskflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskCreateRequest(
        @Schema(description = "Название задачи", example = "Подготовить отчёт за октябрь")
        @NotBlank(message = "Название не может быть пустым!")
        @Size(min = 3, max = 100, message = "Название должно содержать от {min} до {max} символов!")
        String title,

        @Schema(description = "Описание задачи", example = "Собрать данные и подготовить отчёт")
        @Size(max = 1000, message = "Описание не длиннее {max} символов!")
        String description,

        @Schema(description = "Срок выполнения задачи", example = "2026-12-31")
        @FutureOrPresent(message = "Дедлайн не может быть в прошлом!")
        LocalDate deadline,

        @Schema(description = "Имя исполнителя", example = "Иван")
        @Size(max = 100, message = "Имя исполнителя не длиннее {max} символов!")
        String assignee
) {}
