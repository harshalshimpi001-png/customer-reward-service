package com.charter.reward.dto;

import java.util.List;

public record MonthlyRewardDTO(
        int month,
        String monthName,
        int year,
        int monthlyRewardPoints,
        List<TransactionDTO> transaction
) {}