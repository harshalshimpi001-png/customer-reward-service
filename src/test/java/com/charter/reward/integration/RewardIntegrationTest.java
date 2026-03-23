package com.charter.reward.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RewardIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetRewards_EndToEnd() throws Exception {

        mockMvc.perform(get("/rewards/1")
                        .param("startDate", "2026-01-01")
                        .param("endDate", "2026-03-01"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.customerName").value("Harshal Shimpi"))
                .andExpect(jsonPath("$.monthlyRewards.length()").value(3))
                .andExpect(jsonPath("$.totalRewardPoints").value(475));
    }

    @Test
    void testGetRewards_BasedOnMonths() throws Exception {

        mockMvc.perform(get("/rewards/1")
                        .param("months", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRewardPoints").exists())
                .andExpect(jsonPath("$.monthlyRewards").isArray());
    }

    @Test
    void testGetRewards_whenMonthsIsZeroAndNegativeMonth() throws Exception {

        mockMvc.perform(get("/rewards/1")
                        .param("months", "0"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/rewards/1")
                        .param("months", "-3"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetRewards_whenBothMonthsAndStartDateEndDatePassed() throws Exception {

        mockMvc.perform(get("/rewards/1")
                        .param("months", "3")
                        .param("startDate", "2026-01-01")
                        .param("endDate", "2026-03-01"))

                .andExpect(status().isBadRequest());
    }

    @Test
    void testInvalidCustomer() throws Exception {

        mockMvc.perform(get("/rewards/999"))
                .andExpect(status().isNotFound());
    }
}