
package com.expensetracker;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class CategoryPieChart {

    private static class CategoryData {
        String category;
        BigDecimal amount;

        CategoryData(String category, BigDecimal amount) {
            this.category = category;
            this.amount = amount;
        }
    }

    private static class ChartPanel extends JPanel {

        private List<CategoryData> chartData = new ArrayList<>();
        private BigDecimal grandTotal = BigDecimal.ZERO;

        private final Color[] colors = {
            new Color(52, 152, 219),
            new Color(46, 204, 113),
            new Color(241, 196, 15),
            new Color(231, 76, 60),
            new Color(155, 89, 182),
            new Color(230, 126, 34),
            new Color(26, 188, 156),
            new Color(127, 140, 141)
        };

        ChartPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(720, 300));
            setBorder(BorderFactory.createTitledBorder(
                    "Category-wise Expense Summary"));
        }

        void updateData(List<CategoryData> data, BigDecimal total) {
            chartData = data;
            grandTotal = total;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            if (chartData.isEmpty()
                    || grandTotal.compareTo(BigDecimal.ZERO) == 0) {
                g2.setFont(new Font("Arial", Font.PLAIN, 16));
                g2.drawString("No expense data available.", 30, 60);
                return;
            }

            int x = 25;
            int y = 25;
            int size = 220;

            double startAngle = 90;

            for (int i = 0; i < chartData.size(); i++) {

                double percentage = chartData.get(i).amount.doubleValue()
                        / grandTotal.doubleValue();

                double angle = percentage * 360;

                g2.setColor(colors[i % colors.length]);

                Arc2D.Double arc = new Arc2D.Double(
                        x, y, size, size,
                        startAngle, angle, Arc2D.PIE);

                g2.fill(arc);
                startAngle += angle;
            }

            int legendY = 45;

            for (int i = 0; i < chartData.size(); i++) {

                g2.setColor(colors[i % colors.length]);
                g2.fillRect(280, legendY, 16, 16);

                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.PLAIN, 13));

                double percentage = chartData.get(i).amount.doubleValue()
                        / grandTotal.doubleValue() * 100;

                String text = chartData.get(i).category
                        + " - ₹" + chartData.get(i).amount
                        + String.format(" (%.1f%%)", percentage);

                g2.drawString(text, 305, legendY + 13);

                legendY += 27;
            }

            g2.setFont(new Font("Arial", Font.BOLD, 15));
            g2.drawString("Total: ₹" + grandTotal, 280, legendY + 15);
        }
    }

    public static JPanel createChartPanel() {
        ChartPanel panel = new ChartPanel();
        refreshChartPanel(panel);
        return panel;
    }

    public static void refreshChartPanel(JPanel panel) {

        if (!(panel instanceof ChartPanel)) {
            return;
        }

        List<CategoryData> data = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        String sql = "SELECT category, SUM(amount) AS total "
                + "FROM expenses GROUP BY category ORDER BY category";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {

            while (rs.next()) {
                BigDecimal amount = rs.getBigDecimal("total");

                data.add(new CategoryData(
                        rs.getString("category"), amount));

                total = total.add(amount);
            }

            ((ChartPanel) panel).updateData(data, total);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(panel,
                    "Chart error: " + ex.getMessage());
        }
    }
}
