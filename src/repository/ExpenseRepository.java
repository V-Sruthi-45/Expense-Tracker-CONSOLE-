package repository;

import model.Expense;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ExpenseRepository {

    private final List<Expense> expenses = new ArrayList<>();
    private int nextId = 1;

    public Expense create(Expense expense) {
        expense.setId(nextId++);
        expenses.add(expense);
        return expense;
    }

    public List<Expense> findAll() {
        return new ArrayList<>(expenses);
    }

    public Optional<Expense> findById(int id) {
        return expenses.stream()
                .filter(e -> e.getId() == id)
                .findFirst();
    }

    public boolean update(Expense updatedExpense) {
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId() == updatedExpense.getId()) {
                expenses.set(i, updatedExpense);
                return true;
            }
        }
        return false;
    }

    public boolean deleteById(int id) {
        return expenses.removeIf(e -> e.getId() == id);
    }

    public double getTotalAmount() {
        double sum = 0.0;
        for (Expense e : expenses) {
            sum += e.getAmount();
        }
        return sum;
    }
}
