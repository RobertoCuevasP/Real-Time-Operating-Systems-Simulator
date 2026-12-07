public class Task {
    private int offset; // Oi
    private int wcet; //Ci
    private int relativeDeadline; // Di
    private int period; // Ti
    private int inputOrder; //Extra, se usa saber quién llegó antes en el archivo y decidir el desempate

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
