package com.roombooking.ui;

import com.roombooking.model.Customer;
import com.roombooking.model.Staff;
import com.roombooking.service.CustomerService;
import com.roombooking.config.ServiceRegistry;
import com.roombooking.util.ExportUtil;
import com.roombooking.util.ValidationUtil;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Customer Management CRUD.
 * Components: JTable, JTextField, JTextArea, JButton, JScrollPane.
 */
public class CustomerPanel extends JPanel {
    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerPanel.class);

    private final CustomerService customerService = ServiceRegistry.getCustomerService();
    private final BookingPanel bookingPanel;
    private final Staff staff;

    private final String[] COLS = {"ID", "Name", "Phone", "Email", "ID Card", "Registered"};
    private final DefaultTableModel tableModel = new DefaultTableModel(COLS, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    private final JTextField nameField       = new JTextField(20);
    private final JTextField phoneField      = new JTextField(20);
    private final JTextField emailField      = new JTextField(20);
    private final JTextField idCardField     = new JTextField(20);
    private final JTextArea  addressArea     = new JTextArea(3, 20);
    private final JTextField searchField     = new JTextField(20);

    private int selectedCustomerId = -1;

    public CustomerPanel(Staff staff, BookingPanel bookingPanel) {
        this.staff = staff;
        this.bookingPanel = bookingPanel;
        setLayout(new BorderLayout(16, 0));
        setBorder(new EmptyBorder(24, 24, 24, 24));
        add(buildLeft(),  BorderLayout.CENTER);
        add(buildRight(), BorderLayout.EAST);
        loadData(null);
    }

    private JPanel buildLeft() {
        JPanel p = new JPanel(new BorderLayout(0, 12));

        JLabel title = new JLabel("Customer Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton addBtn    = btn("+ New Customer", "#2563EB"); addBtn.addActionListener(e -> clearForm());
        JButton editBtn   = btn("✏ Edit",          "#16A34A"); editBtn.addActionListener(e -> loadSelected());
        JButton delBtn    = btn("🗑 Delete",        "#DC2626"); delBtn.addActionListener(e -> deleteSelected());
        JButton refBtn    = btn("↺ Refresh",       "#475569"); refBtn.addActionListener(e -> loadData(null));
        JButton exportBtn = btn("⬇ Export CSV",    "#0F766E");
        exportBtn.addActionListener(e -> ExportUtil.exportTableToCSV(table, "customers", CustomerPanel.this));

        searchField.setPreferredSize(new Dimension(160, 30));
        searchField.setToolTipText("Search by name, phone, email");
        searchField.putClientProperty("JTextField.placeholderText", "Search customers...");
        searchField.putClientProperty("JTextField.showClearButton", true);
        JButton searchBtn = btn("🔍 Search", "#0891B2");
        searchBtn.addActionListener(e -> loadData(searchField.getText().trim()));

        toolbar.add(addBtn); toolbar.add(editBtn); toolbar.add(delBtn); toolbar.add(refBtn);
        toolbar.add(exportBtn);
        toolbar.add(new JSeparator(SwingConstants.VERTICAL));
        toolbar.add(searchField); toolbar.add(searchBtn);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        com.roombooking.config.UIConstants.applyModernTableStyle(table);

        JPanel header = new JPanel(new BorderLayout());
        header.add(title, BorderLayout.WEST);
        header.add(toolbar, BorderLayout.SOUTH);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        p.add(header, BorderLayout.NORTH);
        p.add(scrollPane, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildRight() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createTitledBorder("Customer Details"));
        p.setPreferredSize(new Dimension(270, 0));

        addressArea.setLineWrap(true); addressArea.setWrapStyleWord(true);
        nameField.putClientProperty("JTextField.placeholderText", "e.g. John Doe");
        phoneField.putClientProperty("JTextField.placeholderText", "e.g. 08123456789");
        emailField.putClientProperty("JTextField.placeholderText", "e.g. john@example.com");
        idCardField.putClientProperty("JTextField.placeholderText", "e.g. 3271234567890");

        row(p, "Full Name *:", nameField);
        row(p, "Phone:",       phoneField);
        row(p, "Email:",       emailField);
        row(p, "ID Card No.:", idCardField);
        row(p, "Address:",     new JScrollPane(addressArea));

        JButton saveBtn = btn("💾 Save Customer", "#2563EB");
        saveBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        saveBtn.addActionListener(e -> saveCustomer());
        p.add(saveBtn);
        return p;
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        SwingWorker<List<Customer>, Void> w = new SwingWorker<>() {
            @Override protected List<Customer> doInBackground() {
                return keyword == null || keyword.isEmpty()
                    ? customerService.getAllCustomers()
                    : customerService.searchCustomers(keyword);
            }
            @Override protected void done() {
                try { get().forEach(c -> tableModel.addRow(new Object[]{
                    c.getId(), c.getName(), c.getPhone(), c.getEmail(),
                    c.getIdCardNumber(),
                    c.getCreatedAt() != null ? c.getCreatedAt().toLocalDate() : ""
                })); } catch (Exception ex) { 
                    LOGGER.error("Failed to load customer data", ex);
                    error(ex.getMessage()); 
                }
            }
        };
        w.execute();
    }

    private void loadSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { error("Select a customer"); return; }
        selectedCustomerId = (int) tableModel.getValueAt(row, 0);
        customerService.getCustomerById(selectedCustomerId).ifPresent(c -> {
            nameField.setText(c.getName());
            phoneField.setText(c.getPhone());
            emailField.setText(c.getEmail());
            idCardField.setText(c.getIdCardNumber());
            addressArea.setText(c.getAddress());
        });
    }

    private void saveCustomer() {
        String validationError = ValidationUtil.validateCustomer(
            nameField.getText().trim(),
            phoneField.getText().trim(),
            emailField.getText().trim()
        );
        if (validationError != null) { error(validationError); return; }

        Customer c = selectedCustomerId > 0
            ? customerService.getCustomerById(selectedCustomerId).orElse(new Customer())
            : new Customer();
            
        c.setName(nameField.getText().trim());
        c.setPhone(phoneField.getText().trim());
        c.setEmail(emailField.getText().trim());
        c.setIdCardNumber(idCardField.getText().trim());
        c.setAddress(addressArea.getText().trim());

        try {
            if (selectedCustomerId > 0) customerService.updateCustomer(c);
            else                        customerService.saveCustomer(c);
            JOptionPane.showMessageDialog(this, "Customer saved!");
            clearForm(); loadData(null);
            bookingPanel.refreshCustomerCombo();
        } catch (Exception ex) { 
            LOGGER.error("Failed to save customer", ex);
            error("Save failed: " + ex.getMessage()); 
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { error("Select a customer"); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete " + tableModel.getValueAt(row, 1) + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try { 
                customerService.deleteCustomer(id); 
                loadData(null); 
                bookingPanel.refreshCustomerCombo();
            } catch (Exception ex) { 
                LOGGER.error("Failed to delete customer ID: {}", id, ex);
                error("Delete failed: " + ex.getMessage()); 
            }
        }
    }

    private void clearForm() {
        selectedCustomerId = -1;
        nameField.setText(""); phoneField.setText(""); emailField.setText("");
        idCardField.setText(""); addressArea.setText("");
    }

    private void row(JPanel p, String lbl, JComponent field) {
        JLabel l = new JLabel(lbl);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE,
            field instanceof JScrollPane ? 65 : 32));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(2)); p.add(field); p.add(Box.createVerticalStrut(8));
    }

    private JButton btn(String text, String color) {
        JButton b = new JButton(text);
        b.setBackground(Color.decode(color)); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
