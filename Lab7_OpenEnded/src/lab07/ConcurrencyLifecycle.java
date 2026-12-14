package lab07;
public class ConcurrencyLifecycle{
    static class CalculationThread extends Thread {
        private volatile boolean running = true;
        private long totalSum = 0;
        public CalculationThread(String name) {
            super(name);
        }
        public void requestStop() {
            running = false;
        }
        public long getTotalSum() {
            return totalSum;
        }
        public void run() {
            System.out.println("[" + getName() + "] Started (RUNNABLE/RUNNING).");
            for (int i = 1; i <= 5; i++) {
                if (!running) {
                    System.out.println("[" + getName() + "] Stop requested. Exiting cleanly.");
                    return;
                }
                totalSum += i * 100L;
                System.out.println("[" + getName() + "] Step " + i + " -> Partial sum: " + totalSum);
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    System.out.println("[" + getName() + "] Interrupted during sleep.");
                    Thread.currentThread().interrupt();
                    return;
}}
            System.out.println("[" + getName() + "] Completed calculations.");
}}
    static class LoggingThread extends Thread {
        private final CalculationThread calcThread;
        public LoggingThread(String name, CalculationThread calcThread) {
            super(name);
            this.calcThread = calcThread;
        }
        public void run() {
            System.out.println("[" + getName() + "] Started logging final result: " + calcThread.getTotalSum());
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("[" + getName() + "] Audit log written successfully.");
        }}
    public static void main(String[] args) {
        CalculationThread calcThread = new CalculationThread("Calc-Thread");
        LoggingThread logThread = new LoggingThread("Log-Thread", calcThread);
        calcThread.start();
        try {         
            calcThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        logThread.start();
        try {
            logThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("[Main] All lifecycle tasks finished.");
}}