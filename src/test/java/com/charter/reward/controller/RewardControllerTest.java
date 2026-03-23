package com.charter.reward.controller;

import com.charter.reward.dto.MonthlyRewardDTO;
import com.charter.reward.dto.RewardResponseDTO;
import com.charter.reward.dto.TransactionDTO;
import com.charter.reward.service.RewardService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(RewardController.class)
class RewardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RewardService rewardService;

    private RewardResponseDTO mockResponse() {

        MonthlyRewardDTO jan = new MonthlyRewardDTO(1, "JAN", 2026,90, List.of(new TransactionDTO(new BigDecimal(120), LocalDate.of(2026, 1, 15), 90)));
        MonthlyRewardDTO feb = new MonthlyRewardDTO(2, "FEB", 2026,30, List.of(new TransactionDTO(new BigDecimal(80), LocalDate.of(2026, 2, 20), 30)));

        RewardResponseDTO response = new RewardResponseDTO();
        response.setCustomerId(1L);
        response.setCustomerName("Harshal");
        response.setTotalRewardPoints(120);
        response.setMonthlyRewards(List.of(jan,feb));

        return response;
    }

    @Test
    void testGetRewards_WithDateRange_Success() throws Exception {

        RewardResponseDTO response = mockResponse();

        Mockito.when(rewardService.calculateRewards(
                eq(1L),
                eq(null),
                eq(LocalDate.of(2026,1,1)),
                eq(LocalDate.of(2026,3,1))
        )).thenReturn(response);

        mockMvc.perform(get("/rewards/1")
                        .param("startDate","2026-01-01")
                        .param("endDate","2026-03-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.customerName").value("Harshal"))
                .andExpect(jsonPath("$.totalRewardPoints").value(120))
                .andExpect(jsonPath("$.monthlyRewards.length()").value(2));
    }

    @Test
    void testGetRewards_WithDefaultDates() throws Exception {
        RewardResponseDTO response = mockResponse();
        Mockito.when(rewardService.calculateRewards(
                eq(1L),
                isNull(),
                isNull(),
                isNull()
        )).thenReturn(response);

        mockMvc.perform(get("/rewards/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.totalRewardPoints").value(120))
                .andExpect(jsonPath("$.monthlyRewards.length()").value(2));
    }

    @Test
    void testGetRewards_WithOnlyEndDate() throws Exception {

        RewardResponseDTO response = mockResponse();

        Mockito.when(rewardService.calculateRewards(
                eq(1L),
                isNull(),
                isNull(),
                eq(LocalDate.of(2026,3,1))
        )).thenReturn(response);

        mockMvc.perform(get("/rewards/1")
                        .param("endDate","2026-03-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.customerName").value("Harshal"))
                .andExpect(jsonPath("$.totalRewardPoints").value(120))
                .andExpect(jsonPath("$.monthlyRewards.length()").value(2));
    }

    @Test
    void testGetRewards_WithOnlyStartDate() throws Exception {

        RewardResponseDTO response = mockResponse();

        Mockito.when(rewardService.calculateRewards(
                eq(1L),
                isNull(),
                eq(LocalDate.of(2026,1,1)),
                isNull()
        )).thenReturn(response);

        mockMvc.perform(get("/rewards/1")
                        .param("startDate","2026-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.customerName").value("Harshal"))
                .andExpect(jsonPath("$.totalRewardPoints").value(120))
                .andExpect(jsonPath("$.monthlyRewards.length()").value(2));
    }

    @Test
    void testGetRewards_whenMonthsProvided() throws Exception {

        RewardResponseDTO response = mockResponse();

        Mockito.when(rewardService.calculateRewards(
                eq(1L),
                eq(6),
                isNull(),
                isNull()
        )).thenReturn(response);

        mockMvc.perform(get("/rewards/1")
                        .param("months", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRewardPoints").value(120));

        Mockito.verify(rewardService).calculateRewards(1L, 6, null, null);
    }

    @Test
    void testGetRewards_ServiceThrowsException() throws Exception {

        Mockito.when(rewardService.calculateRewards(
                eq(1L),
                isNull(),
                isNull(),
                isNull()
        )).thenThrow(new RuntimeException("Service error"));

        mockMvc.perform(get("/rewards/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.status").value(500));

        ArgumentCaptor<LocalDate> startCaptor = ArgumentCaptor.forClass(LocalDate.class);
        ArgumentCaptor<LocalDate> endCaptor = ArgumentCaptor.forClass(LocalDate.class);

        Mockito.verify(rewardService).calculateRewards(
                eq(1L),
                isNull(),
                startCaptor.capture(),
                endCaptor.capture()
        );
    }
}