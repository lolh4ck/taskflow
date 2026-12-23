package kg.megalab.taskflow.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import kg.megalab.taskflow.dto.TaskCreateRequest;
import kg.megalab.taskflow.dto.TaskResponse;
import kg.megalab.taskflow.dto.TaskStatsResponse;
import kg.megalab.taskflow.dto.TaskUpdateRequest;
import kg.megalab.taskflow.model.TaskStatus;
import kg.megalab.taskflow.service.TaskService;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("api/v1/tasks")
@Tag(name = "Задачи", description = "Создание, поиск и изменение задач")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @Operation(summary = "Получить список задач", description = "Фильтрация по статусу и поиск по названию")
    @GetMapping
    public List<TaskResponse> findAll(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) @Size(max = 100) String search) {

        return taskService.findAll(status, search);
    }

    @Operation(summary = "Получить просроченные задачи")
    @GetMapping("/overdue")
    public List<TaskResponse> findOverdue(){
        return taskService.findOverdue();
    }

    @Operation(summary = "Получить статистику по задачам")
    @GetMapping("/stats")
    public TaskStatsResponse getStats(){
        return taskService.getStats();
    }

    @Operation(summary = "Получить задачу по ID")
    @ApiResponse(responseCode = "200", description = "Задача найдена")
    @ApiResponse(responseCode = "404", description = "Задача не найдена",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("{id}")
    public TaskResponse findById(@PathVariable @Positive Long id){
        return taskService.findById(id);
    }

    @Operation(summary = "Создать новую задачу")
    @ApiResponse(responseCode = "201", description = "Задача создана")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Нарушение бизнес-правила",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody TaskCreateRequest request){
        TaskResponse created = taskService.create(request);
        URI location = URI.create("/api/v1/tasks/" + created.id());

        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Изменить задачу")
    @ApiResponse(responseCode = "200", description = "Задача изменена")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Задача не найдена",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Нарушение бизнес-правила",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PutMapping("/{id}")
    public TaskResponse update(@PathVariable @Positive Long id, @Valid @RequestBody TaskUpdateRequest request) {
        return taskService.update(id, request);
    }

    @Operation(summary = "Удалить задачу")
    @ApiResponse(responseCode = "204", description = "Задача удалена")
    @ApiResponse(responseCode = "404", description = "Задача не найдена",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
