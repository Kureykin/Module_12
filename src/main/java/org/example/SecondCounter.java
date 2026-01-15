package org.example;


import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import static java.util.concurrent.TimeUnit.SECONDS;

public class SecondCounter {

    private final ScheduledExecutorService threadPool = Executors.newScheduledThreadPool(2);

    final Runnable counter = new Runnable() {
        @Override
        public void run() {
            System.out.println(System.currentTimeMillis() / 1000);
        }
    };
    final Runnable fiveSecMessage = new Runnable() {
        @Override
        public void run() {
            System.out.println("Минуло 5 секунд");
        }
    };

    ScheduledFuture<?> oneSecCounter = threadPool.scheduleAtFixedRate(counter, 1, 1, SECONDS);
    ScheduledFuture<?> fiveSecCounter = threadPool.scheduleAtFixedRate(fiveSecMessage, 5, 5, SECONDS);
}
