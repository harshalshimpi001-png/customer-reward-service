package com.charter.reward.service;

import com.charter.reward.dto.DateRangeDTO;
import com.charter.reward.dto.MonthlyRewardDTO;
import com.charter.reward.dto.RewardResponseDTO;
import com.charter.reward.dto.TransactionDTO;
import com.charter.reward.entity.Customer;
import com.charter.reward.entity.CustomerTxn;
import com.charter.reward.exception.ResourceNotFoundException;
import com.charter.reward.repository.CustomerRepository;
import com.charter.reward.repository.TransactionRepository;
import com.charter.reward.util.RewardDateUtil;
import com.charter.reward.util.RewardUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RewardService {

    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;

    public RewardService(TransactionRepository transactionRepository,
                         CustomerRepository customerRepository) {
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public RewardResponseDTO calculateRewards(Long customerId, Integer months, LocalDate startDate, LocalDate endDate){

        DateRangeDTO dateRange = RewardDateUtil.getDateRange(months, startDate, endDate);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found, customerId : " + customerId));

        List<CustomerTxn> transactions = transactionRepository.findByCustomer_IdAndTxnDateBetween(customerId, dateRange.startDate(), dateRange.endDate());

        Map<String, List<CustomerTxn>> groupedByMonthYearTxn = transactions.stream()
                .collect(Collectors.groupingBy(txn ->
                        txn.getTxnDate().getYear() + "-" + txn.getTxnDate().getMonthValue()
                ));


        RewardResponseDTO response = this.getTotalPointsAndMonthlyRewardsList(groupedByMonthYearTxn);
        response.setCustomerId(customer.getId());
        response.setCustomerName(customer.getName());
        return response;
    }

    private RewardResponseDTO getTotalPointsAndMonthlyRewardsList(Map<String, List<CustomerTxn>> groupedByMonthYearTxn) {
        RewardResponseDTO rewardResponse = new RewardResponseDTO();
        List<MonthlyRewardDTO> monthlyRewards = new ArrayList<>();
        int totalPoints = 0;

        for (Map.Entry<String, List<CustomerTxn>> entry : groupedByMonthYearTxn.entrySet()) {
            String[] monthYear = entry.getKey().split("-");
            int year = Integer.parseInt(monthYear[0]);
            int month = Integer.parseInt(monthYear[1]);
            String monthName = Month.of(month).name().substring(0,3);

            List<TransactionDTO> txnList = entry.getValue()
                    .stream()
                    .map(txn -> {
                        if (txn.getTxnAmount() != null && txn.getTxnAmount().compareTo(BigDecimal.ZERO) <= 0) {
                            throw new IllegalArgumentException(
                                    "Transaction amount must be greater than zero for txnId: " + txn.getTxnId()
                            );
                        }
                        int points = txn.getTxnAmount() == null ? 0
                                : RewardUtil.calculateRewardPoints(txn.getTxnAmount());

                        return new TransactionDTO(txn.getTxnAmount(), txn.getTxnDate(), points);
                    })
                    .toList();

            int monthlyPoints = txnList.stream()
                    .mapToInt(TransactionDTO::rewardPoints)
                    .sum();

            totalPoints += monthlyPoints;

            MonthlyRewardDTO dtoMonthly = new MonthlyRewardDTO(month, monthName, year, monthlyPoints, txnList);
            monthlyRewards.add(dtoMonthly);
        }
        monthlyRewards.sort(Comparator.comparing(MonthlyRewardDTO::year).thenComparing(MonthlyRewardDTO::month));
        rewardResponse.setMonthlyRewards(monthlyRewards);
        rewardResponse.setTotalRewardPoints(totalPoints);
        return rewardResponse;
    }

}
