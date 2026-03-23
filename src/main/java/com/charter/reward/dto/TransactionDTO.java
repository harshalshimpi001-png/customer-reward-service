package com.charter.reward.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionDTO(
        BigDecimal txnAmount,
        LocalDate txnDate,
        int rewardPoints
) {}