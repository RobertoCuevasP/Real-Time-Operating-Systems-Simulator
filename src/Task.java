public class Task {
    private final int offset; // Oi
    private final int wcet; //Ci
    private final int relativeDeadline; // Di
    private final int period; // Ti
    private final int inputOrder; //Extra, it is used to see who arrived before in the input file and to decide tie

    public Task(int offset, int wcet, int relativeDeadline, int period, int inputOrder) {
        this.offset = offset;
        this.wcet = wcet;
        this.relativeDeadline = relativeDeadline;
        this.period = period;
        this.inputOrder = inputOrder;
    }

    public int getWcet() {
        return wcet;
    }

    public int getRelativeDeadline() {
        return relativeDeadline;
    }

    public int getPeriod() {
        return period;
    }

    public int getInputOrder() {
        return inputOrder;
    }

    public int getOffset() {
        return offset;
    }

    public Job release_job(long t) {
        if (t >= offset && (t - offset) % period == 0) {
            return new Job(this, t);
        }
        return null;
    }
}
