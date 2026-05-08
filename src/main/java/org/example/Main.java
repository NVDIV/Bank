package org.example;

import java.util.LinkedList;
import java.util.Queue;

class Buffer {
    private final Queue<Integer> queue = new LinkedList<>();
    private final int capacity;

    public Buffer(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void produce(int value) throws InterruptedException {
        while (queue.size() == capacity) {
            wait();
        }
        queue.add(value);
        notifyAll();
    }

    public synchronized int consume() throws InterruptedException {
        while (queue.isEmpty()) {
            wait();
        }
        int value = queue.poll();
        notifyAll();
        return value;
    }
}

class Producer extends Thread {
    private final Buffer buffer;
    private final int[] data;

    public Producer(Buffer buffer, int[] data) {
        this.buffer = buffer;
        this.data = data;
    }

    public void run() {
        try {
            for (int value : data) {
                buffer.produce(value);
            }
        } catch (InterruptedException e) {}
    }
}

class Consumer extends Thread {
    private final Buffer buffer;
    private final int size;

    public Consumer(Buffer buffer, int size) {
        this.buffer = buffer;
        this.size = size;
    }

    public void run() {
        try {
            for (int i = 0; i < size; i++) {
                int value = buffer.consume();
                System.out.println("Consumed: " + value);
            }
        } catch (InterruptedException e) {}
    }
}

public class Main {
    public static void main(String[] args) {
        int size = 1000; // змінити на 100, 1000, 5000

        int[] data = new int[size];
        for (int i = 0; i < size; i++) {
            data[i] = i;
        }

        Buffer buffer = new Buffer(10);

        Producer producer = new Producer(buffer, data);
        Consumer consumer = new Consumer(buffer, size);

        producer.start();
        consumer.start();
    }
}