package org.minisurveymonkey;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.TransientDataAccessResourceException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
class RetryDemoTests {
    @Autowired ResponseService responseService;
    @MockitoBean SurveyResponseRepository repository;

    @Test
    void retriesTwiceThenSaves() {
        SurveyResponse response = new SurveyResponse();
        TransientDataAccessResourceException blip = new TransientDataAccessResourceException("db blip");
        when(repository.save(any())).thenThrow(blip).thenThrow(blip).thenReturn(response);

        long start = System.currentTimeMillis();
        responseService.save(response);
        long took = System.currentTimeMillis() - start;

        System.out.println("RETRY 3 calls, took " + took + " ms (waits 200 + 400)");
        verify(repository, times(3)).save(any());
        assertTrue(took >= 600);
    }

    @Test
    void givesUpAfterFourCalls() {
        when(repository.save(any())).thenThrow(new TransientDataAccessResourceException("db down"));

        assertThrows(TransientDataAccessResourceException.class, () -> responseService.save(new SurveyResponse()));
        verify(repository, times(4)).save(any());
    }

    @Test
    void realErrorsAreNotRetried() {
        when(repository.save(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThrows(DataIntegrityViolationException.class, () -> responseService.save(new SurveyResponse()));
        verify(repository, times(1)).save(any());
    }
}
