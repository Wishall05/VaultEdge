package com.vaultedge.securefileapi.config;

import com.vaultedge.securefileapi.controller.HealthController;
import com.vaultedge.securefileapi.security.CorrelationIdInterceptor;
import com.vaultedge.securefileapi.security.RapidApiSecretInterceptor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = HealthController.class)
@Import(WebConfig.class)
public class CorsConfigTest {

    @Autowired
    private MockMvc mockMvc;

    // Mock the interceptors as they are not needed for this test
    @MockBean
    private RapidApiSecretInterceptor rapidApiSecretInterceptor;
    @MockBean
    private CorrelationIdInterceptor correlationIdInterceptor;

    @Test
    @DisplayName("Should return correct CORS headers for trusted origin")
    void shouldReturnCorsHeadersForTrustedOrigin() throws Exception {
        mockMvc.perform(options("/health")
                        .header("Origin", "https://rapidapi.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://rapidapi.com"))
                .andExpect(header().string("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS"));
    }

    @Test
    @DisplayName("Should not return CORS headers for untrusted origin")
    void shouldNotReturnCorsHeadersForUntrustedOrigin() throws Exception {
        mockMvc.perform(options("/health")
                        .header("Origin", "https://evil.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
