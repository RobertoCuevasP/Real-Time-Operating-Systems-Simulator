# Real-Time Operating Systems Simulator

Java project for INFO-F404 Real-Time Operating Systems at ULB. The simulator
evaluates periodic task sets under Earliest Deadline First (EDF), Rate
Monotonic (RM), and Deadline Monotonic (DM). For multiple cores, it partitions
the tasks and evaluates each core independently.

## Requirements

- JDK 21 with `java` and `javac` available on the command line.

## Build

Run the commands from the repository root.

**Linux or macOS**

```bash
javac --release 21 -encoding UTF-8 -d out src/*.java
```

**Windows PowerShell**

```powershell
$sources = Get-ChildItem -Path src -Filter '*.java' -File | Select-Object -ExpandProperty FullName
javac --release 21 -encoding UTF-8 -d out $sources
```

## Run

Replace `path/to/task-file.txt` with the path to the supplied task file.

```sh
java -cp out Main "path/to/task-file.txt" -a edf
```

The input contains one periodic task per line in UTF-8. Each line contains
four integers in the order `offset;wcet;deadline;period`. The deadline is
relative to the job's release. Blank lines are ignored.

| Option | Values | Default |
| --- | --- | --- |
| `-a` | `edf`, `rm`, `dm` | Required |
| `-m` | Positive number of cores | `1` |
| `-h` | `ff` (First Fit), `bf` (Best Fit), `nf` (Next Fit), `wf` (Worst Fit) | `ff` |
| `-s` | `iu` (increasing utilization), `du` (decreasing utilization) | `du` |

The options `-h` and `-s` apply when `-m` is greater than `1`.

## Exit codes

Read the exit code with `echo $?` in Bash or `$LASTEXITCODE` in PowerShell
immediately after running the program.

| Code | Meaning |
| --- | --- |
| `0` | The task set was accepted by the schedulability evaluation. |
| `1` | The selected partitioning heuristic could not assign all tasks. |
| `2` | The selected policy does not support this task set. This applies to asynchronous RM or DM with arbitrary deadlines. |
| `3` | A partition exceeded a utilization of 1 or failed response-time analysis. |
| `4` | A job missed its deadline during simulation. |

The program also returns `10` if the task file cannot be read, `20` for
invalid arguments or task data, and `30` for an unexpected execution error.
