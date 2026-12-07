import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        try {
            Options options = parseArguments(args);
            List<Task> tasks = readTasks(options.inputFile());
            int response = getResponse(tasks, options);
            System.exit(response);
        } catch (IOException ex) {
            System.err.println("Could not read the task file: " + ex.getMessage());
            System.exit(10); // New code: File not possible to be read
        } catch (IllegalArgumentException ex) {
            System.err.println(ex.getMessage());
            System.err.println("Usage: java Main <task_file> -a edf|rm|dm [-m <cores>] [-h ff|bf|nf|wf] [-s du|iu]");
            System.exit(20); //New code: Input invalid
        } catch (Exception e) {
            System.err.println(e.getMessage());
            System.exit(30);
        }
    }

    private static boolean hasUnsupportedCombination(TaskSet taskSet, String algorithm) {
        return (algorithm.equals("dm") || algorithm.equals("rm"))
                && !taskSet.isSynchronous()
                && taskSet.getDeadlineType() == Deadline.Arbitrary;
    }

    /**
     * Selects the scheduling policy and evaluates one task set per core.
     * For multiple cores, tasks are assigned to cores before evaluation.
     */
    private static int getResponse(List<Task> tasks, Options options) throws Exception {
        String algorithm = options.algorithm;
        Scheduler scheduler = switch (algorithm) {
            case "rm" -> new RateMonotonic();
            case "dm" -> new DeadlineMonotonic();
            case "edf" -> new EarliestDeadlineFirst();
            default -> throw new IllegalArgumentException("Unknown algorithm: " + algorithm);
        };

        if (options.cores == 1) {
            return evaluatePartitions(List.of(new TaskSet(tasks)), scheduler, algorithm);
        } else {
            Partitioner partitioner = new Partitioner(tasks, options.cores, options.sortOrder, options.heuristic);
            List<TaskSet> partitions;
            try {
                partitions = partitioner.partition();
            } catch (PartitioningException ex) {
                return 1;
            }
            return evaluatePartitions(partitions, scheduler, algorithm);
        }
    }

    /**
     * Checks whether each partition is supported and applies the analytical
     * tests before simulating partitions that still need to be evaluated.
     */
    private static int evaluatePartitions(List<TaskSet> partitions, Scheduler scheduler, String algorithm) throws Exception {
        if (partitions.stream().anyMatch(taskSet -> hasUnsupportedCombination(taskSet, algorithm))) {
            System.err.println("Unsupported combination: RM or DM with asynchronous task sets and arbitrary deadlines.");
            return 2;
        }

        //A single core cannot have utilization above 1
        if (partitions.stream().anyMatch(taskSet -> taskSet.calculateUtilization() > 1)) {
            return 3;
        }

        List<TaskSet> pendingSimulation = new ArrayList<>();
        for (TaskSet taskSet : partitions) {
            // An empty taskset or a taskset with no execution we accept
            if (taskSet.getTaskList().stream().allMatch(task -> task.getWcet() == 0)) {
                continue;
            }

            // For EDF with implicit deadlines, the utilization check above is sufficient.
            if (algorithm.equals("edf") && taskSet.getDeadlineType() == Deadline.Implicit) {
                continue;
            }

            // A taskset with either RM or DM (synchronous FTP) and constrained deadlines can be analyzed without simulation
            if (scheduler instanceof FixedTaskPriorityScheduler ftpScheduler && taskSet.isSynchronous() && taskSet.getDeadlineType() != Deadline.Arbitrary) {
                ResponseTimeAnalysis analysis = new ResponseTimeAnalysis(taskSet, ftpScheduler);
                if (!analysis.meetAllDeadlines()) {
                    return 3;
                }
                continue;
            }

            // Remaining cases to simulate
            pendingSimulation.add(taskSet);
        }

        for (TaskSet taskSet : pendingSimulation) {
            int result = simulateSingleCore(taskSet, scheduler, algorithm);
            if (result != 0) {
                return result;
            }
        }

        return 0;
    }

    /**
     * Chooses the simulation horizon for the scheduling policy and task set.
     * Synchronous sets use the end of the first busy period. Asynchronous EDF
     * uses Omax + 2P, and asynchronous RM/DM uses Sn + P when all Di <= Ti.
     */
    private static int simulateSingleCore(TaskSet taskSet, Scheduler scheduler, String algorithm) throws Exception {
        long endtime;
        Simulator simulator = new Simulator(scheduler, taskSet);
        if (taskSet.isSynchronous()) {
            // We calculate first idle point (EDF: L and FTP with arbitrary deadlines (already checked in function above) uses lambda_n)
            endtime = taskSet.calculateFirstIdlePoint();
        } else if (algorithm.equals("edf")) {
            // Asynchronous taskset in EDF uses Omax + 2P when U <= 1
            long hyperPeriod = taskSet.calculateHyperPeriod();
            endtime = Math.addExact(taskSet.calculateMaximumOffset(), Math.multiplyExact(2L, hyperPeriod));
        } else {
            // Asynchronous taskset in RM or DM with constrained deadline uses Sn + P
            FixedTaskPriorityScheduler ftpScheduler = (FixedTaskPriorityScheduler) scheduler;
            FeasibilityIntervals intervals = new FeasibilityIntervals(taskSet, ftpScheduler);
            endtime = intervals.calculateAsynchronousFtpHorizon();
        }

        return simulator.simulate(endtime);
    }

    private record Options(Path inputFile, String algorithm, int cores, String heuristic, String sortOrder) {}

    private static Options parseArguments(String[] args) {
        if (args.length < 3 || args.length % 2 != 1) {
            throw new IllegalArgumentException("Provide a task file and a value for each option.");
        }

        Path inputFile = Path.of(args[0]);
        String algorithm = null;
        int cores = 1;
        String heuristic = "ff";
        String sortOrder = "du";
        Set<String> seenOptions = new HashSet<>();

        for (int i = 1; i < args.length; i += 2) {
            String option = args[i];
            String value = args[i + 1];

            if (!seenOptions.add(option)) {
                throw new IllegalArgumentException("Repeated option: " + option);
            }

            switch (option) {
                case "-a" -> algorithm = requireChoice(option, value, new String[] { "edf", "rm", "dm" });
                case "-m" -> {
                    cores = parseInteger(value);
                    if (cores <= 0) {
                        throw new IllegalArgumentException("Number of cores must be positive.");
                    }
                }
                case "-h" -> heuristic = requireChoice(option, value, new String[] { "ff", "bf", "nf", "wf" });
                case "-s" -> sortOrder = requireChoice(option, value, new String[] { "du", "iu" });
                default -> throw new IllegalArgumentException("Unknown option: " + option);
            }
        }

        if (algorithm == null) {
            throw new IllegalArgumentException("The -a option is required.");
        }

        return new Options(inputFile, algorithm, cores, heuristic, sortOrder);
    }

    private static List<Task> readTasks(Path inputFile) throws IOException {
        List<Task> tasks = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(inputFile, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split(";", -1);

                if (fields.length != 4) {
                    throw new IllegalArgumentException("Line " + lineNumber + ": expected offset;wcet;deadline;period.");
                }

                int offset = parseInteger(fields[0].strip());
                int wcet = parseInteger(fields[1].strip());
                int deadline = parseInteger(fields[2].strip());
                int period = parseInteger(fields[3].strip());

                if (offset < 0 || wcet < 0 || deadline <= 0 || period <= 0) {
                    throw new IllegalArgumentException("Line" + lineNumber + ": offset and WCET must be non-negative, and deadline and period must be positive.");
                }

                tasks.add(new Task(offset, wcet, deadline, period, lineNumber));
            }
        }

        return tasks;
    }

    private static String requireChoice(String option, String value, String[] allowed) {
        boolean found = Arrays.stream(allowed).anyMatch(value::equalsIgnoreCase);
        if (!found) {
            throw new IllegalArgumentException("Invalid value for " + option + ": " + value + ". Expected " + String.join("|", allowed) + ".");
        }
        return value.toLowerCase(Locale.ROOT);
    }

    private static int parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(value + " must be an integer");
        }
    }
}

