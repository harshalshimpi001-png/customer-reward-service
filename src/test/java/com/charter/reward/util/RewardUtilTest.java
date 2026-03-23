package com.charter.reward.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RewardUtilTest {

    @Test
    void testCalculateRewardPoints() {
        assertEquals(0, RewardUtil.calculateRewardPoints(null));
        assertEquals(0, RewardUtil.calculateRewardPoints(new BigDecimal("40")));
        assertEquals(20, RewardUtil.calculateRewardPoints(new BigDecimal("70")));
        assertEquals(90, RewardUtil.calculateRewardPoints(new BigDecimal("120")));
        assertEquals(90, RewardUtil.calculateRewardPoints(new BigDecimal("120.75")));
        assertEquals(50, RewardUtil.calculateRewardPoints(new BigDecimal("100.99")));
        assertEquals(1, RewardUtil.calculateRewardPoints(new BigDecimal("51.49")));
        assertEquals(0, RewardUtil.calculateRewardPoints(new BigDecimal("49.99")));
        assertEquals(0, RewardUtil.calculateRewardPoints(new BigDecimal("50")));
        assertEquals(50, RewardUtil.calculateRewardPoints(new BigDecimal("100")));
        assertEquals(0, RewardUtil.calculateRewardPoints(new BigDecimal("-100")));
    }
}
