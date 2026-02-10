package service;

import model.Expense;
import repository.ExpenseRepository;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class ExpenseService {

    private final ExpenseRepository repository;

    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    // CREATE
    public Expense addExpense(String description, double amount, String dateStr, String category)
            throws IllegalArgumentException {

        LocalDate date = parseDate(dateStr);
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        Expense expense = new Expense(0, description, amount, date, category);
        return repository.create(expense);
    }

    // READ - all
    public List<Expense> getAllExpenses() {
        return repository.findAll();
    }

    // READ - single
    public Optional<Expense> getExpenseById(int id) {
        return repository.findById(id);
    }

    // UPDATE
    public boolean updateExpense(int id, String newDescription, Double newAmount, String newDateStr, String newCategory)
            throws IllegalArgumentException {

        Optional<Expense> existingOpt = repository.findById(id);
        if (existingOpt.isEmpty()) {
            return false;
        }

        Expense existing = existingOpt.get();

        if (newDescription != null && !newDescription.isBlank()) {
            existing.setDescription(newDescription);
        }

        if (newAmount != null) {
            if (newAmount <= 0) {
                throw new IllegalArgumentException("Amount must be positive.");
            }
            existing.setAmount(newAmount);
        }

        if (newDateStr != null && !newDateStr.isBlank()) {
            LocalDate newDate = parseDate(newDateStr);
            existing.setDate(newDate);
        }

        if (newCategory != null && !newCategory.isBlank()) {
            existing.setCategory(newCategory);
        }

        return repository.update(existing);
    }

    // DELETE
    public boolean deleteExpense(int id) {
        return repository.deleteById(id);
    }

    public double getTotalAmount() {
        return repository.getTotalAmount();
    }

    private LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr); // expects YYYY-MM-DD
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Use YYYY-MM-DD.");
        }
    }
}
