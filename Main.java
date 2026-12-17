package scheduler;
import java.util.*;

class Process {
    String id;
    int arrivalTime;
    int burstTime;
    int remainingTime;
    int waitingTime;
    int turnaroundTime;
    boolean completed = false;

    public Process(String id, int arrivalTime, int burstTime) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
    }

    public Process copy() {
        return new Process(this.id, this.arrivalTime, this.burstTime);
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        List<Process> processes = new ArrayList<>();

        System.out.println("=== CPU ZAMANLAMA SIMULATORU ===");
        System.out.print("Kac adet surec (process) gireceksiniz?: ");
        int n = sc.nextInt();

        for (int i = 0; i < n; i++) {
            System.out.print("P" + (i + 1) + " Varis Zamani (Arrival Time): ");
            int at = sc.nextInt();
            System.out.print("P" + (i + 1) + " Calisma Suresi (Burst Time): ");
            int bt = sc.nextInt();
            processes.add(new Process("P" + (i + 1), at, bt));
        }

        while (true) {
            System.out.println("\n--- Algoritma Secin ---");
            System.out.println("1 - FCFS (First Come First Served)");
            System.out.println("2 - SJF (Shortest Job First - Non-Preemptive)");
            System.out.println("3 - Round Robin (RR)");
            System.out.println("0 - Cikis");
            System.out.print("Seciminiz: ");
            int secim = sc.nextInt();

            if (secim == 0) {
                System.out.println("Program sonlandirildi.");
                break;
            } else if (secim == 1) {
                runFCFS(copyList(processes));
            } else if (secim == 2) {
                runSJF(copyList(processes));
            } else if (secim == 3) {
                System.out.print("Time Quantum degerini girin: ");
                int quantum = sc.nextInt();
                runRoundRobin(copyList(processes), quantum);
            } else {
                System.out.println("Gecersiz secim! Tekrar deneyin.");
            }
        }
        sc.close();
    }

    private static List<Process> copyList(List<Process> original) {
        List<Process> copy = new ArrayList<>();
        for (Process p : original) {
            copy.add(p.copy());
        }
        return copy;
    }

    public static void runFCFS(List<Process> list) {
        list.sort(Comparator.comparingInt(p -> p.arrivalTime));
        int currentTime = 0;
        StringBuilder gantt = new StringBuilder("\n[FCFS] Gantt Semasi:\n|");
        StringBuilder times = new StringBuilder("0");

        for (Process p : list) {
            if (currentTime < p.arrivalTime) {
                gantt.append(" BOS |");
                currentTime = p.arrivalTime;
                times.append(String.format("%6d", currentTime));
            }
            p.waitingTime = currentTime - p.arrivalTime;
            currentTime += p.burstTime;
            p.turnaroundTime = p.waitingTime + p.burstTime;

            gantt.append("  ").append(p.id).append("  |");
            times.append(String.format("%6d", currentTime));
        }

        printResults(list, gantt.toString(), times.toString());
    }

    public static void runSJF(List<Process> list) {
        int n = list.size();
        int completedCount = 0;
        int currentTime = 0;
        StringBuilder gantt = new StringBuilder("\n[SJF] Gantt Semasi:\n|");
        StringBuilder times = new StringBuilder("0");

        while (completedCount < n) {
            Process shortest = null;
            for (Process p : list) {
                if (!p.completed && p.arrivalTime <= currentTime) {
                    if (shortest == null || p.burstTime < shortest.burstTime) {
                        shortest = p;
                    }
                }
            }

            if (shortest == null) {
                currentTime++;
                continue;
            }

            shortest.waitingTime = currentTime - shortest.arrivalTime;
            currentTime += shortest.burstTime;
            shortest.turnaroundTime = shortest.waitingTime + shortest.burstTime;
            shortest.completed = true;
            completedCount++;

            gantt.append("  ").append(shortest.id).append("  |");
            times.append(String.format("%6d", currentTime));
        }

        printResults(list, gantt.toString(), times.toString());
    }

    public static void runRoundRobin(List<Process> list, int quantum) {
        list.sort(Comparator.comparingInt(p -> p.arrivalTime));
        Queue<Process> queue = new LinkedList<>();
        int currentTime = 0;
        int completedCount = 0;
        int n = list.size();
        boolean[] inQueue = new boolean[n];

        StringBuilder gantt = new StringBuilder("\n[Round Robin - Q=" + quantum + "] Gantt Semasi:\n|");
        StringBuilder times = new StringBuilder("0");

        for (int i = 0; i < n; i++) {
            if (list.get(i).arrivalTime <= currentTime && !inQueue[i]) {
                queue.add(list.get(i));
                inQueue[i] = true;
            }
        }

        while (completedCount < n) {
            if (queue.isEmpty()) {
                currentTime++;
                for (int i = 0; i < n; i++) {
                    if (list.get(i).arrivalTime <= currentTime && !inQueue[i]) {
                        queue.add(list.get(i));
                        inQueue[i] = true;
                    }
                }
                continue;
            }

            Process current = queue.poll();
            int execTime = Math.min(current.remainingTime, quantum);
            current.remainingTime -= execTime;
            currentTime += execTime;

            gantt.append("  ").append(current.id).append("  |");
            times.append(String.format("%6d", currentTime));

            for (int i = 0; i < n; i++) {
                if (list.get(i).arrivalTime <= currentTime && !inQueue[i]) {
                    queue.add(list.get(i));
                    inQueue[i] = true;
                }
            }

            if (current.remainingTime > 0) {
                queue.add(current);
            } else {
                current.completed = true;
                completedCount++;
                current.turnaroundTime = currentTime - current.arrivalTime;
                current.waitingTime = current.turnaroundTime - current.burstTime;
            }
        }

        printResults(list, gantt.toString(), times.toString());
    }

    public static void printResults(List<Process> list, String gantt, String times) {
        System.out.println(gantt);
        System.out.println(times);

        double totalWT = 0, totalTAT = 0;
        System.out.println("\nSurec\tVaris\tBurst\tBekleme\tDonus");
        System.out.println("-------------------------------------");
        for (Process p : list) {
            totalWT += p.waitingTime;
            totalTAT += p.turnaroundTime;
            System.out.printf("%s\t%d\t%d\t%d\t%d\n",
                    p.id, p.arrivalTime, p.burstTime, p.waitingTime, p.turnaroundTime);
        }

        System.out.printf("\nOrtalama Bekleme Suresi (Avg WT): %.2f\n", totalWT / list.size());
        System.out.printf("Ortalama Donus Suresi (Avg TAT): %.2f\n", totalTAT / list.size());
    }
}