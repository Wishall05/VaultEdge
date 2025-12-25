package com.vaultedge.securefileapi.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CorrelationIdInterceptorTest {

    @InjectMocks
    private CorrelationIdInterceptor interceptor;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    private final String SECRET_HEADER = "X-Request-ID";
    private final String VALID_SECRET = "my-secret-value";

    @BeforeEach
    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    @DisplayName("Should generate new correlation ID if header is not present")
    void givenNoHeader_whenPreHandle_thenGeneratesId() throws Exception {
        // ARRANGE
        when(request.getHeader("X-Request-ID")).thenReturn(null);

        // ACT
        interceptor.preHandle(request, response, new Object());

        // ASSERT
        String correlationId = MDC.get("correlationId");
        assertThat(correlationId).isNotNull().isNotEmpty();
        verify(response).addHeader("X-Request-ID", correlationId);
    }

    @Test
    @DisplayName("Should use existing correlation ID if header is present")
    void givenHeaderExists_whenPreHandle_thenUsesExistingId() throws Exception {
        // ARRANGE
        String existingId = "existing-id-123";
        when(request.getHeader("X-Request-ID")).thenReturn(existingId);

        // ACT
        interceptor.preHandle(request, response, new Object());

        // ASSERT
        assertThat(MDC.get("correlationId")).isEqualTo(existingId);
        verify(response).addHeader("X-Request-ID", existingId);
    }

    @Test
    @DisplayName("Should clear MDC after request completion")
    void whenAfterCompletion_thenClearsMdc() throws Exception {
        // ARRANGE
        MDC.put("correlationId", "test-id");

        // ACT
        interceptor.afterCompletion(request, response, new Object(), null);

        // ASSERT
        assertThat(MDC.get("correlationId")).isNull();
    }

    @Test
    @DisplayName("Should be idempotent and not generate a second ID on subsequent calls")
    void givenAlreadyProcessed_whenPreHandle_thenDoesNothing() throws Exception {
        // ARRANGE
        String existingId = "first-pass-id";
        when(request.getAttribute("correlationId")).thenReturn(existingId);

        // ACT
        interceptor.preHandle(request, response, new Object());

        // ASSERT
        // Verify that no new ID was generated and no new header was added
        verify(request, never()).getHeader(anyString());
        verify(response, never()).addHeader(anyString(), anyString());
        assertThat(MDC.get("correlationId")).isNull(); // MDC should not be set on the second pass
    }
}
