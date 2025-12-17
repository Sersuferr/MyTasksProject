package com.example.complextask;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;


public class ComplexTask {
    private static final AtomicInteger taskCounter = new AtomicInteger(0);
    private final int taskId;
    private final CyclicBarrier barrier;
    private int result;
    private volatile boolean executed = false;

    public ComplexTask(CyclicBarrier barrier) {
        this.taskId = taskCounter.incrementAndGet();
        this.barrier = barrier;
        this.result = 0;
    }


    public void execute() {

        try {
            int computationTime = ThreadLocalRandom.current().nextInt(1, 3000);
            Thread.sleep(computationTime);
            this.result = taskId * computationTime;
            this.executed = true;
            barrier.await();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println(e.getMessage());;
        } catch (BrokenBarrierException e) {
            System.err.println(e.getMessage());
        }
    }


    public int getResult() {
        return result;
    }

    public boolean isExecuted() {
        return executed;
    }

    public int getTaskId() {
        return taskId;
    }

    @Override
    public String toString() {
        return "ComplexTask{id=" + taskId +
                ", result=" + result +
                ", executed=" + executed + "}";
    }
}
