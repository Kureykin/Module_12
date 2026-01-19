package org.example;


import java.util.Objects;
import java.util.concurrent.*;

import java.util.stream.IntStream;

public class NumConverter {

    private volatile boolean isEdited;
    private int[] nums;

    private SynchronousQueue<String> resultQueue = new SynchronousQueue<>();
    private CyclicBarrier barrier = new CyclicBarrier(4);

    ScheduledExecutorService executor = Executors.newScheduledThreadPool(4);

    public NumConverter(int num) {
        nums = IntStream.range(1, num + 1).toArray();
    }

    public void convert() {

        executor.execute(this::fizz);
        executor.execute(this::buzz);
        executor.execute(this::fizzbuzz);
        executor.scheduleWithFixedDelay(this::number, 0, 1, TimeUnit.SECONDS);

        for (int num: nums) {
            isEdited = false;

            try {
                barrier.await();
                barrier.await();
                if (!isEdited) {
                    addToQueue(Integer.toString(num));
                }

            }catch (InterruptedException | BrokenBarrierException e) {
                throw new RuntimeException(e);
            }
        }
        executor.shutdownNow();
    }

    private synchronized void addToQueue(String text) throws InterruptedException {
        resultQueue.put(text);
    }


    private void number() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                System.out.print(resultQueue.take() + ", ");
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
    private void fizz() {
        for (int num: nums) {
            try {
                barrier.await();
                if (num % 3 == 0 && num % 5 != 0) {
                    addToQueue("fizz");
                    isEdited = true;
                }
                barrier.await();
            } catch (InterruptedException | BrokenBarrierException e) {
                throw new RuntimeException(e);
            }
        }
    }
    private void buzz() {
        for (int num: nums) {
            try {
                barrier.await();
                if (num % 3 != 0 && num % 5 == 0) {
                    addToQueue("buzz");
                    isEdited = true;
                }
                barrier.await();
            } catch (InterruptedException | BrokenBarrierException e) {
                throw new RuntimeException(e);
            }
        }
    }
    private void fizzbuzz() {
        for (int num: nums) {
            try {
                barrier.await();
                if (num % 3 == 0 && num % 5 == 0) {
                    addToQueue("fizzbuzz");
                    isEdited = true;
                }
                barrier.await();
            } catch (InterruptedException | BrokenBarrierException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
