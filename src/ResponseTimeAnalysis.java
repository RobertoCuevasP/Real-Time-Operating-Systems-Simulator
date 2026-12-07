import java.util.List;

public class ResponseTimeAnalysis {
    public TaskSet taskSet;
    public FixedTaskPriorityScheduler scheduler;

    public ResponseTimeAnalysis(TaskSet taskSet, FixedTaskPriorityScheduler scheduler) {
        this.scheduler = scheduler;
        this.taskSet = taskSet;
    }

    /**
     * Checks synchronous fixed-priority tasks with deadlines no greater than
     * their periods. Each iteration adds interference from higher-priority
     * tasks and stops if the response-time estimate exceeds the deadline.
     */
    public boolean meetAllDeadlines() {
        List<Task> sortedTasks = scheduler.orderTask(taskSet.getTaskList());
        boolean deadlinesNotMissed = true;
        for (int i = 0; deadlinesNotMissed && i < sortedTasks.size(); i++) {
            //Calculate wk (first iteration)
            long wk = sortedTasks.get(i).getWcet();
            boolean found = false;
            long wkNext;
            while(deadlinesNotMissed && !found) {
                wkNext = sortedTasks.get(i).getWcet();
                for (int j = 0; j < i; j++) {
                    long temp = wk / sortedTasks.get(j).getPeriod();
                    if (wk % sortedTasks.get(j).getPeriod() > 0) {
                        temp++;
                    }
                    wkNext += temp * sortedTasks.get(j).getWcet();
                }
                found = wk == wkNext;
                wk = wkNext;
                deadlinesNotMissed = wkNext <= sortedTasks.get(i).getRelativeDeadline();
            }
        }
        return deadlinesNotMissed;
    }
}
