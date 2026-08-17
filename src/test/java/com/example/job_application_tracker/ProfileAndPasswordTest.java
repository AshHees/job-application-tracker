package com.example.job_application_tracker;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProfileAndPasswordTest extends BaseApiTest {

    @Test
    void settingsProfile_returnsUsername() throws Exception {
        String token = registerAndLogin("profile-user", "pass123");

        mockMvc.perform(get("/settings/profile")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("profile-user"));
    }

    @Test
    void settingsRequiresToken_returns401() throws Exception {
        mockMvc.perform(get("/settings/profile"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changePassword_success() throws Exception {
        String token = registerAndLogin("password-user", "old-pass");

        mockMvc.perform(put("/settings/password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oldPassword\":\"old-pass\",\"newPassword\":\"new-pass\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"password-user\",\"password\":\"old-pass\"}"))
                .andExpect(status().isBadRequest());

        MvcResult result = mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"password-user\",\"password\":\"new-pass\"}"))
                .andExpect(status().isOk())
                .andReturn();
        org.junit.jupiter.api.Assertions.assertFalse(result.getResponse().getContentAsString().isBlank());
    }

    @Test
    void changePassword_wrongOldPassword_returnsBadRequest() throws Exception {
        String token = registerAndLogin("wrong-old-user", "pass123");

        mockMvc.perform(put("/settings/password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oldPassword\":\"wrong-pass\",\"newPassword\":\"new-pass\"}"))
                .andExpect(status().isBadRequest());
    }
}
