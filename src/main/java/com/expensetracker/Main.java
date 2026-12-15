
package com.expensetracker;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            ExpenseTrackerUI ui = new ExpenseTrackerUI();
            ui.setVisible(true);
        });
    }
}
