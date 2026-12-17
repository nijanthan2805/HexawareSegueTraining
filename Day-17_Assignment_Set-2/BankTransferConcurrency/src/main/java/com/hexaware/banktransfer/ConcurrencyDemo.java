package com.hexaware.banktransfer;

import java.util.concurrent.atomic.AtomicLong;

public class ConcurrencyDemo {
    private static final int THREAD_COUNT = 10;
    private static final int INCREMENTS_PER_THREAD = 100_000;

    private long unsafeBalance;
    private long synchronizedBalance;
    private final AtomicLong atomicBalance = new AtomicLong();

    public void run() throws InterruptedException {
        Thread[] unsafeThreads = new Thread[THREAD_COUNT];
        Thread[] synchronizedThreads = new Thread[THREAD_COUNT];
        Thread[] atomicThreads = new Thread[THREAD_COUNT];

        for (int i = 0; i < THREAD_COUNT; i++) {
            unsafeThreads[i] = new Thread(() -> {
                for (int j = 0; j < INCREMENTS_PER_THREAD; j++) {
                    unsafeBalance++;
                }
            });

            synchronizedThreads[i] = new Thread(() -> {
                for (int j = 0; j < INCREMENTS_PER_THREAD; j++) {
                    addSynchronized();
                }
            });

            atomicThreads[i] = new Thread(() -> {
                for (int j = 0; j < INCREMENTS_PER_THREAD; j++) {
                    atomicBalance.incrementAndGet();
                }
            });
        }

        for (int i = 0; i < THREAD_COUNT; i++) {
            unsafeThreads[i].start();
            synchronizedThreads[i].start();
            atomicThreads[i].start();
        }

        for (int i = 0; i < THREAD_COUNT; i++) {
            unsafeThreads[i].join();
            synchronizedThreads[i].join();
            atomicThreads[i].join();
        }

        long expected = (long) THREAD_COUNT * INCREMENTS_PER_THREAD;
        System.out.println("\n--- Shared balance concurrency test ---");
        System.out.println("Expected final balance : " + expected);
        System.out.println("Without protection     : " + unsafeBalance);
        System.out.println("With synchronized      : " + synchronizedBalance);
        System.out.println("With AtomicLong        : " + atomicBalance.get());
        System.out.println("The synchronized and AtomicLong results should equal expected.");
    }

    private synchronized void addSynchronized() {
        synchronizedBalance++;
    }
}
