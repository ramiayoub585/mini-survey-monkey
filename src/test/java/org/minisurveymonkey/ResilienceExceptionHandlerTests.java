package org.minisurveymonkey;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResilienceExceptionHandlerTests {

    @Test
    void rejectedInvocationReturnsServiceUnavailable() {

        ResilienceExceptionHandler handler =
                new ResilienceExceptionHandler();

        ResponseEntity<String> response =
                handler.handleInvocationRejected(null);

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE,
                response.getStatusCode());

        assertEquals("1",
                response.getHeaders().getFirst(HttpHeaders.RETRY_AFTER));
    }
}