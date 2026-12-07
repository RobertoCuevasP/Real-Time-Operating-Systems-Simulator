import java.util.List;

public class FeasibilityIntervals {
    private TaskSet taskSet;
    private FixedTaskPriorityScheduler scheduler;

    public FeasibilityIntervals(TaskSet taskSet, FixedTaskPriorityScheduler scheduler) {
        this.scheduler = scheduler;
        this.taskSet = taskSet;

    }

    public long calculateAsynchronousFtpHorizon() {
        List<Task> sortedTasks = scheduler.orderTask(taskSet.getTaskList());
        if (sortedTasks.isEmpty()) {
            return 0;
        }

        long instantS = sortedTasks.getFirst().getOffset();
        for (int i = 1; i < sortedTasks.size(); i++) {
            long offset = sortedTasks.get(i).getOffset();
            if (offset < instantS) {
                long k = (instantS - offset) / sortedTasks.get(i).getPeriod();
                if ((instantS - offset) % sortedTasks.get(i).getPeriod() > 0) {
                    k++;
                }
                instantS = offset + k * sortedTasks.get(i).getPeriod();
            } else {
                instantS = offset;
            }
        }

        long hyperPeriod = taskSet.calculateHyperPeriod();
        return Math.addExact(instantS, hyperPeriod);
    }
}
