package task_planner.service;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class AuditLogger {

    private final List<String> entries = new CopyOnWriteArrayList<>();

    public void log(String message) {
        entries.add(message);
    }

    public List<String> getEntries() {
        return entries;
    }
}