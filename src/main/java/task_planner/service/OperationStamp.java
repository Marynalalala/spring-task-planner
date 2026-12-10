package task_planner.service;
import java.time.LocalDateTime;
import java.util.UUID;

public class OperationStamp {

    private final String id = UUID.randomUUID().toString().substring(0, 8);
    private final LocalDateTime createdAt = LocalDateTime.now();

    public String getId() { return id; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}