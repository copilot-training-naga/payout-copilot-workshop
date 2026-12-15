package com.payout.workshop.payout.webhook;

import org.junit.jupiter.api.Test;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class PayoutEventExecutorConfigurationTest {

    @Test
    void reusesEightWorkersAndQueuesAdditionalEvents() throws InterruptedException {
        ThreadPoolTaskExecutor executor = new PayoutEventExecutorConfiguration().taskExecutor();
        executor.initialize();

        CountDownLatch firstWaveStarted = new CountDownLatch(8);
        CountDownLatch allStarted = new CountDownLatch(16);
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch allFinished = new CountDownLatch(16);

        try {
            for (int i = 0; i < 16; i++) {
                executor.execute(() -> {
                    allStarted.countDown();
                    firstWaveStarted.countDown();
                    try {
                        release.await();
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                    } finally {
                        allFinished.countDown();
                    }
                });
            }

            assertThat(firstWaveStarted.await(3, TimeUnit.SECONDS)).isTrue();
            assertThat(executor.getThreadPoolExecutor().getPoolSize()).isEqualTo(8);
            assertThat(allStarted.getCount()).isEqualTo(8);

            release.countDown();
            assertThat(allFinished.await(3, TimeUnit.SECONDS)).isTrue();
            assertThat(allStarted.getCount()).isZero();
        } finally {
            release.countDown();
            executor.shutdown();
        }
    }
}
