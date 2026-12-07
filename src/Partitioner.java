import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Partitioner {

    private final List<Task> tasks;
    private final int cores;
    private final String sortOrder;
    private final String heuristic;

    public Partitioner(List<Task> tasks, int cores, String sortOrder, String heuristic) {
        this.cores = cores;
        this.sortOrder = sortOrder;
        this.heuristic = heuristic;
        this.tasks = sortTasksByUtilization(tasks);
    }

    /**
     * Assigns tasks in utilization order, subject to a capacity of 1 per core.
     * For Next Fit case it starts each search at the last core used.
     */
    public List<TaskSet> partition() throws PartitioningException{
        List<List<Task>> partitionedTasks = new ArrayList<>(cores);
        for(int i = 0; i < cores; i++) {
            partitionedTasks.add(new ArrayList<>());
        }
        double[] cpuTotalUtilization = new double[cores];
        boolean nextFit = heuristic.equals("nf");
        int currentCore = 0;
        for (Task task : tasks) {
            double utilization = (double) task.getWcet() / task.getPeriod();
            int startCore = nextFit ? currentCore : 0;
            int selectedCore = searchAvailableCpu(startCore, utilization, cpuTotalUtilization);

            if (selectedCore == -1) {
                throw new PartitioningException();
            }
            cpuTotalUtilization[selectedCore] += utilization;
            partitionedTasks.get(selectedCore).add(task);

            if (nextFit) {
                currentCore = selectedCore;
            }
        }

        List<TaskSet> taskSetList = new ArrayList<>();
        for (int i = 0; i < cores; i++) {
            taskSetList.add(new TaskSet(partitionedTasks.get(i)));
        }
        return taskSetList;
    }

    private int searchAvailableCpu(int startCore, double utilization, double[] cpuTotalUtilization) {
        int selectedCore = -1;

        for (int i = startCore; i < cpuTotalUtilization.length; i++) {
            double load = cpuTotalUtilization[i];
            if (load + utilization > 1) {
                continue;
            }

            if (heuristic.equals("ff") || heuristic.equals("nf")) {
                return i;
            }

            if (selectedCore == -1
                    || (heuristic.equals("bf") && load > cpuTotalUtilization[selectedCore])
                    || (heuristic.equals("wf") && load < cpuTotalUtilization[selectedCore])) {
                selectedCore = i;
            }
        }

        return selectedCore;
    }


    public List<Task> sortTasksByUtilization(List<Task> tasks) {
        List<Task> sortedList = List.copyOf(tasks);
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
        Comparator<Task> byUtilization = Comparator.comparingDouble((Task task) -> (double) task.getWcet() / task.getPeriod()); //iu order
        if (sortOrder.equals("du")) {
            byUtilization = byUtilization.reversed();
        }
        Comparator<Task> order = byUtilization.thenComparingInt(Task::getInputOrder);

        while (i < left.size() && j < right.size()) {
            if (order.compare(left.get(i), right.get(j)) <= 0) {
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
