import java.util.List;

public interface FixedTaskPriorityScheduler extends Scheduler{
    List<Task> orderTask(List<Task> taskList);
}
