package com.vaultedge.securefileapi.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RapidApiSecretInterceptorTest {

    @InjectMocks
    private RapidApiSecretInterceptor interceptor;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    private final String SECRET_HEADER = "X-RapidAPI-Proxy-Secret";
    private final String VALID_SECRET = "my-secret-value";

    @BeforeEach
    void setUp() {
        // Manually inject the @Value property since we are not loading the Spring context
        ReflectionTestUtils.setField(interceptor, "configuredSecret", VALID_SECRET);
    }

    @Test
    @DisplayName("Should allow request when secret header matches")
    void givenValidSecret_whenPreHandle_thenReturnsTrue() throws Exception {
        // ARRANGE
        when(request.getMethod()).thenReturn("POST");
        when(request.getHeader(SECRET_HEADER)).thenReturn(VALID_SECRET);

        // ACT
        boolean result = interceptor.preHandle(request, response, new Object());

        // ASSERT
        assertTrue(result);
        verify(response, never()).setStatus(anyInt());
    }

    @Test
    @DisplayName("Should deny request when secret header is invalid")
    void givenInvalidSecret_whenPreHandle_thenReturnsFalseAndSetsForbidden() throws Exception {
        // ARRANGE
        when(request.getMethod()).thenReturn("POST");
        when(request.getHeader(SECRET_HEADER)).thenReturn("wrong-secret");
        when(response.getWriter()).thenReturn(new PrintWriter(new StringWriter()));

        // ACT
        boolean result = interceptor.preHandle(request, response, new Object());

        // ASSERT
        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
    }

    @Test
    @DisplayName("Should deny request when secret header is missing")
    void givenMissingSecret_whenPreHandle_thenReturnsFalseAndSetsForbidden() throws Exception {
        // ARRANGE
        when(request.getMethod()).thenReturn("POST");
        when(request.getHeader(SECRET_HEADER)).thenReturn(null);
        when(response.getWriter()).thenReturn(new PrintWriter(new StringWriter()));

        // ACT
        boolean result = interceptor.preHandle(request, response, new Object());

        // ASSERT
        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
    }

    @Test
    @DisplayName("Should allow OPTIONS requests without secret")
    void givenOptionsRequest_whenPreHandle_thenReturnsTrue() throws Exception {
        // ARRANGE
        when(request.getMethod()).thenReturn("OPTIONS");

        // ACT
        boolean result = interceptor.preHandle(request, response, new Object());

        // ASSERT
        assertTrue(result);
        verify(request, never()).getHeader(anyString());
    }
}
