package com.example.SmartExpenseTracker.service;

import com.example.SmartExpenseTracker.dto.CategoryTotalDTO;
import com.example.SmartExpenseTracker.dto.ExpenseDTO;
import com.example.SmartExpenseTracker.dto.MonthlySummaryDTO;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;

public interface ExpenseService {

    ExpenseDTO addExpense(ExpenseDTO expenseDTO);

    List<ExpenseDTO> getAllExpenses();

    Page<ExpenseDTO> getAllExpenses(String category, int page, int size, String sortBy, String sortDir);

    List<ExpenseDTO> getExpensesByCategory(String category);

    ExpenseDTO getExpenseById(Long id);

    BigDecimal getTotalExpenses(String category);

    List<CategoryTotalDTO> getTotalExpensesGroupedByCategory();

    List<MonthlySummaryDTO> getMonthlySummary(Integer year, Integer month);

    void deleteExpense(Long id);
}
