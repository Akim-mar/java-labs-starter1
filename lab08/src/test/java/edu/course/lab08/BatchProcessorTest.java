package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    private final BatchProcessor<double[], PartStatistics> processor = new BatchProcessor<>();

    private List<double[]> parts() {
        List<double[]> parts = new ArrayList<>();
        parts.add(new double[]{1, 2, 3});
        parts.add(new double[]{10, 20});
        parts.add(new double[]{5});
        return parts;
    }

    @Test
    void sequentialEmptyInput() {
        assertTrue(processor.processSequentially(new ArrayList<>(), PartStatistics::calculate).isEmpty());
    }

    @Test
    void sequentialSeveralSuccesses() {
        List<TaskResult<PartStatistics>> results = processor.processSequentially(parts(), PartStatistics::calculate);

        assertEquals(3, results.size());
        assertTrue(results.get(0).isSuccess());
        assertEquals(6.0, results.get(0).value().getSum(), 1e-9);
        assertEquals(15.0, results.get(1).value().getAverage(), 1e-9);
        assertEquals(5.0, results.get(2).value().getSum(), 1e-9);
    }

    @Test
    void sequentialOneFailureKeepsOthers() {
        List<double[]> parts = parts();
        parts.add(1, new double[0]);

        List<TaskResult<PartStatistics>> results = processor.processSequentially(parts, PartStatistics::calculate);

        assertEquals(4, results.size());
        assertTrue(results.get(0).isSuccess());
        assertFalse(results.get(1).isSuccess());
        assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
        assertTrue(results.get(2).isSuccess());
        assertTrue(results.get(3).isSuccess());
    }

    @Test
    void concurrentEmptyInput() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processConcurrently(new ArrayList<>(), PartStatistics::calculate, executor).isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentSeveralSuccesses() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<PartStatistics>> results =
                    processor.processConcurrently(parts(), PartStatistics::calculate, executor);

            assertEquals(3, results.size());
            for (int i = 0; i < results.size(); i++) {
                assertTrue(results.get(i).isSuccess());
                assertEquals(i, results.get(i).index());
            }
            assertEquals(6.0, results.get(0).value().getSum(), 1e-9);
            assertEquals(15.0, results.get(1).value().getAverage(), 1e-9);
            assertEquals(5.0, results.get(2).value().getSum(), 1e-9);
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentKeepsOrderWhenTasksFinishInDifferentOrder() throws InterruptedException {
        BatchProcessor<Integer, Integer> numbers = new BatchProcessor<>();
        CountDownLatch lastFinished = new CountDownLatch(1);
        TaskFunction<Integer, Integer> function = input -> {
            if (input == 0) {
                lastFinished.await(5, TimeUnit.SECONDS);
            }
            if (input == 2) {
                lastFinished.countDown();
            }
            return input * 10;
        };
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<Integer>> results = numbers.processConcurrently(List.of(0, 1, 2), function, executor);

            assertEquals(0, results.get(0).value());
            assertEquals(10, results.get(1).value());
            assertEquals(20, results.get(2).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentOneFailureKeepsOthers() throws InterruptedException {
        List<double[]> parts = parts();
        parts.add(1, new double[]{1, Double.NaN});
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<PartStatistics>> results =
                    processor.processConcurrently(parts, PartStatistics::calculate, executor);

            assertEquals(4, results.size());
            assertTrue(results.get(0).isSuccess());
            assertFalse(results.get(1).isSuccess());
            assertEquals(1, results.get(1).index());
            assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
            assertTrue(results.get(2).isSuccess());
            assertTrue(results.get(3).isSuccess());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void inputIsNotChanged() throws InterruptedException {
        List<double[]> parts = parts();
        List<double[]> copy = new ArrayList<>(parts);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processSequentially(parts, PartStatistics::calculate);
            processor.processConcurrently(parts, PartStatistics::calculate, executor);
        } finally {
            executor.shutdown();
        }

        assertEquals(copy, parts);
        assertEquals(3, parts.get(0).length);
        assertEquals(1.0, parts.get(0)[0], 1e-9);
    }

    @Test
    void processorDoesNotShutDownExecutorCallerDoes() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(parts(), PartStatistics::calculate, executor);
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
        }

        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        assertTrue(executor.isShutdown());
    }
}
