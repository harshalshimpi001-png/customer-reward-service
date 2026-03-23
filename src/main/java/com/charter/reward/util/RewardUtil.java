package com.charter.reward.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class RewardUtil {

    private RewardUtil() {}

    private static final int REWARD_FIRST_LIMIT = 50;
    private static final int REWARD_SECOND_LIMIT = 100;
    private static final int DEFAULT_REWARD_POINT = 0;

    public static int calculateRewardPoints(BigDecimal amount){
        if (amount == null) {
            return DEFAULT_REWARD_POINT;
        }
        int roundingAmount = amount.setScale(0, RoundingMode.DOWN).intValue();
        int points = DEFAULT_REWARD_POINT;

        if(roundingAmount > REWARD_SECOND_LIMIT){
            points += (roundingAmount - REWARD_SECOND_LIMIT) * 2;
            points += REWARD_FIRST_LIMIT;
        } else if(roundingAmount > REWARD_FIRST_LIMIT){
            points += (roundingAmount - REWARD_FIRST_LIMIT);
        }
        return points;
    }
}
