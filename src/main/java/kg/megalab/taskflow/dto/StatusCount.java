package kg.megalab.taskflow.dto;

import kg.megalab.taskflow.model.TaskStatus;

public record StatusCount(TaskStatus status, long count) {
}
