package org.example;


import java.util.ArrayDeque;
import java.util.concurrent.*;

import java.util.stream.IntStream;

public class NumConverter {





    private int[] nums;
    private ArrayDeque<String> resultQueue = new ArrayDeque<>();
    String result;

    public NumConverter(int num) {
        nums = IntStream.range(1, num + 1).toArray();


    }

    public void convert() {

        for (int num: nums) {
            result = null;

            Thread A = new Thread(new Runnable() {
                @Override
                public void run() {
                    fizz(num);
                }
            }); //fizz
            Thread B = new Thread(new Runnable() {
                @Override
                public void run() {
                    buzz(num);
                }
            }); //buzz
            Thread C = new Thread(new Runnable() {
                @Override
                public void run() {
                    fizzbuzz(num);
                }
            }); //fizzbuzz
            Thread D = new Thread(new Runnable() {
                @Override
                public void run() {
                    number();
                }
            });


            A.start();
            C.start();
            B.start();

            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            if (result == null){
                resultQueue.add(Integer.toString(num));
            }
            else{
                resultQueue.add(result);
            }

            D.start();
        }
    }

    private synchronized void resultChange(String text) {
        result = text;
    }


    private void number() {
        while (!resultQueue.isEmpty()) {
            System.out.print(resultQueue.pop() + ", ");
        }
    }
    private void fizz(int num){
        if (num % 3 == 0 && num % 5 != 0) {
            resultChange("fizz");
        }
    }
    private void buzz(int num){

        if (num % 3 != 0 && num % 5 == 0) {
            resultChange("buzz");
        }
    }

    private void fizzbuzz(int num) {
        if (num % 3 == 0 && num % 5 == 0) {
            resultChange("fizzbuzz");
        }
    }
}
