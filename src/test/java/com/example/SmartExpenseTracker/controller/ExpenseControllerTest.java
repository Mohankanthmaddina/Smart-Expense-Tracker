package com.example.SmartExpenseTracker.controller;

import com.example.SmartExpenseTracker.dto.ExpenseDTO;
import com.example.SmartExpenseTracker.exception.GlobalExceptionHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class ExpenseControllerTest {

    @Autowired
    private ExpenseController expenseController;

    @Autowired
    private GlobalExceptionHandler globalExceptionHandler;

    @Autowired
    private com.example.SmartExpenseTracker.repository.ExpenseRepository expenseRepository;

    @Autowired
    private com.example.SmartExpenseTracker.repository.CategoryRepository categoryRepository;

    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    private ExpenseDTO sampleExpense1;
    private ExpenseDTO sampleExpense2;

    @BeforeEach
    void setUp() {
        expenseRepository.deleteAll();
        categoryRepository.deleteAll();


        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(expenseController)
                .setControllerAdvice(globalExceptionHandler)
                .build();


        sampleExpense1 = ExpenseDTO.builder()
                .title("Grocery Shopping")
                .amount(new BigDecimal("150.50"))
                .category("Food")
                .date(LocalDate.of(2026, 7, 30))
                .build();

        sampleExpense2 = ExpenseDTO.builder()
                .title("Bus Pass")
                .amount(new BigDecimal("45.00"))
                .category("Transport")
                .date(LocalDate.of(2026, 7, 31))
                .build();
    }

    @Test
    void testAddAndGetExpense() throws Exception {
        // 1. Add Expense
        String content = objectMapper.writeValueAsString(sampleExpense1);

        mockMvc.perform(post("/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title", is("Grocery Shopping")))
                .andExpect(jsonPath("$.amount", is(150.50)))
                .andExpect(jsonPath("$.category", is("Food")));

        // 2. View All Expenses
        mockMvc.perform(get("/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void testFilterByCategoryAndCalculateTotal() throws Exception {
        // Add food expense
        mockMvc.perform(post("/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleExpense1)))
                .andExpect(status().isCreated());

        // Add transport expense
        mockMvc.perform(post("/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleExpense2)))
                .andExpect(status().isCreated());

        // Filter by Food
        mockMvc.perform(get("/expenses").param("category", "Food"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].category", everyItem(is("Food"))));

        // Get total for Food
        mockMvc.perform(get("/expenses/total").param("category", "Food"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category", is("Food")))
                .andExpect(jsonPath("$.total", notNullValue()));

        // Get total by category list
        mockMvc.perform(get("/expenses/total-by-category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));
    }

    @Test
    void testDeleteExpense() throws Exception {
        // Add expense
        String resultStr = mockMvc.perform(post("/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleExpense1)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        ExpenseDTO created = objectMapper.readValue(resultStr, ExpenseDTO.class);
        String id = created.getId();

        // Delete expense
        mockMvc.perform(delete("/expenses/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("deleted successfully")));

        // Verify delete (404)
        mockMvc.perform(get("/expenses/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void testValidationFailure() throws Exception {
        ExpenseDTO invalidExpense = ExpenseDTO.builder()
                .title("") // Blank title
                .amount(new BigDecimal("-10.00")) // Negative amount
                .category("")
                .date(null)
                .build();

        mockMvc.perform(post("/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidExpense)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title", notNullValue()))
                .andExpect(jsonPath("$.errors.amount", notNullValue()))
                .andExpect(jsonPath("$.errors.category", notNullValue()))
                .andExpect(jsonPath("$.errors.date", notNullValue()));
    }

    @Test
    void testDuplicateExpenseConflict() throws Exception {
        ExpenseDTO uniqueExpense = ExpenseDTO.builder()
                .title("Movie Ticket")
                .amount(new BigDecimal("25.00"))
                .category("Entertainment")
                .date(LocalDate.of(2026, 7, 25))
                .build();

        // First POST succeeds (201 Created)
        mockMvc.perform(post("/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(uniqueExpense)))
                .andExpect(status().isCreated());

        // Second POST of identical expense fails with 409 Conflict
        mockMvc.perform(post("/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(uniqueExpense)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", is("Duplicate Expense")))
                .andExpect(jsonPath("$.message", containsString("Duplicate expense detected")));
    }

    @Test
    void testMonthlySummaryEndpoint() throws Exception {
        mockMvc.perform(post("/expenses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleExpense1))).andExpect(status().isCreated());

        mockMvc.perform(get("/expenses/monthly-summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].year", is(2026)))
                .andExpect(jsonPath("$[0].month", is(7)))
                .andExpect(jsonPath("$[0].totalExpensesCount", is(1)));
    }

    // --- EDGE CASE TEST CASES ---

    @Test
    void testGetExpenseByNonExistentId_Returns404() throws Exception {
        mockMvc.perform(get("/expenses/non-existent-id-99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("Expense not found with id: non-existent-id-99999")));
    }

    @Test
    void testDeleteExpenseByNonExistentId_Returns404() throws Exception {
        mockMvc.perform(delete("/expenses/non-existent-id-99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("Expense not found with id: non-existent-id-99999")));
    }

    @Test
    void testGetTotalExpenses_EmptyDatabase_ReturnsZeroTotal() throws Exception {
        mockMvc.perform(get("/expenses/total"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category", is("ALL")))
                .andExpect(jsonPath("$.total", is(0)));
    }

    @Test
    void testGetTotalExpensesForNonExistentCategory_ReturnsZeroTotal() throws Exception {
        mockMvc.perform(get("/expenses/total").param("category", "NonExistentCat"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category", is("NonExistentCat")))
                .andExpect(jsonPath("$.total", is(0)));
    }

    @Test
    void testCategoryFiltering_CaseInsensitiveAndTrimmed() throws Exception {
        mockMvc.perform(post("/expenses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleExpense1))).andExpect(status().isCreated());

        // Search using uppercase and whitespace
        mockMvc.perform(get("/expenses").param("category", "  FOOD  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].category", is("Food")));
    }

    @Test
    void testDuplicateCheck_WhitespaceAndCaseInsensitive() throws Exception {
        // Create original expense
        mockMvc.perform(post("/expenses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleExpense1))).andExpect(status().isCreated());

        // Try adding with extra space and different casing in title & category
        ExpenseDTO duplicateCandidate = ExpenseDTO.builder()
                .title(" Grocery Shopping ")
                .amount(new BigDecimal("150.50"))
                .category(" food ")
                .date(LocalDate.of(2026, 7, 30))
                .build();

        mockMvc.perform(post("/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateCandidate)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", is("Duplicate Expense")));
    }

    @Test
    void testMonthlySummaryWithSpecificYearAndMonth_NoData_ReturnsZeroSummary() throws Exception {
        mockMvc.perform(get("/expenses/monthly-summary")
                        .param("year", "2025")
                        .param("month", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].year", is(2025)))
                .andExpect(jsonPath("$[0].month", is(1)))
                .andExpect(jsonPath("$[0].totalAmount", is(0)))
                .andExpect(jsonPath("$[0].totalExpensesCount", is(0)));
    }

    @Test
    void testValidation_ZeroAmount_Returns400() throws Exception {
        ExpenseDTO zeroAmountExpense = ExpenseDTO.builder()
                .title("Zero Test")
                .amount(BigDecimal.ZERO)
                .category("Test")
                .date(LocalDate.now())
                .build();

        mockMvc.perform(post("/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(zeroAmountExpense)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount", notNullValue()));
    }
}



