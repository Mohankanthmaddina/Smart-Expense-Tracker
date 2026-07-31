package com.example.SmartExpenseTracker.service;

import com.example.SmartExpenseTracker.dto.CategoryTotalDTO;
import com.example.SmartExpenseTracker.dto.ExpenseDTO;
import com.example.SmartExpenseTracker.dto.MonthlySummaryDTO;
import com.example.SmartExpenseTracker.exception.DuplicateExpenseException;
import com.example.SmartExpenseTracker.exception.ResourceNotFoundException;
import com.example.SmartExpenseTracker.model.Category;
import com.example.SmartExpenseTracker.model.Expense;
import com.example.SmartExpenseTracker.repository.CategoryRepository;
import com.example.SmartExpenseTracker.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    public ExpenseDTO addExpense(ExpenseDTO expenseDTO) {
        String categoryName = expenseDTO.getCategory().trim();

        boolean duplicateExists = expenseRepository.existsByTitleAndAmountAndCategoryAndDate(
                expenseDTO.getTitle().trim(),
                expenseDTO.getAmount(),
                categoryName,
                expenseDTO.getDate()
        );

        if (duplicateExists) {
            throw new DuplicateExpenseException(
                    "Duplicate expense detected: An expense with title '" + expenseDTO.getTitle() +
                    "', amount '" + expenseDTO.getAmount() + "', category '" + categoryName +
                    "', and date '" + expenseDTO.getDate() + "' already exists."
            );
        }

        // Find existing category or create a new Category record
        Category category = categoryRepository.findByNameIgnoreCase(categoryName)
                .orElseGet(() -> categoryRepository.save(Category.builder().name(categoryName).build()));

        Expense expense = mapToEntity(expenseDTO, category);
        Expense savedExpense = expenseRepository.save(expense);
        return mapToDTO(savedExpense);
    }

    @Override
    public List<ExpenseDTO> getAllExpenses() {
        return expenseRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ExpenseDTO> getAllExpenses(String category, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Expense> expensePage;
        if (category != null && !category.trim().isEmpty()) {
            expensePage = expenseRepository.findByCategoryNameIgnoreCase(category.trim(), pageable);
        } else {
            expensePage = expenseRepository.findAll(pageable);
        }

        return expensePage.map(this::mapToDTO);
    }

    @Override
    public List<ExpenseDTO> getExpensesByCategory(String category) {
        return expenseRepository.findByCategoryNameIgnoreCase(category)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ExpenseDTO getExpenseById(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));
        return mapToDTO(expense);
    }

    @Override
    public BigDecimal getTotalExpenses(String category) {
        if (category != null && !category.trim().isEmpty()) {
            return expenseRepository.findTotalExpensesByCategory(category.trim());
        }
        return expenseRepository.findTotalExpensesOverall();
    }

    @Override
    public List<CategoryTotalDTO> getTotalExpensesGroupedByCategory() {
        return expenseRepository.findTotalExpensesGroupedByCategory();
    }

    @Override
    public List<MonthlySummaryDTO> getMonthlySummary(Integer year, Integer month) {
        if (year != null && month != null) {
            MonthlySummaryDTO summary = expenseRepository.findMonthlySummary(year, month);
            if (summary == null) {
                return List.of(new MonthlySummaryDTO(year, month, BigDecimal.ZERO, 0L));
            }
            return List.of(summary);
        }
        return expenseRepository.findMonthlySummaryGrouped();
    }

    @Override
    @Transactional
    public void deleteExpense(Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Expense not found with id: " + id);
        }
        expenseRepository.deleteById(id);
    }

    private Expense mapToEntity(ExpenseDTO dto, Category category) {
        return Expense.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .amount(dto.getAmount())
                .category(category)
                .date(dto.getDate())
                .build();
    }

    private ExpenseDTO mapToDTO(Expense entity) {
        return ExpenseDTO.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .amount(entity.getAmount())
                .category(entity.getCategory() != null ? entity.getCategory().getName() : null)
                .date(entity.getDate())
                .build();
    }
}
