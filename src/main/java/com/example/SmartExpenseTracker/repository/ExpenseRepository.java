package com.example.SmartExpenseTracker.repository;

import com.example.SmartExpenseTracker.dto.CategoryTotalDTO;
import com.example.SmartExpenseTracker.dto.MonthlySummaryDTO;
import com.example.SmartExpenseTracker.model.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, String> {

    List<Expense> findByCategoryNameIgnoreCase(String categoryName);

    Page<Expense> findByCategoryNameIgnoreCase(String categoryName, Pageable pageable);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e")
    BigDecimal findTotalExpensesOverall();

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE LOWER(e.category.name) = LOWER(:category)")
    BigDecimal findTotalExpensesByCategory(@Param("category") String category);

    @Query("SELECT new com.example.SmartExpenseTracker.dto.CategoryTotalDTO(e.category.name, SUM(e.amount)) FROM Expense e GROUP BY e.category.name")
    List<CategoryTotalDTO> findTotalExpensesGroupedByCategory();

    @Query("SELECT new com.example.SmartExpenseTracker.dto.MonthlySummaryDTO(YEAR(e.date), MONTH(e.date), SUM(e.amount), COUNT(e)) FROM Expense e WHERE YEAR(e.date) = :year AND MONTH(e.date) = :month GROUP BY YEAR(e.date), MONTH(e.date)")
    MonthlySummaryDTO findMonthlySummary(@Param("year") int year, @Param("month") int month);

    @Query("SELECT new com.example.SmartExpenseTracker.dto.MonthlySummaryDTO(YEAR(e.date), MONTH(e.date), SUM(e.amount), COUNT(e)) FROM Expense e GROUP BY YEAR(e.date), MONTH(e.date) ORDER BY YEAR(e.date) DESC, MONTH(e.date) DESC")
    List<MonthlySummaryDTO> findMonthlySummaryGrouped();

    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Expense e WHERE LOWER(e.title) = LOWER(:title) AND e.amount = :amount AND LOWER(e.category.name) = LOWER(:category) AND e.date = :date")
    boolean existsByTitleAndAmountAndCategoryAndDate(
            @Param("title") String title,
            @Param("amount") BigDecimal amount,
            @Param("category") String category,
            @Param("date") LocalDate date
    );
}
