package com.example.job_application_tracker;

import com.example.job_application_tracker.dto.StatusCount;
import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ApplicationApiTest extends BaseApiTest {

    @Test
    void createAndGetApplication() throws Exception {
        String token = registerAndLogin("user1", "pass123");
        long id = createApplication(token, "ByteDance", "Java Backend Intern", "INTERVIEW",
                "2026-08-01", "2026-08-12T10:00:00");

        mockMvc.perform(get("/applications/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.companyName").value("ByteDance"))
                .andExpect(jsonPath("$.position").value("Java Backend Intern"))
                .andExpect(jsonPath("$.status").value("INTERVIEW"));
    }

    @Test
    void listSupportsStatusFilterSearchAndPagination() throws Exception {
        String token = registerAndLogin("user2", "pass123");
        createApplication(token, "ByteDance", "Java Backend Intern", "INTERVIEW", "2026-08-01", null);
        createApplication(token, "Tencent", "Java Backend Intern", "INTERVIEW", "2026-08-02", null);
        createApplication(token, "Alibaba", "Frontend Intern", "TEST", "2026-08-03", null);
        createApplication(token, "ByteDance", "Frontend Intern", "TEST", "2026-08-04", null);
        createApplication(token, "Meituan", "Data Analyst", "REJECTED", "2026-08-05", null);

        mockMvc.perform(get("/applications")
                        .header("Authorization", "Bearer " + token)
                        .param("status", "INTERVIEW")
                        .param("keyword", "ByteDance")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.list[0].companyName").value("ByteDance"))
                .andExpect(jsonPath("$.list[0].status").value("INTERVIEW"));

        mockMvc.perform(get("/applications")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(5))
                .andExpect(jsonPath("$.list.length()").value(2));

        mockMvc.perform(get("/applications")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "3")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(5))
                .andExpect(jsonPath("$.list.length()").value(1));
    }

    @Test
    void updateApplication() throws Exception {
        String token = registerAndLogin("user3", "pass123");
        long id = createApplication(token, "ByteDance", "Java Backend Intern", "SCREENING",
                "2026-08-01", null);

        mockMvc.perform(put("/applications/{id}", id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Tencent\",\"position\":\"Java Backend Intern\","
                                + "\"location\":\"Shanghai\",\"status\":\"OFFER\","
                                + "\"appliedAt\":\"2026-08-02\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/applications/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Tencent"))
                .andExpect(jsonPath("$.status").value("OFFER"));
    }

    @Test
    void deleteApplication() throws Exception {
        String token = registerAndLogin("user4", "pass123");
        long id = createApplication(token, "ByteDance", "Java Backend Intern", "SCREENING",
                "2026-08-01", null);

        mockMvc.perform(delete("/applications/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/applications/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void statsCountsByStatus() throws Exception {
        String token = registerAndLogin("user5", "pass123");
        createApplication(token, "ByteDance", "Java Backend Intern", "INTERVIEW", "2026-08-01", null);
        createApplication(token, "Tencent", "Java Backend Intern", "INTERVIEW", "2026-08-02", null);
        createApplication(token, "Alibaba", "Frontend Intern", "TEST", "2026-08-03", null);

        MvcResult result = mockMvc.perform(get("/applications/stats")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        List<StatusCount> stats = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                new TypeReference<List<StatusCount>>() {
                });
        Map<String, Long> countByStatus = stats.stream()
                .collect(Collectors.toMap(StatusCount::getStatus, StatusCount::getCount));

        assertEquals(2L, countByStatus.get("INTERVIEW"));
        assertEquals(1L, countByStatus.get("TEST"));
    }

    @Test
    void upcomingReturnsOnlyFutureInterviews() throws Exception {
        String token = registerAndLogin("user6", "pass123");
        String futureTime = LocalDateTime.now()
                .plusHours(2)
                .truncatedTo(ChronoUnit.MINUTES)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String pastTime = LocalDateTime.now()
                .minusDays(1)
                .truncatedTo(ChronoUnit.MINUTES)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        createApplication(token, "FutureCompany", "Java Backend Intern", "INTERVIEW",
                "2026-08-01", futureTime);
        createApplication(token, "PastCompany", "Java Backend Intern", "INTERVIEW",
                "2026-08-01", pastTime);

        mockMvc.perform(get("/applications/upcoming")
                        .header("Authorization", "Bearer " + token)
                        .param("days", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].companyName").value("FutureCompany"));
    }

    @Test
    void otherUserCannotAccessRecord() throws Exception {
        String tokenA = registerAndLogin("userA", "pass123");
        long id = createApplication(tokenA, "ByteDance", "Java Backend Intern", "INTERVIEW",
                "2026-08-01", null);

        String tokenB = registerAndLogin("userB", "pass123");
        mockMvc.perform(get("/applications/{id}", id)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/applications")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0));
    }

    private long createApplication(String token, String company, String position, String status,
                                   String appliedAt, String nextInterviewTime) throws Exception {
        String nextInterview = nextInterviewTime == null ? "null" : "\"" + nextInterviewTime + "\"";
        String body = "{\"companyName\":\"" + company + "\","
                + "\"position\":\"" + position + "\","
                + "\"location\":\"Shanghai\","
                + "\"channel\":\"BOSS\","
                + "\"salary\":\"300/day\","
                + "\"status\":\"" + status + "\","
                + "\"appliedAt\":\"" + appliedAt + "\","
                + "\"nextInterviewTime\":" + nextInterview + ","
                + "\"note\":\"test\"}";

        MvcResult result = mockMvc.perform(post("/applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        return Long.parseLong(result.getResponse().getContentAsString());
    }
}
