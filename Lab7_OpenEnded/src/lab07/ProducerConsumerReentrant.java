package lab07;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
public class ProducerConsumerReentrant{
    static class ActivityLogger {
        private final PrintWriter writer;
        public ActivityLogger(String filePath) throws IOException {
            this.writer = new PrintWriter(new FileWriter(filePath, true), true);
        }
        public synchronized void log(String event) {
            String line = "[LOG] " + event;
            System.out.println(line);
            writer.println(line);
        }
        public void close() {
            writer.close();
}}
    static class BoundedBuffer {
        private final Queue<Integer> queue = new LinkedList<Integer>();
        private final int capacity;
        private final ReentrantLock lock = new ReentrantLock();
        private final Condition notFull = lock.newCondition();
        private final Condition notEmpty = lock.newCondition();
        private final ActivityLogger logger;
        public BoundedBuffer(int capacity, ActivityLogger logger) {
            this.capacity = capacity;
            this.logger = logger;
        }
        public void produce(int item) throws InterruptedException {
            lock.lock();
            try {
                while (queue.size() == capacity) {
                    logger.log("Producer waiting - buffer full (size=" + queue.size() + ")");
                    notFull.await();
                }
                queue.add(item);
                logger.log("Produced item #" + item + " (buffer size=" + queue.size() + ")");
                notEmpty.signalAll();
                logger.log("Notified waiting consumers");
            } finally {
                lock.unlock();
}}
        public int consume() throws InterruptedException {
            lock.lock();
            try {
                while (queue.isEmpty()) {
                    logger.log("Consumer waiting - buffer empty");
                    notEmpty.await();
                }
                int item = queue.remove();
                logger.log("Consumed item #" + item + " (remaining=" + queue.size() + ")");
                notFull.signalAll();
                logger.log("Notified waiting producers");
                return item;
            } finally {
                lock.unlock();
}}}
    public static void main(String[] args) {
        ActivityLogger logger = null;
        try {
            logger = new ActivityLogger("lab07_thread_activity.log");
            final ActivityLogger finalLogger = logger;
            final BoundedBuffer buffer = new BoundedBuffer(3, finalLogger);
            Thread producer = new Thread(new Runnable() {
                public void run() {
                    finalLogger.log("Producer thread START");
                    try {
                        for (int i = 1; i <= 6; i++) {
                            buffer.produce(i);
                            Thread.sleep(150);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        finalLogger.log("Producer thread STOP");
}}}, "Producer-1");
            Thread consumer = new Thread(new Runnable() {
                public void run() {
                    finalLogger.log("Consumer thread START");
                    try {
                        for (int i = 1; i <= 6; i++) {
                            buffer.consume();
                            Thread.sleep(250);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        finalLogger.log("Consumer thread STOP");
}}}, "Consumer-1");
            producer.start();
            consumer.start();
            producer.join();
            consumer.join();
            finalLogger.log("Main thread STOP - all producer/consumer work complete");
        } catch (IOException e) {
            System.out.println("Failed to initialize log file: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (logger != null) {
                logger.close();
}}}}