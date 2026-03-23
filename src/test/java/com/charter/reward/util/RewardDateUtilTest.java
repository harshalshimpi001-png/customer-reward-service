package com.charter.reward.util;

import com.charter.reward.dto.DateRangeDTO;
import com.charter.reward.exception.InvalidDateRangeException;
import com.charter.reward.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class RewardDateUtilTest {

    @Test
    void testGetDateRange_whenMonthsProvided() {

        DateRangeDTO result = RewardDateUtil.getDateRange(3, null, null);

        assertNotNull(result);
        assertEquals(LocalDate.now(), result.endDate());
        assertEquals(LocalDate.now().minusMonths(3), result.startDate());
    }

    @Test
    void testGetDateRange_whenStartAndEndDateProvided() {

        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 3, 1);

        DateRangeDTO result = RewardDateUtil.getDateRange(null, start, end);

        assertEquals(start, result.startDate());
        assertEquals(end, result.endDate());
    }

    @Test
    void testGetDateRange_whenMonthsAndDatesProvided() {
        assertThrows(InvalidInputException.class, () ->
                RewardDateUtil.getDateRange(3,
                        LocalDate.now().minusDays(10),
                        LocalDate.now())
        );
    }

    @Test
    void testGetDateRange_whenMonthsIsZeroAndMonthsIsNegative() {

        assertThrows(InvalidInputException.class, () ->
                RewardDateUtil.getDateRange(0, null, null)
        );
        assertThrows(InvalidInputException.class, () ->
                RewardDateUtil.getDateRange(-2, null, null)
        );
    }

    @Test
    void testGetDateRange_whenStartDateAfterEndDate() {

        LocalDate start = LocalDate.of(2024, 3, 1);
        LocalDate end = LocalDate.of(2024, 1, 1);

        assertThrows(InvalidDateRangeException.class, () ->
                RewardDateUtil.getDateRange(null, start, end)
        );
    }
}
