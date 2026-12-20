package com.minibank.concurrency;

import com.minibank.domain.Account;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class AccountRaceConditionTest {

    @Test
    void raceConditionDepositAndWithdrawLoseUpdates() throws Exception {
        Account account = new Account("ACC-1", new BigDecimal("10000.00"));

        int threads = 50;
        int operationsPerThread = 100;
        BigDecimal delta = new BigDecimal("1.00");

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        AtomicInteger errors = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            final boolean isDeposit = (i % 2 == 0);
            pool.submit(() -> {
                try {
                    start.await();
                    for (int j = 0; j < operationsPerThread; j++) {
                        if (isDeposit) {
                            account.depositUnsafe(delta);
                        } else {
                            account.withdrawUnsafe(delta);
                        }
                    }
                } catch (Exception e) {
                    errors.incrementAndGet();
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();
        assertTrue(done.await(30, TimeUnit.SECONDS), "Потоки не завершились вовремя");
        pool.shutdownNow();

        BigDecimal expected = new BigDecimal("10000.00");
        BigDecimal actual = account.getBalance();

        System.out.println("Expected: " + expected);
        System.out.println("Actual:   " + actual);
        System.out.println("Diff:     " + expected.subtract(actual));
        System.out.println("Errors:   " + errors.get());

        assertNotEquals(0, expected.compareTo(actual),
                "Ожидалось расхождение из-за гонки, но баланс совпал: " + actual);
    }
}
