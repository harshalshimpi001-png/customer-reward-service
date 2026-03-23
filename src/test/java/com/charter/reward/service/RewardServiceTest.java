package com.charter.reward.service;

import com.charter.reward.dto.RewardResponseDTO;
import com.charter.reward.entity.Customer;
import com.charter.reward.entity.CustomerTxn;
import com.charter.reward.exception.InvalidDateRangeException;
import com.charter.reward.exception.ResourceNotFoundException;
import com.charter.reward.repository.CustomerRepository;
import com.charter.reward.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RewardServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private RewardService rewardService;

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setName("Harshal");
    }

    @Test
    void testCalculateRewards_Success() {

        CustomerTxn txn1 = new CustomerTxn();
        txn1.setTxnAmount(BigDecimal.valueOf(120.0));
        txn1.setTxnDate(LocalDate.of(2025,1,10));

        CustomerTxn txn2 = new CustomerTxn();
        txn2.setTxnAmount(BigDecimal.valueOf(80.0));
        txn2.setTxnDate(LocalDate.of(2025,2,15));

        CustomerTxn txn3 = new CustomerTxn();
        txn3.setTxnAmount(BigDecimal.valueOf(150.0));
        txn3.setTxnDate(LocalDate.of(2025,2,28));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(transactionRepository.findByCustomer_IdAndTxnDateBetween(1L, LocalDate.of(2025,1,1), LocalDate.of(2025,3,1)))
                .thenReturn(Arrays.asList(txn1, txn2, txn3));

        RewardResponseDTO response = rewardService.calculateRewards(
                1L,
                null,
                LocalDate.of(2025,1,1),
                LocalDate.of(2025,3,1)
        );

        assertNotNull(response);
        assertEquals(1L, response.getCustomerId());
        assertEquals("Harshal", response.getCustomerName());
        assertEquals(270, response.getTotalRewardPoints());

        assertEquals(2, response.getMonthlyRewards().size());
        assertEquals(2025, response.getMonthlyRewards().get(0).year());
        assertEquals(1, response.getMonthlyRewards().get(0).month());
        assertEquals("JAN", response.getMonthlyRewards().get(0).monthName());
        assertEquals(90, response.getMonthlyRewards().get(0).monthlyRewardPoints());
        assertEquals(1, response.getMonthlyRewards().get(0).transaction().size());
        assertEquals(2025, response.getMonthlyRewards().get(1).year());
        assertEquals(2, response.getMonthlyRewards().get(1).month());
        assertEquals("FEB", response.getMonthlyRewards().get(1).monthName());
        assertEquals(180, response.getMonthlyRewards().get(1).monthlyRewardPoints());
        assertEquals(2, response.getMonthlyRewards().get(1).transaction().size());
    }

    @Test
    void shouldCalculateDateRange_whenMonthsProvided() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        rewardService.calculateRewards(1L, 3, null, null);
        Mockito.verify(transactionRepository)
                .findByCustomer_IdAndTxnDateBetween(
                        Mockito.eq(1L),
                        Mockito.eq(LocalDate.now().minusMonths(3)),
                        Mockito.eq(LocalDate.now())
                );
    }

    @Test
    void testCustomerNotFound() {

        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                rewardService.calculateRewards(
                        1L, null,
                        LocalDate.now().minusMonths(3),
                        LocalDate.now()
                )
        );
    }

    @Test
    void testInvalidDateRange() {

        assertThrows(InvalidDateRangeException.class, () ->
                rewardService.calculateRewards(
                        1L, null,
                        LocalDate.of(2025,3,1),
                        LocalDate.of(2025,1,1)
                )
        );
    }

    @Test
    void testNoTransactions() {

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        when(transactionRepository.findByCustomer_IdAndTxnDateBetween(1L, LocalDate.now().minusMonths(3), LocalDate.now()))
                .thenReturn(Collections.emptyList());

        RewardResponseDTO response = rewardService.calculateRewards(
                1L, null,
                LocalDate.now().minusMonths(3),
                LocalDate.now()
        );

        assertEquals(1L, response.getCustomerId());
        assertEquals("Harshal", response.getCustomerName());
        assertEquals(0, response.getTotalRewardPoints());
        assertTrue(response.getMonthlyRewards().isEmpty());
    }

    @Test
    void testAmtBelow50AmtTransactions() {

        CustomerTxn txn1 = new CustomerTxn();
        txn1.setTxnAmount(BigDecimal.valueOf(45.0));
        txn1.setTxnDate(LocalDate.of(2025,1,10));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(transactionRepository.findByCustomer_IdAndTxnDateBetween(1L, LocalDate.of(2025,1,1), LocalDate.of(2025,3,1)))
                .thenReturn(Arrays.asList(txn1));

        RewardResponseDTO response = rewardService.calculateRewards(
                1L, null,
                LocalDate.of(2025,1,1),
                LocalDate.of(2025,3,1)
        );

        assertNotNull(response);
        assertEquals(1L, response.getCustomerId());
        assertEquals("Harshal", response.getCustomerName());
        assertEquals(0, response.getTotalRewardPoints());
        assertEquals(1, response.getMonthlyRewards().size());
        assertEquals("JAN", response.getMonthlyRewards().get(0).monthName());
        assertEquals(0, response.getMonthlyRewards().get(0).monthlyRewardPoints());
    }

    @Test
    void testNegativeAmtTransactions() {
        CustomerTxn txn2 = new CustomerTxn();
        txn2.setTxnAmount(BigDecimal.valueOf(-200.0));
        txn2.setTxnDate(LocalDate.of(2025,2,10));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(transactionRepository.findByCustomer_IdAndTxnDateBetween(1L, LocalDate.of(2025,1,1), LocalDate.of(2025,3,1)))
                .thenReturn(Arrays.asList(txn2));

        assertThrows(IllegalArgumentException.class, () ->
                rewardService.calculateRewards(
                        1L, null,
                        LocalDate.of(2025,1,1),
                        LocalDate.of(2025,3,1)
                )
        );
    }

}
