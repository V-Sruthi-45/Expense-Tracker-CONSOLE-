package app;

import model.Expense;
import repository.ExpenseRepository;
import service.ExpenseService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final ExpenseService expenseService =
            new ExpenseService(new ExpenseRepository());

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> handleAddExpense();
                case 2 -> handleViewAllExpenses();
                case 3 -> handleViewExpenseById();
                case 4 -> handleUpdateExpense();
                case 5 -> handleDeleteExpense();
                case 6 -> handleShowTotal();
                case 0 -> {
                    System.out.println("Exiting... Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
            System.out.println();
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("==== Expense Tracker ====");
        System.out.println("1. Add Expense");
        System.out.println("2. View All Expenses");
        System.out.println("3. View Expense By ID");
        System.out.println("4. Update Expense");
        System.out.println("5. Delete Expense");
        System.out.println("6. Show Total Expenses");
        System.out.println("0. Exit");
    }

    private static void handleAddExpense() {
        System.out.println("--- Add Expense ---");
        System.out.print("Description: ");
        String description = scanner.nextLine();

        double amount = readDouble("Amount: ");

        System.out.print("Date (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine();

        System.out.print("Category: ");
        String category = scanner.nextLine();

        try {
            Expense expense = expenseService.addExpense(description, amount, dateStr, category);
            System.out.println("Expense added with ID: " + expense.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("Error adding expense: " + e.getMessage());
        }
    }

    private static void handleViewAllExpenses() {
        System.out.println("--- All Expenses ---");
        List<Expense> expenses = expenseService.getAllExpenses();
        if (expenses.isEmpty()) {
            System.out.println("No expenses recorded.");
        } else {
            for (Expense e : expenses) {
                System.out.println(e);
            }
        }
    }

    private static void handleViewExpenseById() {
        System.out.println("--- View Expense By ID ---");
        int id = readInt("Enter expense ID: ");

        Optional<Expense> expenseOpt = expenseService.getExpenseById(id);
        if (expenseOpt.isPresent()) {
            System.out.println(expenseOpt.get());
        } else {
            System.out.println("Expense not found for ID: " + id);
        }
    }

    private static void handleUpdateExpense() {
        System.out.println("--- Update Expense ---");
        int id = readInt("Enter expense ID to update: ");

        Optional<Expense> expenseOpt = expenseService.getExpenseById(id);
        if (expenseOpt.isEmpty()) {
            System.out.println("Expense not found for ID: " + id);
            return;
        }

        Expense existing = expenseOpt.get();
        System.out.println("Current: " + existing);
        System.out.println("Press Enter to skip a field and keep it unchanged.");

        System.out.print("New description (current: " + existing.getDescription() + "): ");
        String newDescription = scanner.nextLine();
        if (newDescription.isBlank()) newDescription = null;

        String amountInput;
        Double newAmount = null;
        System.out.print("New amount (current: " + existing.getAmount() + "): ");
        amountInput = scanner.nextLine();
        if (!amountInput.isBlank()) {
            try {
                newAmount = Double.parseDouble(amountInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Update cancelled.");
                return;
            }
        }

        System.out.print("New date YYYY-MM-DD (current: " + existing.getDate() + "): ");
        String newDateStr = scanner.nextLine();
        if (newDateStr.isBlank()) newDateStr = null;

        System.out.print("New category (current: " + existing.getCategory() + "): ");
        String newCategory = scanner.nextLine();
        if (newCategory.isBlank()) newCategory = null;

        try {
            boolean success = expenseService.updateExpense(id, newDescription, newAmount, newDateStr, newCategory);
            if (success) {
                System.out.println("Expense updated.");
            } else {
                System.out.println("Update failed.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error updating expense: " + e.getMessage());
        }
    }

    private static void handleDeleteExpense() {
        System.out.println("--- Delete Expense ---");
        int id = readInt("Enter expense ID to delete: ");

        boolean deleted = expenseService.deleteExpense(id);
        if (deleted) {
            System.out.println("Expense deleted.");
        } else {
            System.out.println("Expense not found for ID: " + id);
        }
    }

    private static void handleShowTotal() {
        System.out.println("--- Total Expenses ---");
        double total = expenseService.getTotalAmount();
        System.out.printf("Total amount spent: %.2f%n", total);
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return Double.parseDouble(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
