import java.util.List;

public interface Scheduler {
    Job selectJob(List<Job> activeJobs);
}
