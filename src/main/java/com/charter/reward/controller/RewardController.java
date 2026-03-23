package com.charter.reward.controller;

import com.charter.reward.dto.RewardResponseDTO;
import com.charter.reward.service.RewardService;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/rewards")
@Validated
public class RewardController {

    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<RewardResponseDTO> getRewards(
            @PathVariable @Positive Long customerId,
            @RequestParam(required = false) Integer months,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate
    ){
        return ResponseEntity.ok(rewardService.calculateRewards(customerId, months, startDate, endDate));
    }
}
