package com.minibank.concurrency;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class CompletableFutureDemoTest {

    @Test
    void sequentialTakeSumOfDelays() {
        long start = System.currentTimeMillis();
        boolean clientOk = checkClient();
        boolean fraudOk = checkAntiFraud();
        boolean limitsOk = checkLimits();
        long elapsed = System.currentTimeMillis() - start;

        System.out.println("=== SEQUENTIAL ===");
        System.out.println("clientOk=" + clientOk + ", fraudOk=" + fraudOk + ", limitsOk=" + limitsOk);
        System.out.println("Elapsed: " + elapsed + " ms (ожидаем ~1200 ms)");

        assertTrue(clientOk && fraudOk && limitsOk);
        assertTrue(elapsed >= 1100, "Последовательно должно быть не меньше 1100 мс");
    }

    @Test
    void parallelBeFasterThanSequential() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(3);
        long start = System.currentTimeMillis();

        CompletableFuture<Boolean> clientFuture =
                CompletableFuture.supplyAsync(this::checkClient, pool);
        CompletableFuture<Boolean> fraudFuture =
                CompletableFuture.supplyAsync(this::checkAntiFraud, pool);
        CompletableFuture<Boolean> limitsFuture =
                CompletableFuture.supplyAsync(this::checkLimits, pool);

        CompletableFuture<Boolean> allOk = clientFuture
                .thenCombine(fraudFuture, Boolean::logicalAnd)
                .thenCombine(limitsFuture, Boolean::logicalAnd)
                .exceptionally(ex -> {
                    System.out.println("Ошибка валидации: " + ex.getMessage());
                    return false;
                });

        boolean result = allOk.get(5, TimeUnit.SECONDS);
        long elapsed = System.currentTimeMillis() - start;

        pool.shutdownNow();

        System.out.println("=== PARALLEL ===");
        System.out.println("result=" + result);
        System.out.println("Elapsed: " + elapsed + " ms (ожидаем ~500 ms)");

        assertTrue(result);
        assertTrue(elapsed < 1000, "Параллельно должно быть меньше 1000 мс");
    }


    private boolean checkClient() {
        sleep(500);
        return true;
    }

    private boolean checkAntiFraud() {
        sleep(400);
        return true;
    }

    private boolean checkLimits() {
        sleep(300);
        return true;
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
