import java.util.*;

public class roundrobin {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int n;

        // Number of Processes
        while (true) {
            System.out.print("Enter number of processes: ");

            if (sc.hasNextInt()) {
                n = sc.nextInt();

                if (n > 0) {
                    break;
                } else {
                    System.out.println("Invalid input! Must be greater than 0.");
                }
            } else {
                System.out.println("Invalid input! Enter a whole number.");
                sc.next();
            }
        }

        int[] arrival = new int[n];
        int[] burst = new int[n];
        int[] remaining = new int[n];
        int[] completion = new int[n];
        int[] turnaround = new int[n];
        int[] waiting = new int[n];

        // Input Process Details
        for (int i = 0; i < n; i++) {

            System.out.println("\nProcess P" + (i + 1));

            while (true) {
                System.out.print("Arrival Time: ");

                if (sc.hasNextInt()) {
                    arrival[i] = sc.nextInt();

                    if (arrival[i] >= 0) break;

                    System.out.println("Invalid! Arrival time cannot be negative.");
                } else {
                    System.out.println("Invalid! Enter a whole number.");
                    sc.next();
                }
            }

            while (true) {
                System.out.print("Burst Time: ");

                if (sc.hasNextInt()) {
                    burst[i] = sc.nextInt();

                    if (burst[i] > 0) break;

                    System.out.println("Invalid! Burst time must be greater than 0.");
                } else {
                    System.out.println("Invalid! Enter a whole number.");
                    sc.next();
                }
            }

            remaining[i] = burst[i];
        }

        // Input Time Quantum
        int quantum;

        while (true) {
            System.out.print("\nEnter Time Quantum: ");

            if (sc.hasNextInt()) {
                quantum = sc.nextInt();

                if (quantum > 0) break;

                System.out.println("Invalid! Quantum must be greater than 0.");
            } else {
                System.out.println("Invalid! Enter a whole number.");
                sc.next();
            }
        }

        // Round Robin Scheduling
        Queue<Integer> readyQueue = new LinkedList<>();

        List<String> ganttProcess = new ArrayList<>();
        List<Integer> ganttTime = new ArrayList<>();
        List<String> queueHistory = new ArrayList<>();


        int time = 0;
        int completed = 0;

        ganttTime.add(0);

        // Sort processes according to arrival time
        Integer[] order = new Integer[n];

        for (int i = 0; i < n; i++) {
            order[i] = i;
        }

        Arrays.sort(order, (a, b) ->
            Integer.compare(arrival[a], arrival[b])
        );

        int next = 0;

        while (completed < n) {

            // Add arrived processes to queue
            while (next < n && arrival[order[next]] <= time) {

                int p = order[next];

                readyQueue.add(p);

                next++;
            }

            // If queue is empty, CPU is idle
            if (readyQueue.isEmpty()) {

                int nextArrival = arrival[order[next]];

                ganttProcess.add("IDLE");

                time = nextArrival;
                ganttTime.add(time);

                continue;
            }

            // Record current ready queue
            queueHistory.add(
                "Time " + time + ": " + formatQueue(readyQueue)
            );

            // Get first process in queue
            int current = readyQueue.poll();

            // Execute process
            int execute = Math.min(quantum, remaining[current]);

            ganttProcess.add("P" + (current + 1));

            time += execute;
            remaining[current] -= execute;

            ganttTime.add(time);

            // Add newly arrived processes during execution
            while (next < n && arrival[order[next]] <= time) {

                int p = order[next];

                readyQueue.add(p);

                next++;
            }

            
            if (remaining[current] == 0) {

                completion[current] = time;
                completed++;

            } else {

                
                readyQueue.add(current);
            }
        }

    
        double totalTAT = 0;
        double totalWT = 0;

        for (int i = 0; i < n; i++) {

            turnaround[i] = completion[i] - arrival[i];

            waiting[i] = turnaround[i] - burst[i];

            totalTAT += turnaround[i];
            totalWT += waiting[i];
        }

        // Display Process Table
        System.out.println("\n========== ROUND ROBIN RESULTS ==========");

        System.out.println("Process\tAT\tBT\tCT\tTAT\tWT");

        for (int i = 0; i < n; i++) {

            System.out.println(
                "P" + (i + 1) + "\t" +
                arrival[i] + "\t" +
                burst[i] + "\t" +
                completion[i] + "\t" +
                turnaround[i] + "\t" +
                waiting[i]
            );
        }

        // Average Times
        System.out.printf("\nAverage Turnaround Time: %.2f\n",
                totalTAT / n);

        System.out.printf("Average Waiting Time: %.2f\n",
                totalWT / n);

        // Display Gantt Chart
        System.out.println("\n========== GANTT CHART ==========");

        for (String p : ganttProcess) {
            System.out.print("|  " + p + "  ");
        }

        System.out.println("|");

        for (int t : ganttTime) {
            System.out.printf("%-7d", t);
        }

        System.out.println();

        
        System.out.println("\n========== READY QUEUE HISTORY ==========");

        for (String q : queueHistory) {
            System.out.println(q);
        }

        sc.close();
    }

    // Format Ready Queue
    public static String formatQueue(Queue<Integer> queue) {

        StringBuilder result = new StringBuilder("[ ");

        for (int p : queue) {
            result.append("P").append(p + 1).append(" ");
        }

        result.append("]");

        return result.toString();
    }
}
