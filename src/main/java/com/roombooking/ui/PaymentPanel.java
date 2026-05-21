package com.roombooking.ui;

import com.roombooking.model.Payment;
import com.roombooking.model.Staff;
import com.roombooking.service.BookingService;
import com.roombooking.config.ServiceRegistry;
import com.roombooking.util.ExportUtil;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Payment history viewer per booking.
 * Components: JTable, JTextField (booking ID lookup), JButton, JLabel, JScrollPane.
 */
public class PaymentPanel extends JPanel {

    private final BookingService service = ServiceRegistry.getBookingService();
    private final Staff staff;

    private final String[] COLS = {"ID", "Booking", "Customer", "Amount (Rp)", "Method", "Status", "Ref. No.", "Date"};
    private final DefaultTableModel tableModel = new DefaultTableModel(COLS, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable     table        = new JTable(tableModel);
    private final JTextField searchField  = new JTextField(15);
    private final JLabel     summaryLabel   = new JLabel("Total (Filtered): Rp 0");
    private final JLabel     totalRevLabel  = new JLabel("Loading...");

    public PaymentPanel(Staff staff) {
        this.staff = staff;
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        com.roombooking.config.UIConstants.applyModernTableStyle(table);
        
        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(24, 24, 24, 24));
        add(buildHeader(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        
        refreshData();
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout(0, 8));

        JLabel title = new JLabel("Payment Records");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel lookup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        lookup.add(new JLabel("Search:"));
        searchField.putClientProperty("JTextField.placeholderText", "Booking code or name...");
        searchField.putClientProperty("JTextField.showClearButton", true);
        lookup.add(searchField);
        JButton searchBtn = btn("🔍 Search", "#0891B2");
        searchBtn.addActionListener(e -> loadPayments(searchField.getText().trim()));
        lookup.add(searchBtn);
        
        JButton refreshBtn = btn("↺ Refresh", "#475569");
        refreshBtn.addActionListener(e -> refreshData());
        lookup.add(refreshBtn);

        JButton exportBtn = btn("⬇ Export CSV", "#0F766E");
        exportBtn.addActionListener(e -> ExportUtil.exportTableToCSV(table, "payments", PaymentPanel.this));
        lookup.add(exportBtn);
        lookup.add(Box.createHorizontalStrut(24));
        lookup.add(summaryLabel);
        summaryLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        p.add(title,  BorderLayout.WEST);
        p.add(lookup, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBorder(BorderFactory.createTitledBorder("Revenue Summary"));
        p.add(new JLabel("Total Completed Revenue (All Time):  "));
        totalRevLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalRevLabel.setForeground(new Color(22, 163, 74));
        p.add(totalRevLabel);
        return p;
    }

    public void refreshData() {
        searchField.setText("");
        loadPayments("");
        loadTotalRevenue();
    }

    private void loadPayments(String keyword) {
        SwingWorker<List<Payment>, Void> w = new SwingWorker<>() {
            @Override protected List<Payment> doInBackground() {
                if (keyword == null || keyword.isEmpty()) {
                    return service.getAllPayments();
                } else {
                    return service.searchPayments(keyword);
                }
            }
            @Override protected void done() {
                try {
                    tableModel.setRowCount(0);
                    double total = 0;
                    for (Payment p : get()) {
                        String bookingStr = p.getBooking() != null ? p.getBooking().getBookingCode() : "-";
                        String custStr = (p.getBooking() != null && p.getBooking().getCustomer() != null) 
                                ? p.getBooking().getCustomer().getName() : "-";

                        tableModel.addRow(new Object[]{
                            p.getId(),
                            bookingStr,
                            custStr,
                            String.format("%,.0f", p.getAmount()),
                            p.getPaymentMethod().name(),
                            p.getStatus(),
                            p.getReferenceNumber(),
                            p.getPaymentDate() != null ? p.getPaymentDate().toLocalDate() : ""
                        });
                        if ("COMPLETED".equals(p.getStatus())) total += p.getAmount().doubleValue();
                    }
                    summaryLabel.setText(String.format("Total (Filtered): Rp %,.0f", total));
                } catch (Exception ex) { error(ex.getMessage()); }
            }
        };
        w.execute();
    }
    private void loadTotalRevenue() {
        SwingWorker<java.math.BigDecimal, Void> w = new SwingWorker<>() {
            @Override protected java.math.BigDecimal doInBackground() { return service.getTotalRevenue(); }
            @Override protected void done() {
                try { totalRevLabel.setText("Rp " + String.format("%,.0f", get())); }
                catch (Exception e) { totalRevLabel.setText("Error"); }
            }
        };
        w.execute();
    }

    private JButton btn(String t, String c) {
        JButton b = new JButton(t);
        b.setBackground(Color.decode(c)); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}