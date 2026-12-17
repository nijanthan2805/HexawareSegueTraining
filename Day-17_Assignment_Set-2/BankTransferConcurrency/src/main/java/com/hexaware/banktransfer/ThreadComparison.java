package com.hexaware.banktransfer;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ThreadComparison {
    private static final int TASK_COUNT = 10_000;
    private static final int PLATFORM_POOL_SIZE = 200;

    public void run() throws InterruptedException {
        System.out.println("\n--- 10,000 simulated I/O tasks ---");

        long platformStart = System.nanoTime();
        runPlatformTasks();
        long platformMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - platformStart);

        long virtualStart = System.nanoTime();
        runVirtualTasks();
        long virtualMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - virtualStart);

        System.out.println("Platform thread pool time : " + platformMillis + " ms");
        System.out.println("Virtual thread time       : " + virtualMillis + " ms");
        System.out.println("Record heap observations using the same JVM and machine for both runs.");
        System.out.println("These timings vary by hardware, JVM load and operating system.");
    }

    private void runPlatformTasks() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(PLATFORM_POOL_SIZE);
        try {
            for (int i = 0; i < TASK_COUNT; i++) {
                executor.submit(() -> simulateIo());
            }
        } finally {
            executor.shutdown();
            if (!executor.awaitTermination(2, TimeUnit.MINUTES)) {
                executor.shutdownNow();
            }
        }
    }

    private void runVirtualTasks() throws InterruptedException {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < TASK_COUNT; i++) {
                executor.submit(() -> simulateIo());
            }
        }
    }

    private void simulateIo() {
        try {
            Thread.sleep(10); // Simulates waiting for an I/O response.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
