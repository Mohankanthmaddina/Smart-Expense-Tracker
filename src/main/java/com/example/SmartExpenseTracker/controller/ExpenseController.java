package com.example.SmartExpenseTracker.controller;

import com.example.SmartExpenseTracker.dto.CategoryTotalDTO;
import com.example.SmartExpenseTracker.dto.ExpenseDTO;
import com.example.SmartExpenseTracker.dto.MonthlySummaryDTO;
import com.example.SmartExpenseTracker.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    // Add a new expense
    @PostMapping
    public ResponseEntity<ExpenseDTO> addExpense(@Valid @RequestBody ExpenseDTO expenseDTO) {
        ExpenseDTO createdExpense = expenseService.addExpense(expenseDTO);
        return new ResponseEntity<>(createdExpense, HttpStatus.CREATED);
    }

    // View all expenses or filter expenses by category with pagination and sorting
    @GetMapping
    public ResponseEntity<Page<ExpenseDTO>> getAllExpenses(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "date") String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "desc") String sortDir) {
        Page<ExpenseDTO> expenses = expenseService.getAllExpenses(category, page, size, sortBy, sortDir);
        return ResponseEntity.ok(expenses);
    }

    // View a single expense by ID
    @GetMapping("/{id}")
    public ResponseEntity<ExpenseDTO> getExpenseById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(expenseService.getExpenseById(id));
    }

    // Calculate total expenses (overall or filtered by category)
    @GetMapping("/total")
    public ResponseEntity<Map<String, Object>> getTotalExpenses(
            @RequestParam(value = "category", required = false) String category) {
        BigDecimal total = expenseService.getTotalExpenses(category);
        Map<String, Object> response = new HashMap<>();
        response.put("total", total);
        if (category != null && !category.trim().isEmpty()) {
            response.put("category", category);
        } else {
            response.put("category", "ALL");
        }
        return ResponseEntity.ok(response);
    }

    // Calculate total expenses grouped by category
    @GetMapping("/total-by-category")
    public ResponseEntity<List<CategoryTotalDTO>> getTotalExpensesGroupedByCategory() {
        return ResponseEntity.ok(expenseService.getTotalExpensesGroupedByCategory());
    }

    // Optional Bonus: Monthly summary endpoint
    @GetMapping("/monthly-summary")
    public ResponseEntity<List<MonthlySummaryDTO>> getMonthlySummary(
            @RequestParam(value = "year", required = false) Integer year,
            @RequestParam(value = "month", required = false) Integer month) {
        return ResponseEntity.ok(expenseService.getMonthlySummary(year, month));
    }

    // Delete an expense by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteExpense(@PathVariable("id") Long id) {
        expenseService.deleteExpense(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Expense deleted successfully with id: " + id);
        return ResponseEntity.ok(response);
    }
}
