package kg.megalab.taskflow.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@Tag(name = "Система", description = "Проверка доступности API")

public class PingController {

    @Operation(summary = "Проверить доступность API")
    @GetMapping("/api/ping")
    public Map<String, Object> ping(){
        return Map.of(
                "status", "UP",
                "time", Instant.now().toString()
        );
    }
}
