package com.example.SmartExpenseTracker.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlySummaryDTO {

    private int year;
    private int month;
    private BigDecimal totalAmount;
    private long totalExpensesCount;
}
