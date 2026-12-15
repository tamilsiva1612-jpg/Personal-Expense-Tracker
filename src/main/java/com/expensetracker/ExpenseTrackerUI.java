package com.expensetracker;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.YearMonth;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.toedter.calendar.JDateChooser;

public class ExpenseTrackerUI extends JFrame {

    private JTextField titleField, amountField, categoryField, dateField;
    private JTextField searchField;
    private JTable expenseTable;
    private JLabel totalLabel;
    private JLabel budgetLabel;
    private JPanel chartPanel;

    public ExpenseTrackerUI() {

        setTitle("Personal Expense Tracker");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createBudgetTable();

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("Personal Expense Tracker");
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        totalLabel = new JLabel("Total Expenses: ₹0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 18));

        budgetLabel = new JLabel("Monthly Budget: Not Set");
        budgetLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel topPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        topPanel.add(heading);
        topPanel.add(totalLabel);
        topPanel.add(budgetLabel);

        JPanel formPanel = new JPanel(new GridLayout(11, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Expense Details"));

        titleField = new JTextField();
        amountField = new JTextField();
        categoryField = new JTextField();
        dateField = new JTextField();
        searchField = new JTextField();

        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);

        formPanel.add(new JLabel("Amount:"));
        formPanel.add(amountField);

        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryField);

        formPanel.add(new JLabel("Date (YYYY-MM-DD):"));

        JPanel datePanel = new JPanel(new BorderLayout(5, 0));

        JButton calendarButton = new JButton("📅");
        calendarButton.setToolTipText("Choose date from calendar");

        datePanel.add(dateField, BorderLayout.CENTER);
        datePanel.add(calendarButton, BorderLayout.EAST);

        formPanel.add(datePanel);

        calendarButton.addActionListener(e -> openCalendar());

        JButton addButton = new JButton("Add Expense");
        JButton editButton = new JButton("Edit Expense");
        JButton deleteButton = new JButton("Delete Expense");
        JButton clearButton = new JButton("Clear Fields");
        JButton summaryButton = new JButton("Category Summary");
        JButton dateReportButton = new JButton("Date-wise Report");
        JButton monthlyReportButton = new JButton("Monthly Report");
        JButton searchButton = new JButton("Search");
        JButton clearSearchButton = new JButton("Clear Search");
        JButton exportButton = new JButton("Export Expenses");
        JButton setBudgetButton = new JButton("Set Monthly Budget");
        JButton budgetStatusButton = new JButton("Budget Status");

        formPanel.add(new JLabel("Search Title / Category:"));
        formPanel.add(searchField);

        formPanel.add(addButton);
        formPanel.add(editButton);
        formPanel.add(deleteButton);
        formPanel.add(clearButton);
        formPanel.add(summaryButton);
        formPanel.add(dateReportButton);
        formPanel.add(monthlyReportButton);
        formPanel.add(searchButton);
        formPanel.add(clearSearchButton);
        formPanel.add(exportButton);
        formPanel.add(setBudgetButton);
        formPanel.add(budgetStatusButton);

        expenseTable = new JTable(new DefaultTableModel(
                new String[]{"ID", "Title", "Amount", "Category", "Date"}, 0
        ));

        JScrollPane scrollPane = new JScrollPane(expenseTable);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Expense History")
        );

        chartPanel = CategoryPieChart.createChartPanel();

        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.add(scrollPane, BorderLayout.CENTER);
        rightPanel.add(chartPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        add(mainPanel);

        addButton.addActionListener(e -> addExpense());
        editButton.addActionListener(e -> editExpense());
        deleteButton.addActionListener(e -> deleteExpense());
        clearButton.addActionListener(e -> clearFields());

        summaryButton.addActionListener(
                e -> CategoryPieChart.refreshChartPanel(chartPanel));

        dateReportButton.addActionListener(e -> showDateWiseReport());
        monthlyReportButton.addActionListener(e -> showMonthlyReport());
        searchButton.addActionListener(e -> searchExpenses());
        clearSearchButton.addActionListener(e -> clearSearch());
        exportButton.addActionListener(e -> exportExpenses());
        setBudgetButton.addActionListener(e -> setMonthlyBudget());
        budgetStatusButton.addActionListener(e -> showBudgetStatus());

        searchField.addActionListener(e -> searchExpenses());

        expenseTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFields();
            }
        });

        loadExpenses();
        updateBudgetStatusLabel();
    }

    private void openCalendar() {

        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("yyyy-MM-dd");

        try {
            if (!dateField.getText().trim().isEmpty()) {
                LocalDate currentDate =
                        LocalDate.parse(dateField.getText().trim());

                dateChooser.setDate(Date.valueOf(currentDate));

            } else {
                dateChooser.setDate(new java.util.Date());
            }

        } catch (Exception ex) {
            dateChooser.setDate(new java.util.Date());
        }

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        panel.add(new JLabel("Select Expense Date:"), BorderLayout.NORTH);
        panel.add(dateChooser, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Choose Date",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION
                && dateChooser.getDate() != null) {

            SimpleDateFormat formatter =
                    new SimpleDateFormat("yyyy-MM-dd");

            dateField.setText(formatter.format(dateChooser.getDate()));
        }
    }

    private void createBudgetTable() {

        String sql = "CREATE TABLE IF NOT EXISTS monthly_budgets ("
                + "budget_month CHAR(7) PRIMARY KEY, "
                + "budget_amount DECIMAL(10,2) NOT NULL)";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(sql);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Budget table error: " + ex.getMessage());
        }
    }

    private void setMonthlyBudget() {

        String input = JOptionPane.showInputDialog(
                this,
                "Enter monthly budget for " + YearMonth.now() + " (₹):"
        );

        if (input == null) {
            return;
        }

        try {
            BigDecimal budget = new BigDecimal(input.trim());

            if (budget.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Budget must be greater than zero.");
                return;
            }

            String sql = "INSERT INTO monthly_budgets "
                    + "(budget_month, budget_amount) VALUES (?, ?) "
                    + "ON DUPLICATE KEY UPDATE "
                    + "budget_amount = VALUES(budget_amount)";

            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, YearMonth.now().toString());
                statement.setBigDecimal(2, budget);
                statement.executeUpdate();

                updateBudgetStatusLabel();

                JOptionPane.showMessageDialog(this,
                        "Monthly budget saved successfully!");

                showBudgetStatus();
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid budget amount.");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Budget save error: " + ex.getMessage());
        }
    }

    private BigDecimal getCurrentMonthExpenses() throws SQLException {

        String sql = "SELECT COALESCE(SUM(amount), 0) AS total "
                + "FROM expenses WHERE YEAR(expense_date) = ? "
                + "AND MONTH(expense_date) = ?";

        LocalDate today = LocalDate.now();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, today.getYear());
            statement.setInt(2, today.getMonthValue());

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }
        }

        return BigDecimal.ZERO;
    }

    private BigDecimal getCurrentMonthBudget() throws SQLException {

        String sql = "SELECT budget_amount FROM monthly_budgets "
                + "WHERE budget_month = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, YearMonth.now().toString());

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("budget_amount");
                }
            }
        }

        return null;
    }

    private void updateBudgetStatusLabel() {

        try {
            BigDecimal budget = getCurrentMonthBudget();
            BigDecimal spent = getCurrentMonthExpenses();

            if (budget == null) {
                budgetLabel.setText("Monthly Budget: Not Set");
                return;
            }

            BigDecimal remaining = budget.subtract(spent);

            if (remaining.compareTo(BigDecimal.ZERO) < 0) {

                budgetLabel.setText(
                        "Budget Exceeded! Spent: ₹" + spent
                                + " | Budget: ₹" + budget
                );

            } else {

                budgetLabel.setText(
                        "Budget: ₹" + budget
                                + " | Spent: ₹" + spent
                                + " | Remaining: ₹" + remaining
                );
            }

        } catch (SQLException ex) {
            budgetLabel.setText("Unable to load budget status.");
        }
    }

    private void showBudgetStatus() {

        try {
            BigDecimal budget = getCurrentMonthBudget();
            BigDecimal spent = getCurrentMonthExpenses();

            if (budget == null) {
                JOptionPane.showMessageDialog(this,
                        "No budget set for " + YearMonth.now()
                                + ". Please set your monthly budget.");
                return;
            }

            BigDecimal remaining = budget.subtract(spent);

            String message = "MONTHLY BUDGET STATUS\n\n"
                    + "Month: " + YearMonth.now() + "\n"
                    + "Budget: ₹" + budget + "\n"
                    + "Total Spent: ₹" + spent + "\n";

            if (remaining.compareTo(BigDecimal.ZERO) < 0) {

                message += "Exceeded Amount: ₹" + remaining.abs()
                        + "\n\nYou have exceeded your monthly budget!";

            } else {

                message += "Remaining Budget: ₹" + remaining
                        + "\n\nYou are within your budget.";
            }

            JOptionPane.showMessageDialog(this,
                    message,
                    "Budget Status",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Budget status error: " + ex.getMessage());
        }
    }

    private void checkBudgetAlert() {

        updateBudgetStatusLabel();

        try {
            BigDecimal budget = getCurrentMonthBudget();

            if (budget == null) {
                return;
            }

            BigDecimal spent = getCurrentMonthExpenses();

            if (spent.compareTo(budget) > 0) {

                JOptionPane.showMessageDialog(this,
                        "Monthly budget exceeded!\n"
                                + "Budget: ₹" + budget + "\n"
                                + "Spent: ₹" + spent + "\n"
                                + "Exceeded: ₹" + spent.subtract(budget),
                        "Budget Alert",
                        JOptionPane.WARNING_MESSAGE);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Budget alert error: " + ex.getMessage());
        }
    }

    private void addExpense() {

        try {
            String title = titleField.getText().trim();
            String amountText = amountField.getText().trim();
            String category = categoryField.getText().trim();
            String dateText = dateField.getText().trim();

            if (title.isEmpty() || amountText.isEmpty()
                    || category.isEmpty() || dateText.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Please fill all fields.");
                return;
            }

            BigDecimal amount = new BigDecimal(amountText);
            LocalDate date = LocalDate.parse(dateText);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Amount must be greater than zero.");
                return;
            }

            String sql = "INSERT INTO expenses "
                    + "(title, amount, category, expense_date) "
                    + "VALUES (?, ?, ?, ?)";

            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, title);
                statement.setBigDecimal(2, amount);
                statement.setString(3, category);
                statement.setDate(4, Date.valueOf(date));

                statement.executeUpdate();

                loadExpenses();
                clearFields();
                checkBudgetAlert();

                JOptionPane.showMessageDialog(this,
                        "Expense added successfully!");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid amount.");

        } catch (java.time.format.DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter date in YYYY-MM-DD format.");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database error: " + ex.getMessage());
        }
    }

    private void loadExpenses() {

        DefaultTableModel model =
                (DefaultTableModel) expenseTable.getModel();

        model.setRowCount(0);

        String sql = "SELECT * FROM expenses ORDER BY expense_date DESC";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getBigDecimal("amount"),
                        rs.getString("category"),
                        rs.getDate("expense_date")
                });
            }

            updateTotal();
            updateBudgetStatusLabel();
            CategoryPieChart.refreshChartPanel(chartPanel);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load expenses: " + ex.getMessage());
        }
    }

    private void searchExpenses() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a title or category to search.");
            return;
        }

        DefaultTableModel model =
                (DefaultTableModel) expenseTable.getModel();

        model.setRowCount(0);

        String sql = "SELECT * FROM expenses "
                + "WHERE title LIKE ? OR category LIKE ? "
                + "ORDER BY expense_date DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, "%" + keyword + "%");
            statement.setString(2, "%" + keyword + "%");

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getBigDecimal("amount"),
                            rs.getString("category"),
                            rs.getDate("expense_date")
                    });
                }
            }

            updateTotal();

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                        "No matching expenses found.");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Search error: " + ex.getMessage());
        }
    }

    private void clearSearch() {

        searchField.setText("");
        loadExpenses();
        expenseTable.clearSelection();
    }

    private void exportExpenses() {

        JFileChooser fileChooser = new JFileChooser();

        fileChooser.setDialogTitle("Save Expense Report");
        fileChooser.setSelectedFile(new File("Expense_Report.csv"));

        int result = fileChooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = fileChooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        String sql = "SELECT * FROM expenses ORDER BY expense_date DESC";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql);
             PrintWriter writer = new PrintWriter(file, "UTF-8")) {

            writer.println("ID,Title,Amount,Category,Date");

            while (rs.next()) {

                writer.println(
                        rs.getInt("id") + ","
                                + csvValue(rs.getString("title")) + ","
                                + rs.getBigDecimal("amount") + ","
                                + csvValue(rs.getString("category")) + ","
                                + rs.getDate("expense_date")
                );
            }

            JOptionPane.showMessageDialog(this,
                    "Expenses exported successfully!\n"
                            + file.getAbsolutePath());

        } catch (SQLException | IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Export error: " + ex.getMessage());
        }
    }

    private String csvValue(String value) {

        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private void fillFields() {

        int selectedRow = expenseTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        titleField.setText(
                expenseTable.getValueAt(selectedRow, 1).toString());

        amountField.setText(
                expenseTable.getValueAt(selectedRow, 2).toString());

        categoryField.setText(
                expenseTable.getValueAt(selectedRow, 3).toString());

        dateField.setText(
                expenseTable.getValueAt(selectedRow, 4).toString());
    }

    private void editExpense() {

        int selectedRow = expenseTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an expense to edit.");
            return;
        }

        try {
            String title = titleField.getText().trim();
            String amountText = amountField.getText().trim();
            String category = categoryField.getText().trim();
            String dateText = dateField.getText().trim();

            if (title.isEmpty() || amountText.isEmpty()
                    || category.isEmpty() || dateText.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Please fill all fields.");
                return;
            }

            BigDecimal amount = new BigDecimal(amountText);
            LocalDate date = LocalDate.parse(dateText);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Amount must be greater than zero.");
                return;
            }

            int id = Integer.parseInt(
                    expenseTable.getValueAt(selectedRow, 0).toString());

            String sql = "UPDATE expenses SET title=?, amount=?, "
                    + "category=?, expense_date=? WHERE id=?";

            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, title);
                statement.setBigDecimal(2, amount);
                statement.setString(3, category);
                statement.setDate(4, Date.valueOf(date));
                statement.setInt(5, id);

                statement.executeUpdate();

                loadExpenses();
                clearFields();
                checkBudgetAlert();

                JOptionPane.showMessageDialog(this,
                        "Expense updated successfully!");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid amount.");

        } catch (java.time.format.DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter date in YYYY-MM-DD format.");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Update error: " + ex.getMessage());
        }
    }

    private void deleteExpense() {

        int selectedRow = expenseTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an expense to delete.");
            return;
        }

        int id = Integer.parseInt(
                expenseTable.getValueAt(selectedRow, 0).toString());

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this expense?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM expenses WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();

            loadExpenses();
            clearFields();
            checkBudgetAlert();

            JOptionPane.showMessageDialog(this,
                    "Expense deleted successfully!");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Delete error: " + ex.getMessage());
        }
    }

    private void clearFields() {

        titleField.setText("");
        amountField.setText("");
        categoryField.setText("");
        dateField.setText("");

        expenseTable.clearSelection();
    }

    private void updateTotal() {

        DefaultTableModel model =
                (DefaultTableModel) expenseTable.getModel();

        BigDecimal total = BigDecimal.ZERO;

        for (int i = 0; i < model.getRowCount(); i++) {

            total = total.add(
                    new BigDecimal(model.getValueAt(i, 2).toString())
            );
        }

        totalLabel.setText("Total Expenses: ₹" + total);
    }

    private void showDateWiseReport() {

        String sql = "SELECT expense_date, SUM(amount) AS total "
                + "FROM expenses GROUP BY expense_date "
                + "ORDER BY expense_date DESC";

        StringBuilder report = new StringBuilder();

        report.append("DATE-WISE EXPENSE REPORT\n\n");

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {

            boolean hasData = false;

            while (rs.next()) {

                hasData = true;

                report.append(rs.getDate("expense_date"))
                        .append(" : ₹")
                        .append(rs.getBigDecimal("total"))
                        .append("\n");
            }

            if (!hasData) {
                report.append("No expenses found.");
            }

            JOptionPane.showMessageDialog(this,
                    report.toString(),
                    "Date-wise Report",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Date report error: " + ex.getMessage());
        }
    }

    private void showMonthlyReport() {

        String sql = "SELECT YEAR(expense_date) AS expense_year, "
                + "MONTH(expense_date) AS expense_month, "
                + "SUM(amount) AS total FROM expenses "
                + "GROUP BY YEAR(expense_date), MONTH(expense_date) "
                + "ORDER BY expense_year DESC, expense_month DESC";

        StringBuilder report = new StringBuilder();

        report.append("MONTHLY EXPENSE REPORT\n\n");

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {

            boolean hasData = false;

            while (rs.next()) {

                hasData = true;

                int year = rs.getInt("expense_year");
                int month = rs.getInt("expense_month");

                report.append(String.format("%04d-%02d", year, month))
                        .append(" : ₹")
                        .append(rs.getBigDecimal("total"))
                        .append("\n");
            }

            if (!hasData) {
                report.append("No expenses found.");
            }

            JOptionPane.showMessageDialog(this,
                    report.toString(),
                    "Monthly Expense Report",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Monthly report error: " + ex.getMessage());
        }
    }
}