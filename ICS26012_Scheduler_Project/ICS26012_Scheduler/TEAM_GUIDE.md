# ICS26012 Scheduler – Team Guide

## How this project works
The GUI, the data models and **all metric formulas** are already written and shared.
Each member only writes **one algorithm class**. Nobody edits anybody else's file,
so there are no merge conflicts and integration is automatic.

| Owner | File to edit | Status |
|---|---|---|
| SJF | `src/algorithms/SjfScheduler.java` | done (reference example) |
| Round Robin | `src/algorithms/RoundRobinScheduler.java` | TODO |
| LOOK | `src/algorithms/LookScheduler.java` | TODO |
| C-SCAN | `src/algorithms/CScanScheduler.java` | TODO |

All four are already registered in `app/AlgorithmRegistry.java` and appear in the menu.
Unfinished ones show a "not implemented yet" message instead of crashing.

## Folder map
- `model/`  – plain data classes (Job, GanttSlice, DiskStep, results). Don't edit.
- `core/`   – the two interfaces + `CpuMetrics` / `DiskMetrics`. Don't edit (Leader only).
- `algorithms/` – **your class lives here**.
- `ui/`     – generic CPU and Disk screens that adapt to any algorithm. Leader only.
- `app/`    – `Main`, `AlgorithmRegistry`, `AppInfo` (About screen), `SampleData`, `QuickCheck`.

## Your job in one sentence
- **CPU algorithm:** return the Gantt chart as `List<GanttSlice>` in time order from t=0, no gaps (use `GanttSlice.IDLE` for idle).
- **Disk algorithm:** return the head path `List<Integer>`: initial head first, then every position visited (include 0 / N-1 end stops and C-SCAN's jump).

`CpuMetrics` / `DiskMetrics` then compute completion, turnaround, waiting, response, utilization, throughput, total movement and average seek, and **throw a clear error if your output is impossible** (e.g. a process runs before it arrives, or a request is never served). That is also your free self-check.

## Build and run
Needs the JDK (javac + jar).
- Linux/Mac: `./build.sh`   Windows: `build.bat`
- Run the GUI: `java -jar ICS26012_Scheduler.jar`
- Test without the GUI: `java -cp out app.QuickCheck`

## Rules
1. Put your name in the header comment of your class (rubric I4).
2. Keep logic out of the UI: algorithm classes must not import `javax.swing`.
3. Follow the conventions in section 4.3 (ties: earlier arrival then lower PID; SSTF/LOOK ties etc.).
4. Commit only your own file. Use your own Git account so the history proves your contribution.
5. Private helper classes are fine, but keep them in `algorithms/` with a name prefix like `Rr...`.
6. Declare any AI/online help in Appendix D.

## Leader / Testing Lead to-do
- Fill in `AppInfo.java` (section, group no., members).
- Replace `SampleData.java` with the facilitator's practice sets (needs >= 10 processes, >= 20 requests for the final tests).
- Check the project works as a JAR on a lab PC with only the JDK/JRE.
- Put the repo link in the README inside SourceCode.zip.

## Sanity answers (textbook sample already loaded)
- SJF: Gantt P1 0-8, P2 8-12, P4 12-17, P3 17-26; avg waiting 7.75
- Disk (head 53, N=200, up; 98 183 37 122 14 124 65 67): LOOK = 299, C-SCAN = 382
