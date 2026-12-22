package com.devpilot.common.system;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.devpilot.common.system.dto.SystemInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SystemController.class)
class SystemControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    SystemService systemService;

    @Test
    void returnsInfoInEnvelope() throws Exception {
        when(systemService.info()).thenReturn(new SystemInfo("devpilot-backend", "21"));
        mockMvc.perform(get("/api/v1/system/info").header("X-Request-Id", "test-1"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Request-Id", "test-1"))
                .andExpect(jsonPath("$.data.javaVersion").value("21"))
                .andExpect(jsonPath("$.requestId").value("test-1"));
    }

    @Test
    void rejectsBlankMessage() throws Exception {
        mockMvc.perform(post("/api/v1/system/echo")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"message\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.error.fields.message").value("message is required"));
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/system/echo")
                        .contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("BAD_REQUEST"));
    }

    @Test
    void hidesInternalErrorDetails() throws Exception {
        when(systemService.info()).thenThrow(new IllegalStateException("secret detail"));
        mockMvc.perform(get("/api/v1/system/info"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error.message").value("An unexpected error occurred"));
    }
}
