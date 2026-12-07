import java.util.ArrayList;
import java.util.List;

public class Simulator {
    private final Scheduler scheduler;
    private final TaskSet taskSet;

    public Simulator(Scheduler scheduler, TaskSet taskSet) {
        this.scheduler = scheduler;
        this.taskSet = taskSet;
    }

    /**
     * Simulates one core over [0, endtime), running at most one job per time unit.
     * A job with zero execution time is complete at release.
     */
    public int simulate(long endtime) throws Exception {
        if (endtime < 0) {
            return 2; // Code to be changed in future
        }

        List<Job> activeJobs = new ArrayList<>();
        long t = 0; //Time
        boolean isDeadlineMissed = false;

        while (!isDeadlineMissed && t < endtime) {
            // Check if any deadline is missed
            for (int i = 0; !isDeadlineMissed && i < activeJobs.size(); i++) {
                isDeadlineMissed = activeJobs.get(i).deadline_missed(t);
            }

            if (!isDeadlineMissed) {
                // Release tasks
                for (Task i : taskSet.getTaskList()) {
                    Job temp = i.release_job(t);
                    if (temp != null && temp.getRemainingExecutionTime() > 0) {
                        activeJobs.add(temp);
                    }
                }

                // Assign job to CPU
                Job currentJob = scheduler.selectJob(activeJobs);
                if (currentJob != null) {
                    currentJob.schedule(1);
                    // Remove if job is completed
                    if (currentJob.getRemainingExecutionTime() == 0) {
                        activeJobs.remove(currentJob);
                    }
                }
                // Go to next iteration
                t++;
            }
        }

        // Check jobs due at endtime after the final execution slot has finished.
        for (int i = 0; !isDeadlineMissed && i < activeJobs.size(); i++) {
            isDeadlineMissed = activeJobs.get(i).deadline_missed(t);
        }

        return isDeadlineMissed ? 4 : 0;
    }
}
