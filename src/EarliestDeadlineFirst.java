import java.util.List;

public class EarliestDeadlineFirst implements Scheduler {
    // Fixed Job Priority
    // Selects job with the lowest absolute deadline

    @Override
    public Job selectJob(List<Job> activeJobs) {
        if (activeJobs.isEmpty()) {
            return null;
        }

        Job selectedJob = activeJobs.getFirst();
        Job candidateJob;
        for (int i = 1; i < activeJobs.size(); i++) {
            candidateJob = activeJobs.get(i);
            if (candidateJob.getAbsoluteDeadline() < selectedJob.getAbsoluteDeadline()) {
                //In case 2 jobs have the same deadline, the first one in the list will be selected
                selectedJob = candidateJob;
            }
        }
        return selectedJob;
    }
}
