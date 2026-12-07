import java.util.List;

public class FeasibilityIntervals {
    private final TaskSet taskSet;
    private final FixedTaskPriorityScheduler scheduler;

    public FeasibilityIntervals(TaskSet taskSet, FixedTaskPriorityScheduler scheduler) {
        this.scheduler = scheduler;
        this.taskSet = taskSet;

    }

    /**
     * Builds Sn in priority order, starting at the highest-priority task's offset.
     * For each next task, take its first release at or after the previous instant.
     * The simulation horizon is Sn plus one hyper period.
     */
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
