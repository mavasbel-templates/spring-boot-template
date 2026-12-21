package com.mavasbel.template.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mavasbel.template.domain.threading.RunnableCallableExecutor;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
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
        AtomicBoolean ran = new AtomicBoolean(false);
        executor.run(() -> ran.set(true));
        assertTrue(ran.get());
    }
}
