package com.example.SmartExpenseTracker.service;

import com.example.SmartExpenseTracker.dto.CategoryTotalDTO;
import com.example.SmartExpenseTracker.dto.ExpenseDTO;
import com.example.SmartExpenseTracker.dto.MonthlySummaryDTO;

import java.math.BigDecimal;
import java.util.List;

public interface ExpenseService {

    ExpenseDTO addExpense(ExpenseDTO expenseDTO);

    List<ExpenseDTO> getAllExpenses();

    List<ExpenseDTO> getAllExpenses(String category);

    List<ExpenseDTO> getExpensesByCategory(String category);

    ExpenseDTO getExpenseById(String id);

    BigDecimal getTotalExpenses(String category);

    List<CategoryTotalDTO> getTotalExpensesGroupedByCategory();

    List<MonthlySummaryDTO> getMonthlySummary(Integer year, Integer month);

    void deleteExpense(String id);
}
