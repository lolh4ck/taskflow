package kg.megalab.taskflow.service;

import kg.megalab.taskflow.config.LimitsProperties;
import kg.megalab.taskflow.dto.TaskCreateRequest;
import kg.megalab.taskflow.dto.TaskResponse;
import kg.megalab.taskflow.dto.TaskStatsResponse;
import kg.megalab.taskflow.dto.TaskUpdateRequest;
import kg.megalab.taskflow.exception.BusinessRuleException;
import kg.megalab.taskflow.mapper.TaskMapper;
import kg.megalab.taskflow.model.Task;
import kg.megalab.taskflow.model.TaskStatus;
import kg.megalab.taskflow.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import kg.megalab.taskflow.exception.TaskNotFoundException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final LimitsProperties limits;

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt");
    private static final List<TaskStatus> ACTIVE = List.of(TaskStatus.NEW, TaskStatus.IN_PROGRESS);

    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper, LimitsProperties limits){
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
        this.limits = limits;
    }

    public List<TaskResponse> findAll() {
        return findAll(null, null);
    }

    public TaskResponse create(TaskCreateRequest request) {
        checkAssigneeLimit(request.assignee(), null);
        Task task = taskMapper.toEntity(request);

        task.setStatus(TaskStatus.NEW);
        task.setCreatedAt(LocalDateTime.now());

        Task saved = taskRepository.save(task);
        log.info("Создана задача id={}, исполнитель={}", saved.getId(), saved.getAssignee());
        return taskMapper.toResponse(saved);
    }

    public TaskResponse findById(Long id) {
        Task task = getTaskOrThrow(id);
        return taskMapper.toResponse(task);
    }

    private Task getTaskOrThrow(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public TaskResponse update(Long id, TaskUpdateRequest request) {
        Task task = getTaskOrThrow(id);

        if(task.getStatus().isFinal()){
            throw new BusinessRuleException("Задачу в статусе " + task.getStatus() + " нельзя изменить!");
        }

        if(!task.getStatus().canTransitionTo(request.status())){
            throw new BusinessRuleException("Недопустимый переход статуса: " + task.getStatus() + " -> " + request.status());
        }
        checkAssigneeLimit(request.assignee(), id);

        TaskStatus oldStatus = task.getStatus();

        taskMapper.updateEntity(task, request);
        Task saved = taskRepository.save(task);

        log.info("Изменена задача id={}, исполнитель={}", saved.getId(), saved.getAssignee());

        if (oldStatus != saved.getStatus()) {
            log.info("Задача id={}: {} → {}", saved.getId(), oldStatus, saved.getStatus());
        }
        return taskMapper.toResponse(saved);
    }

    public void delete(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
        log.info("Удалена задача id = {}", id);
    }

    public List<TaskResponse> findAll(TaskStatus status, String search) {
        log.debug("Фильтры: status={}, search={}", status, search);
        boolean hasSearch = search != null && !search.isBlank();

        List<Task> tasks;

        if(status != null && hasSearch) {
            tasks = taskRepository.findByStatusAndTitleContainingIgnoreCase(status, search, NEWEST_FIRST);
        }else if(status != null){
            tasks = taskRepository.findByStatus(status, NEWEST_FIRST);
        } else if (hasSearch) {
            tasks = taskRepository.findByTitleContainingIgnoreCase(search, NEWEST_FIRST);
        }else{
            tasks = taskRepository.findAll(NEWEST_FIRST);
        }

        return tasks.stream().map(taskMapper::toResponse).toList();
    }

    public List<TaskResponse> findOverdue(){
        return taskRepository.findByDeadlineBeforeAndStatusInOrderByDeadlineAsc(LocalDate.now(), ACTIVE).stream().map(taskMapper::toResponse).toList();
    }

    public TaskStatsResponse getStats(){
        Map<TaskStatus, Long> byStatus = new EnumMap<>(TaskStatus.class);

        for(TaskStatus status : TaskStatus.values()){
            byStatus.put(status, 0L);
        }

        taskRepository.countByStatusGrouped().forEach(sc -> byStatus.put(sc.status(), sc.count()));

        long total = taskRepository.count();
        long overdue = taskRepository.countByDeadlineBeforeAndStatusIn(LocalDate.now(), ACTIVE);

        return new TaskStatsResponse(total, byStatus, overdue);
    }

    private void checkAssigneeLimit(String assignee, Long excludeTaskId){
        if(assignee == null || assignee.isBlank()){
            return;
        }

        long active = excludeTaskId == null
                ? taskRepository.countByAssigneeAndStatusIn(assignee, ACTIVE)
                : taskRepository.countByAssigneeAndStatusInAndIdNot(
                assignee, ACTIVE, excludeTaskId);

        if(active >= limits.maxActiveTasksPerAssignee()){
            throw new BusinessRuleException("У исполнителя " + assignee + " уже " + active + " активных задач - это максимум!");
        }
    }
}
