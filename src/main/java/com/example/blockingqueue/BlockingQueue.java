package com.example.blockingqueue;

import java.util.LinkedList;
import java.util.Objects;
import java.util.Queue;

public class BlockingQueue<T> {

    private final Queue<T> queue;
    private final int capacity;

    public BlockingQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.queue = new LinkedList<>();
        this.capacity = capacity;
    }


    public synchronized void enqueue(T element) throws InterruptedException {

        Objects.requireNonNull(element,"Element cannot be null");

        while (queue.size() == capacity) {
            wait();
        }

        queue.offer(element);
        notifyAll();
    }


    public synchronized T dequeue() throws InterruptedException {
        while (queue.isEmpty()) {
            wait();
        }

        T element = queue.poll();

        notifyAll();

        return element;
    }

    public synchronized int size() {
        return queue.size();
    }

    public int capacity() {
        return capacity;
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }

    public synchronized boolean isFull() {
        return queue.size() == capacity;
    }

    public synchronized void clear() {
        queue.clear();
        notifyAll();
    }

    public synchronized boolean offer(T element) {
        Objects.requireNonNull(element,"Element cannot be null");

        if (queue.size() == capacity) {
            return false;
        }

        queue.offer(element);
        notifyAll();
        return true;
    }

    public synchronized T poll() {
        if (queue.isEmpty()) {
            return null;
        }

        T element = queue.poll();
        notifyAll();
        return element;
    }

    @Override
    public synchronized String toString() {
        return "BlockingQueue{" +
                "size=" + queue.size() +
                ", capacity=" + capacity +
                ", elements=" + queue +
                '}';
    }
}