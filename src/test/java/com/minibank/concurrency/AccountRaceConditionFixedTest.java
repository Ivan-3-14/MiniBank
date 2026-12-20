package com.minibank.concurrency;

import com.minibank.domain.Account;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class AccountRaceConditionFixedTest {

    @Test
    void synchronized_depositAndWithdraw_shouldAlwaysBeCorrect() throws Exception {
        Account account = new Account("ACC-1", new BigDecimal("10000.00"));

        runConcurrent(account, true);

        BigDecimal expected = new BigDecimal("10000.00");
        BigDecimal actual = account.getBalance();
        System.out.println("Synchronized -> Expected: " + expected + ", Actual: " + actual);

        assertEquals(0, expected.compareTo(actual),
                "Synchronized: баланс должен совпадать");
    }

    @Test
    void atomicReference_depositAndWithdraw_shouldAlwaysBeCorrect() throws Exception {
        Account account = new Account("ACC-2", new BigDecimal("10000.00"));
        account.initAtomicBalance(new BigDecimal("10000.00"));

        runConcurrent(account, false);
        BigDecimal expected = new BigDecimal("10000.00");
        BigDecimal actual = account.getAtomicBalance();
        System.out.println("AtomicReference -> Expected: " + expected + ", Actual: " + actual);

        assertEquals(0, expected.compareTo(actual),
                "AtomicReference: баланс должен совпадать");
    }

    private void runConcurrent(Account account, boolean useSynchronized) throws Exception {
        int threads = 50;
        int operationsPerThread = 100;
        BigDecimal delta = new BigDecimal("1.00");

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            final boolean isDeposit = (i % 2 == 0);
            pool.submit(() -> {
                try {
                    start.await();
                    for (int j = 0; j < operationsPerThread; j++) {
                        if (useSynchronized) {
                            if (isDeposit) account.depositSafe(delta);
                            else account.withdrawSafe(delta);
                        } else {
                            if (isDeposit) account.depositAtomic(delta);
                            else account.withdrawAtomic(delta);
                        }
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();
        assertTrue(done.await(30, TimeUnit.SECONDS), "Потоки не завершились вовремя");
        pool.shutdownNow();
    }
}
