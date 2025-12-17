package com.example.complextask;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;


public class ComplexTaskExecutor {
    private final int numberOfTasks;
    private final AtomicInteger executionCounter = new AtomicInteger(0);
    private volatile int totalResult = 0;

    public ComplexTaskExecutor(int numberOfTasks) {
        if (numberOfTasks <= 0) {
            throw new IllegalArgumentException("Number of tasks must be positive");
        }
        this.numberOfTasks = numberOfTasks;
    }


    public void executeTasks(int numberOfTasksToExecute) {
        if (numberOfTasksToExecute <= 0) {
            throw new IllegalArgumentException("Number of tasks must be positive");
        }

        ExecutorService executorService = Executors.newFixedThreadPool(numberOfTasksToExecute);

        CyclicBarrier barrier = new CyclicBarrier(numberOfTasksToExecute,
                () -> combineResults(numberOfTasksToExecute));

        List<ComplexTask> tasks = new ArrayList<>();

        try {
            for (int i = 0; i < numberOfTasksToExecute; i++) {
                ComplexTask task = new ComplexTask(barrier);
                tasks.add(task);

                executorService.submit(() -> {
                    try {
                        task.execute();
                    } catch (Exception e) {
                        System.err.println(e.getMessage());
                    }
                });
            }

            executorService.shutdown();

            if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                System.err.println("Timeout exceeded");
                executorService.shutdownNow();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println(e.getMessage());
            executorService.shutdownNow();
        }

         printTasksDetails(tasks);

    }


    private void combineResults(int numberOfTasks) {

        int completedExecutions = executionCounter.incrementAndGet();

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

    }


    private void printTasksDetails(List<ComplexTask> tasks) {
        System.out.println("\nДетали выполнения задач:");
        int successfulTasks = 0;
        int totalResult = 0;

        for (ComplexTask task : tasks) {
            System.out.println("  " + task);
            if (task.isExecuted()) {
                successfulTasks++;
                totalResult += task.getResult();
            }
        }

        System.out.println("\nУспешно выполнено: " + successfulTasks + "/" + tasks.size() +
                " задач. Сумма результатов: " + totalResult);
    }


    public int getTotalExecutedTasks() {
        return executionCounter.get() * numberOfTasks;
    }

    public void reset() {
        executionCounter.set(0);
        totalResult = 0;
    }
}