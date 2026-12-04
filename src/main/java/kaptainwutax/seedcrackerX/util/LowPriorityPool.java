package kaptainwutax.seedcrackerX.util;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread pool yang tidak mengganggu game: daemon + prioritas minimum,
 * dan jumlah thread dibatasi sesuai jumlah core CPU.
 */
public final class LowPriorityPool {
    private LowPriorityPool() {}

    /** Thread daemon berprioritas minimum. */
    public static ThreadFactory factory(String name) {
        AtomicInteger counter = new AtomicInteger();
        return runnable -> {
            Thread thread = new Thread(runnable, name + "-" + counter.incrementAndGet());
            thread.setDaemon(true);
            thread.setPriority(Thread.MIN_PRIORITY);
            return thread;
        };
    }

    public static ExecutorService fixed(String name, int threads) {
        return Executors.newFixedThreadPool(threads, factory(name));
    }

    /** Jumlah task brute force. Harus 1, 2, atau 4 (pembagi 32) supaya progress bar tetap pas. */
    public static int crackTasks() {
        int cores = Runtime.getRuntime().availableProcessors();
        return cores >= 8 ? 4 : cores >= 4 ? 2 : 1;
    }

    /** Pool untuk parallel stream, menggantikan commonPool yang memakai semua core. */
    private static final ForkJoinPool CRACK_POOL = new ForkJoinPool(
            Math.max(1, crackTasks()),
            pool -> {
                ForkJoinWorkerThread thread = ForkJoinPool.defaultForkJoinWorkerThreadFactory.newThread(pool);
                thread.setName("scx-stream-" + thread.getPoolIndex());
                thread.setDaemon(true);
                thread.setPriority(Thread.MIN_PRIORITY);
                return thread;
            },
            null,
            false
    );

    /** Jalankan kode yang memakai parallel stream di dalam pool terbatas di atas. */
    public static <T> T run(Callable<T> task) {
        try {
            return CRACK_POOL.submit(task).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e.getCause());
        }
    }
}
