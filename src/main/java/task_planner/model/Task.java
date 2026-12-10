package task_planner.model;
import java.time.LocalDate;

public class Task {

    private Long id;
    private String title;
    private LocalDate dueDate;
    private Priority priority;
    private boolean done;

    public Task() {
    }

    public Task(Long id, String title, LocalDate dueDate, Priority priority) {
        this.id = id;
        this.title = title;
        this.dueDate = dueDate;
        this.priority = priority;
        this.done = false;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }
}
