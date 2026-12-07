public class Job {
    private Task origin;
    private long releaseTime;
    private long absoluteDeadline;
    private int remainingExecutionTime;

    public Job (Task origin, long releaseTime) {
        this.origin = origin;
        this.releaseTime = releaseTime;
        absoluteDeadline = releaseTime + origin.getRelativeDeadline();
        remainingExecutionTime = origin.getWcet();
    }

    public Task getTaskOrigin() {
        return origin;
    }

    public int getRemainingExecutionTime() {
        return remainingExecutionTime;
    }

    public long getReleaseTime() {
        return releaseTime;
    }

    public long getAbsoluteDeadline() {
        return absoluteDeadline;
    }

    public boolean deadline_missed(long t) {
        if (remainingExecutionTime == 0) {
            return false;
        }
        return t >= absoluteDeadline;
    }

    public void schedule(int usedTime) throws Exception {
        if (usedTime <= 0) {
            throw new Exception("The value sent is not accepted");
        } else if (usedTime > remainingExecutionTime) {
            throw new Exception("The value sent is greater than the remaining time needed");
        }
        remainingExecutionTime -= usedTime;
    }
}
