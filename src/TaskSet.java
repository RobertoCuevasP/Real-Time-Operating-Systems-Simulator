import java.util.List;

public class TaskSet {
    private final List<Task> taskList;
    private final Deadline deadlineType;
    private final boolean isSynchronous;
    public TaskSet(List<Task> taskList) {
        this.taskList = List.copyOf(taskList);
        this.deadlineType = classifyDeadlines();
        this.isSynchronous = classifyOffset();
    }

    private Deadline classifyDeadlines() {
        Deadline deadlineType = Deadline.Implicit;
        for(int i = 0; deadlineType != Deadline.Arbitrary && i < taskList.size(); i++) {
            if (taskList.get(i).getRelativeDeadline() < taskList.get(i).getPeriod()) {
                deadlineType = Deadline.Constrained;
            } else if (taskList.get(i).getRelativeDeadline() > taskList.get(i).getPeriod()) {
                deadlineType = Deadline.Arbitrary;
            }
        }
        return deadlineType;
    }

    private boolean classifyOffset() {
        boolean isSynchronous = true;
        for(int i = 0; isSynchronous && i < taskList.size(); i++) {
            isSynchronous = taskList.get(i).getOffset() == 0;
        }
        return isSynchronous;
    }

    public List<Task> getTaskList() {
        return taskList;
    }

    public Deadline getDeadlineType() {
        return deadlineType;
    }

    public boolean isSynchronous() {
        return isSynchronous;
    }

    public double calculateUtilization() {
        // In this method we will calculate U = sum of Ci/Ti
        double totalUtilization = 0;
        for(Task i : taskList) {
            double ui = (double) i.getWcet() / i.getPeriod();
            totalUtilization += ui;
        }
        return totalUtilization;
    }

    public long calculateFirstIdlePoint() {
        //For synchronous taskset
        long w0 = 0;
        for(Task i : taskList) {
            w0 += i.getWcet();
        }
        long wk = w0;
        long wkNext;
        boolean found = false;
        while (!found) {
            wkNext = 0;
            for(Task i : taskList) {
                long quotient = wk / i.getPeriod();
                if (wk % i.getPeriod() > 0) {
                    quotient++;
                }
                wkNext += quotient * i.getWcet();
            }
            found = wk == wkNext;
            wk = wkNext;
        }
        return wk;
    }

    public int calculateMaximumOffset() {
        //For asynchronous taskset
        int maxOffset = 0;
        for (Task i : taskList) {
            maxOffset = Math.max(i.getOffset(), maxOffset);
        }
        return maxOffset;
    }

    public long calculateHyperPeriod() {
        //P = mcm(T1, T2, ... Tn)
        //mcm(P, Ti) = P / mcd(P, Ti) * Ti
        long p = 1;
        for (Task i : taskList) {
            //Throws and exception is calculus is bigger than long
            p = Math.multiplyExact(p / calculateMcd(p, i.getPeriod()),  i.getPeriod());
        }
        return p;
    }

    private long calculateMcd(long a, long b) {
        while (b != 0) {
            long temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

}
