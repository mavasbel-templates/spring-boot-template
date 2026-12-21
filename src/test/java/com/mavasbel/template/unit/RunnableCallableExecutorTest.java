package com.mavasbel.template.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mavasbel.template.domain.threading.RunnableCallableExecutor;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@Tag("UC-THREAD")
class RunnableCallableExecutorTest {

    private final RunnableCallableExecutor executor = new RunnableCallableExecutor();

    @Test
    void runAllKeepsOrder() throws Exception {
        List<Callable<Integer>> tasks = List.of(() -> 1, () -> 2, () -> 3);
        assertEquals(List.of(1, 2, 3), executor.runAll(tasks));
    }

    @Test
    void runAllHandlesEmptyList() throws Exception {
        assertEquals(List.of(), executor.runAll(List.of()));
    }

    @Test
    void negativeCaseFailingTaskPropagates() {
        List<Callable<Integer>> tasks = List.of(() -> {
            throw new IllegalStateException("boom");
        });
        assertThrows(ExecutionException.class, () -> executor.runAll(tasks));
    }

    @Test
    void runWaitsForRunnable() throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch returned = new CountDownLatch(1);
        AtomicBoolean ran = new AtomicBoolean(false);
        Thread runner = new Thread(() -> {
            try {
                executor.run(() -> {
                    started.countDown();
                    try {
                        release.await();
                    } catch (InterruptedException error) {
                        Thread.currentThread().interrupt();
                    }
                    ran.set(true);
                });
                returned.countDown();
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
            }
        });
        runner.start();
        assertTrue(started.await(2, TimeUnit.SECONDS));
        assertFalse(returned.await(200, TimeUnit.MILLISECONDS));
        release.countDown();
        assertTrue(returned.await(2, TimeUnit.SECONDS));
        runner.join();
        assertTrue(ran.get());
    }
}
