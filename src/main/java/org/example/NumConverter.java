package org.example;


import java.util.ArrayDeque;
import java.util.Objects;
import java.util.concurrent.*;

import java.util.stream.IntStream;

public class NumConverter {

    private volatile String result;
    private int[] nums;


    private SynchronousQueue<String> resultQueue = new SynchronousQueue<>();
    private CyclicBarrier barrier = new CyclicBarrier(4);

    ExecutorService executor = Executors.newFixedThreadPool(4);

    public NumConverter(int num) {
        nums = IntStream.range(1, num + 1).toArray();
    }

    public void convert() {

        for (int num: nums) {
            result = null;

            Future<?> A = executor.submit(new Runnable() {
                @Override
                public void run() {
                    fizz(num);
                }
            }); //fizz
            Future<?> B = executor.submit(new Runnable() {
                @Override
                public void run() {
                    buzz(num);
                }
            }); //buzz
            Future<?> C = executor.submit(new Runnable() {
                @Override
                public void run() {
                    fizzbuzz(num);
                }
            }); //fizzbuzz
            Future<?> D = executor.submit(new Runnable() {
                @Override
                public void run() {
                    number();
                }
            });

            try {
                barrier.await();
                resultQueue.put(Objects.requireNonNullElseGet(result, () -> Integer.toString(num)));

                D.get();
            }catch (InterruptedException | BrokenBarrierException | ExecutionException e) {
                throw new RuntimeException(e);
            }
        }

        executor.shutdown();
    }

    private synchronized void resultChange(String text) {
        result = text;
    }


    private void number() {
        try {
            System.out.print(resultQueue.take() + ", ");
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
    private void fizz(int num) {
        if (num % 3 == 0 && num % 5 != 0) {
            resultChange("fizz");
        }
        try {
            barrier.await();
        }catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
    }
    private void buzz(int num) {

        if (num % 3 != 0 && num % 5 == 0) {
            resultChange("buzz");
        }
        try {
            barrier.await();
        }catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
    }
    private void fizzbuzz(int num) {
        if (num % 3 == 0 && num % 5 == 0) {
            resultChange("fizzbuzz");
        }
        try {
            barrier.await();
        }catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
    }
}
