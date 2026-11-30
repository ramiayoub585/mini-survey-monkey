package org.minisurveymonkey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResponseService {
    private static final Logger log = LoggerFactory.getLogger(ResponseService.class);
    private final SurveyResponseRepository repository;
    public ResponseService(SurveyResponseRepository repository) {
        this.repository = repository;
    }
    @Retryable(
            includes = TransientDataAccessException.class,
            maxRetriesString = "${app.retry.max-retries:3}",
            delayString = "${app.retry.delay:200ms}",
            multiplierString = "${app.retry.multiplier:2}",
            maxDelayString = "${app.retry.max-delay:60s}")
    @Transactional
    public SurveyResponse save(SurveyResponse response) {
        log.info("Saving survey response");
        return repository.save(response);
    }
}