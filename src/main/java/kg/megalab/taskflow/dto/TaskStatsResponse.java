package kg.megalab.taskflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import kg.megalab.taskflow.model.TaskStatus;

import java.util.Map;

public record TaskStatsResponse(
        @Schema(description = "Общее количество задач", example = "5")
        long total,

        @Schema(description = "Количество задач по каждому статусу",
                example = "{\"NEW\": 3, \"IN_PROGRESS\": 1, \"DONE\": 1, \"CANCELLED\": 0}")
        Map<TaskStatus, Long> byStatus,

        @Schema(description = "Количество просроченных задач", example = "1")
        long overdue){
}
