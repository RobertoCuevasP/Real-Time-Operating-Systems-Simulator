import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DeadlineMonotonic implements FixedTaskPriorityScheduler {
    private static final Comparator<Task> PRIORITY_ORDER = Comparator.comparingInt(Task::getRelativeDeadline).thenComparingInt(Task::getInputOrder);

    /**
     * Fixed Task Priority
     * Selects the job with the lowest relative deadline Di.
     * Tiebreakers: input order and release time
     */
    @Override
    public Job selectJob(List<Job> activeJobs) {
        if (activeJobs.isEmpty()) {
            return null;
        }

        Job selectedJob = activeJobs.getFirst();
        for (int i = 1; i < activeJobs.size(); i++) {
            Job candidateJob = activeJobs.get(i);
            int comparison = PRIORITY_ORDER.compare(candidateJob.getTaskOrigin(), selectedJob.getTaskOrigin());

            if (comparison < 0 || (comparison == 0 && candidateJob.getReleaseTime() < selectedJob.getReleaseTime())) {
                selectedJob = candidateJob;
            }
        }

        return selectedJob;
    }

    @Override
    public List<Task> orderTask(List<Task> taskList) {
        List<Task> sortedList =  List.copyOf(taskList);
        return mergeSort(sortedList);
    }

    private List<Task> mergeSort(List<Task> list) {
        if (list.size() <= 1) {
            return list;
        }

        int mid = list.size() / 2;
        List<Task> left = mergeSort(new ArrayList<>(list.subList(0, mid)));
        List<Task> right = mergeSort(new ArrayList<>(list.subList(mid, list.size())));

        return merge(left, right);
    }

    private List<Task> merge(List<Task> left, List<Task> right) {
        List<Task> merged = new ArrayList<>(left.size() + right.size());
        int i = 0;
        int j = 0;
        while (i < left.size() && j < right.size()) {
            if (PRIORITY_ORDER.compare(left.get(i), right.get(j)) <= 0) {
                merged.add(left.get(i++));
            } else {
                merged.add(right.get(j++));
            }
        }

        while (i < left.size()) {
            merged.add(left.get(i++));
        }
        while (j < right.size()) {
            merged.add(right.get(j++));
        }
        return merged;
    }
}
