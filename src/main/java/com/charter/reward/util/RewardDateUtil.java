package com.charter.reward.util;

import com.charter.reward.dto.DateRangeDTO;
import com.charter.reward.exception.InvalidDateRangeException;
import com.charter.reward.exception.InvalidInputException;

import java.time.LocalDate;

public class RewardDateUtil {

    private RewardDateUtil() {}

    public static DateRangeDTO getDateRange(Integer months, LocalDate startDate, LocalDate endDate) {

        LocalDate today = LocalDate.now();

        if (months != null && (startDate != null || endDate != null)) {
            throw new InvalidInputException("Provide either 'months' or 'startDate/endDate' as input, not both");
        }

        if (months != null) {
            if (months <= 0) {
                throw new InvalidInputException("Months must be greater than 0");
            }
            endDate = today;
            startDate = today.minusMonths(months);
            return new DateRangeDTO(startDate, endDate);
        }

        if (startDate != null && endDate != null) {
            if (startDate.isAfter(endDate)) {
                throw new InvalidDateRangeException("startDate cannot be after endDate, Start Date: "+ startDate + " End Date: "+ endDate);
            }
            return new DateRangeDTO(startDate, endDate);
        }

        if (startDate == null && endDate == null) {
            endDate = today;
            startDate = endDate.minusMonths(3);
            return new DateRangeDTO(startDate, endDate);
        }

        if (startDate == null) {
            startDate = endDate.minusMonths(3);
            return new DateRangeDTO(startDate, endDate);
        }

        endDate = startDate.plusMonths(3);
        if (endDate.isAfter(today)) {
            endDate = today;
        }
        return new DateRangeDTO(startDate, endDate);
    }
}
