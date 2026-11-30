
package org.minisurveymonkey;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.resilience.InvocationRejectedException;
import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.resilience.annotation.ConcurrencyLimit.ThrottlePolicy.REJECT;

@SpringBootTest(properties = "app.results.max-concurrent=2")
@Import(ConcurrencyLimitDemoTests.RejectConfig.class)
class ConcurrencyLimitDemoTests {

    private static final int REQUESTS = 5;
    private static final int DELAY_MS = 300;

    @Autowired
    private ResultsService resultsService;

    @Autowired
    private RejectResultsService rejectResultsService;

    @MockitoBean
    private SurveyResponseRepository repository;

    @Test
    void blockPolicyLimitsConcurrency() throws Exception {
        runConcurrencyTest(false);
    }

    @Test
    void rejectPolicyRejectsExcessRequests() throws Exception {
        runConcurrencyTest(true);
    }

    private void runConcurrencyTest(boolean reject) throws Exception {

        String policy = reject ? "REJECT" : "BLOCK";

        AtomicInteger active = new AtomicInteger();
        AtomicInteger maxConcurrent = new AtomicInteger();
        AtomicInteger completed = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        CountDownLatch ready = new CountDownLatch(REQUESTS);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch rejectionLatch = new CountDownLatch(3);

        Survey survey = mock(Survey.class);
        when(survey.getQuestions()).thenReturn(List.of());

        // Simulate an expensive database query
        when(repository.findBySurvey(any(Survey.class)))
                .thenAnswer(invocation -> {

                    int current = active.incrementAndGet();

                    maxConcurrent.accumulateAndGet(
                            current, Math::max);

                    try {
                        System.out.printf(
                                "LIMIT %s: %s entered, active=%d%n",
                                policy,
                                Thread.currentThread().getName(),
                                current);

                        Thread.sleep(DELAY_MS);

                        // Keep accepted REJECT requests active until
                        // the other three requests have been rejected.
                        if (reject) {
                            assertTrue(
                                    rejectionLatch.await(
                                            5, TimeUnit.SECONDS),
                                    "Expected three rejected requests");
                        }

                        return List.<SurveyResponse>of();

                    } finally {
                        active.decrementAndGet();
                    }
                });

        ExecutorService executor =
                Executors.newFixedThreadPool(REQUESTS);

        List<Future<?>> futures = new ArrayList<>();

        try {
            // Create five concurrent requests
            for (int i = 0; i < REQUESTS; i++) {

                final int requestId = i + 1;

                futures.add(executor.submit(() -> {

                    ready.countDown();

                    assertTrue(start.await(
                            5, TimeUnit.SECONDS));

                    try {
                        if (reject) {
                            rejectResultsService.compile(survey);
                        } else {
                            resultsService.compile(survey);
                        }

                        completed.incrementAndGet();

                        System.out.printf(
                                "LIMIT %s: request %d completed%n",
                                policy, requestId);

                    } catch (InvocationRejectedException e) {

                        rejected.incrementAndGet();

                        System.out.printf(
                                "LIMIT %s: request %d rejected%n",
                                policy, requestId);

                        rejectionLatch.countDown();
                    }

                    return null;
                }));
            }

            // Wait until all five threads are ready
            assertTrue(ready.await(5, TimeUnit.SECONDS));

            // Release all five threads simultaneously
            start.countDown();

            // Wait for every request to finish
            for (Future<?> future : futures) {
                future.get(10, TimeUnit.SECONDS);
            }

        } finally {
            executor.shutdownNow();
        }

        // Print summary for presentation recording
        System.out.printf(
                "LIMIT %s: maxConcurrent=%d, completed=%d, rejected=%d%n",
                policy,
                maxConcurrent.get(),
                completed.get(),
                rejected.get());

        // Verify concurrency limit
        assertEquals(2, maxConcurrent.get());
        assertEquals(0, active.get());

        if (reject) {
            assertEquals(2, completed.get());
            assertEquals(3, rejected.get());

            verify(repository, times(2))
                    .findBySurvey(survey);
        } else {
            assertEquals(5, completed.get());
            assertEquals(0, rejected.get());

            verify(repository, times(5))
                    .findBySurvey(survey);
        }
    }

    // Test-only configuration
    @TestConfiguration
    static class RejectConfig {

        @Bean
        RejectResultsService rejectResultsService(
                SurveyResponseRepository repository) {

            return new RejectResultsService(repository);
        }
    }

    // Test-only service demonstrating the REJECT policy
    static class RejectResultsService {

        private final ResultsService delegate;

        RejectResultsService(
                SurveyResponseRepository repository) {

            this.delegate = new ResultsService(repository);
        }

        @ConcurrencyLimit(limit = 2, policy = REJECT)
        public List<QuestionResult> compile(Survey survey) {

            return delegate.compile(survey);
        }
    }
}
