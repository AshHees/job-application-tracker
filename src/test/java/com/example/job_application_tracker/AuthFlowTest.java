package com.example.job_application_tracker;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthFlowTest extends BaseApiTest {

    @Test
    void registerAndLogin_returnsToken() throws Exception {
        String token = registerAndLogin("alice", "pass123");
        org.junit.jupiter.api.Assertions.assertFalse(token.isBlank());
    }

    @Test
    void duplicateRegister_returnsBadRequest() throws Exception {
        registerAndLogin("bob", "pass123");

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"bob\",\"password\":\"pass123\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void wrongPassword_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"carol\",\"password\":\"right-pass\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"carol\",\"password\":\"wrong-pass\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void applicationsWithoutToken_returns401() throws Exception {
        mockMvc.perform(get("/applications"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void applicationsWithInvalidToken_returns401() throws Exception {
        mockMvc.perform(get("/applications")
                        .header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void applicationsWithValidToken_returnsEmptyList() throws Exception {
        String token = registerAndLogin("dave", "pass123");

        mockMvc.perform(get("/applications")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"list\":[],\"total\":0}"));
    }
}
