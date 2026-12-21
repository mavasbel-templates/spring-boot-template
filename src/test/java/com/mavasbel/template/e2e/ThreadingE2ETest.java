package com.mavasbel.template.e2e;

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

@Tag("e2e")
@Tag("UC-THREAD")
class ThreadingE2ETest {

    private final RunnableCallableExecutor executor = new RunnableCallableExecutor();

    @Test
    void runsCallablesInOrderAndRunnable() throws Exception {
        List<Callable<Integer>> tasks = List.of(() -> 1, () -> 2, () -> 3);
        assertEquals(List.of(1, 2, 3), executor.runAll(tasks));
        AtomicBoolean ran = new AtomicBoolean(false);
        executor.run(() -> ran.set(true));
        assertTrue(ran.get());
    }

    @Test
    void negativeCaseEmptyListAndFailingTask() throws Exception {
        assertEquals(List.of(), executor.runAll(List.of()));
        assertThrows(
                ExecutionException.class,
                () -> executor.runAll(List.of(() -> {
                    throw new IllegalStateException("boom");
                })));
    }
}
