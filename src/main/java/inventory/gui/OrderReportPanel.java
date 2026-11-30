package inventory.gui;

import inventory.model.StockOrder;
import inventory.service.StockReportService;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class OrderReportPanel extends JPanel implements ActionListener {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField prodIdField, qtyField, costField;
    private JButton orderButton, refreshButton;
    private StockReportService reportService;

    public OrderReportPanel() {
        reportService = new StockReportService();
        setLayout(null); // Pure absolute layout
        setBounds(0, 0, 950, 620);
        setBackground(new Color(244, 246, 249));

        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 13);
        Font btnFont = new Font("Segoe UI", Font.BOLD, 12);

        Border fieldBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)
        );

        tableModel = new DefaultTableModel(new String[]{"Order ID", "Product ID", "Quantity", "Total Cost ($)", "Order Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(25, 20, 895, 290);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane);

        JLabel lblProdId = new JLabel("Product ID:");
        lblProdId.setBounds(25, 340, 100, 28);
        lblProdId.setFont(labelFont);
        lblProdId.setForeground(new Color(31, 41, 55));
        add(lblProdId);

        prodIdField = new JTextField();
        prodIdField.setBounds(135, 340, 285, 28);
        styleTextField(prodIdField, fieldFont, fieldBorder);
        add(prodIdField);

        JLabel lblQty = new JLabel("Quantity:");
        lblQty.setBounds(485, 340, 100, 28);
        lblQty.setFont(labelFont);
        lblQty.setForeground(new Color(31, 41, 55));
        add(lblQty);

        qtyField = new JTextField();
        qtyField.setBounds(595, 340, 285, 28);
        styleTextField(qtyField, fieldFont, fieldBorder);
        add(qtyField);

        JLabel lblCost = new JLabel("Total Cost ($):");
        lblCost.setBounds(25, 385, 100, 28);
        lblCost.setFont(labelFont);
        lblCost.setForeground(new Color(31, 41, 55));
        add(lblCost);

        costField = new JTextField();
        costField.setBounds(135, 385, 285, 28);
        styleTextField(costField, fieldFont, fieldBorder);
        add(costField);

        orderButton = new JButton("Place Stock Order");
        orderButton.setBounds(25, 445, 180, 36);
        styleButton(orderButton, new Color(16, 185, 129), btnFont);
        orderButton.addActionListener(this);
        add(orderButton);

        refreshButton = new JButton("Refresh Report");
        refreshButton.setBounds(220, 445, 170, 36);
        styleButton(refreshButton, new Color(37, 99, 235), btnFont);
        refreshButton.addActionListener(this);
        add(refreshButton);

        refreshTable();
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(28);
        t.setGridColor(new Color(226, 232, 240));
        t.setSelectionBackground(new Color(219, 234, 254));
        t.setSelectionForeground(new Color(30, 58, 138));
        t.setShowVerticalLines(false);

        JTableHeader header = t.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(30, 41, 59));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 32));
    }

    private void styleTextField(JTextField field, Font font, Border border) {
        field.setFont(font);
        field.setBackground(Color.WHITE);
        field.setForeground(new Color(15, 23, 42));
        field.setBorder(border);
    }

    private void styleButton(JButton btn, Color bg, Font font) {
        btn.setFont(font);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        try {
            List<StockOrder> orders = reportService.getAllOrders();
            for (StockOrder o : orders) {
                tableModel.addRow(new Object[]{o.getOrderId(), o.getProductId(), o.getQuantity(), o.getTotalCost(), o.getOrderDate()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading orders: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == orderButton) {
            String prodId = prodIdField.getText().trim();
            String qtyStr = qtyField.getText().trim();
            String costStr = costField.getText().trim();

            if (prodId.isEmpty() || qtyStr.isEmpty() || costStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all missing fields (Product ID, Quantity, Total Cost).", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int quantity = Integer.parseInt(qtyStr);
                double totalCost = Double.parseDouble(costStr);

                StockOrder order = new StockOrder(
                        0,
                        prodId,
                        quantity,
                        totalCost,
                        LocalDate.now().toString()
                );
                reportService.placeOrder(order);
                refreshTable();
                prodIdField.setText("");
                qtyField.setText("");
                costField.setText("");
                JOptionPane.showMessageDialog(this, "Stock order placed & inventory updated successfully.");
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Quantity must be an integer and Total Cost must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error placing order: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == refreshButton) {
            refreshTable();
        }
    }
}