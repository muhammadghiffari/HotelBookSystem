package com.roombooking.ui;

import com.roombooking.exception.BookingNotFoundException;
import com.roombooking.exception.InvalidBookingStateException;
import com.roombooking.exception.InvalidDateRangeException;
import com.roombooking.model.*;
import com.roombooking.model.enums.BookingStatus;
import com.roombooking.service.BookingService;
import com.roombooking.service.RoomService;
import com.roombooking.config.ServiceRegistry;
import com.roombooking.config.UIConstants;
import com.roombooking.util.DateUtil;
import com.roombooking.util.ExportUtil;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BookingPanel extends JPanel {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookingPanel.class);

    private final BookingService bookingService = ServiceRegistry.getBookingService();
    private final RoomService    roomService    = ServiceRegistry.getRoomService();
    private final Staff          staff;

    private final String[] COLS = {"ID", "Code", "Customer", "Room", "Check-in", "Check-out", "Nights", "Total (Rp)", "Status"};
    private final DefaultTableModel tableModel = new DefaultTableModel(COLS, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    private final JComboBox<Customer> customerCombo = new JComboBox<>();
    private final JComboBox<Room>     roomCombo     = new JComboBox<>();
    private final JSpinner            checkinSpinner;
    private final JSpinner            checkoutSpinner;
    private final JTextField          pricePreview  = new JTextField("0");
    private final JTextArea           notesArea     = new JTextArea(3, 20);
    private final JTextField          searchField   = new JTextField(15);

    private final ButtonGroup  filterGroup  = new ButtonGroup();
    private final JRadioButton rbAll        = new JRadioButton("All", true);
    private final JRadioButton rbPending    = new JRadioButton("Pending");
    private final JRadioButton rbConfirmed  = new JRadioButton("Confirmed");
    private final JRadioButton rbCheckedIn  = new JRadioButton("Checked In");

    // Track whether we're editing an existing booking
    private int editingBookingId = -1;
    private final JButton bookBtn = new JButton("\ud83d\udccb Create Booking");

    public BookingPanel(Staff staff) {
        this.staff = staff;

        checkinSpinner  = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
        checkoutSpinner = new JSpinner(new SpinnerDateModel(
            new Date(System.currentTimeMillis() + 86400_000L), null, null, Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor de1 = new JSpinner.DateEditor(checkinSpinner,  "dd/MM/yyyy");
        JSpinner.DateEditor de2 = new JSpinner.DateEditor(checkoutSpinner, "dd/MM/yyyy");
        checkinSpinner.setEditor(de1);
        checkoutSpinner.setEditor(de2);

        setLayout(new BorderLayout(16, 0));
        setBorder(new EmptyBorder(24, 24, 24, 24));
        add(buildLeft(),  BorderLayout.CENTER);
        add(buildRight(), BorderLayout.EAST);

        loadCustomers();
        loadRooms();
        loadData();

        checkinSpinner.addChangeListener(e  -> computePrice());
        checkoutSpinner.addChangeListener(e -> computePrice());
        roomCombo.addActionListener(e       -> computePrice());

        checkinSpinner.addChangeListener(e  -> computePrice());
        checkoutSpinner.addChangeListener(e -> computePrice());
        roomCombo.addActionListener(e       -> computePrice());
    }

    public void refreshAll() {
        refreshCustomerCombo();
        refreshRoomCombo();
        loadData();
    }

    public void refreshRoomCombo() {
        SwingWorker<List<Room>, Void> w = new SwingWorker<>() {
            @Override protected List<Room> doInBackground() {
                return roomService.getAllRooms().stream()
                    .filter(r -> r.getStatus().name().equals("AVAILABLE"))
                    .toList();
            }
            @Override protected void done() {
                try {
                    Room selected = (Room) roomCombo.getSelectedItem();
                    roomCombo.removeAllItems();
                    for (Room r : get()) roomCombo.addItem(r);
                    if (selected != null) {
                        for (int i = 0; i < roomCombo.getItemCount(); i++) {
                            if (roomCombo.getItemAt(i).getId() == selected.getId()) {
                                roomCombo.setSelectedIndex(i); break;
                            }
                        }
                    }
                } catch (Exception ex) { LOGGER.error("Refresh rooms failed", ex); }
            }
        };
        w.execute();
    }

    public void refreshCustomerCombo() {
        SwingWorker<List<Customer>, Void> w = new SwingWorker<>() {
            @Override protected List<Customer> doInBackground() { return bookingService.getAllCustomers(); }
            @Override protected void done() {
                try {
                    Customer selected = (Customer) customerCombo.getSelectedItem();
                    customerCombo.removeAllItems();
                    for (Customer c : get()) customerCombo.addItem(c);
                    if (selected != null) {
                        for (int i = 0; i < customerCombo.getItemCount(); i++) {
                            if (customerCombo.getItemAt(i).getId() == selected.getId()) {
                                customerCombo.setSelectedIndex(i); break;
                            }
                        }
                    }
                } catch (Exception ex) { LOGGER.error("Refresh customers failed", ex); }
            }
        };
        w.execute();
    }

    private JPanel buildLeft() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        JLabel title = new JLabel("Booking Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filterBar.add(new JLabel("Filter:"));
        for (JRadioButton rb : new JRadioButton[]{rbAll, rbPending, rbConfirmed, rbCheckedIn}) {
            filterGroup.add(rb); filterBar.add(rb);
            rb.addActionListener(e -> applyFilter());
        }
        filterBar.add(Box.createHorizontalStrut(16));
        filterBar.add(new JLabel("Search:"));
        searchField.putClientProperty("JTextField.placeholderText", "Search customer...");
        searchField.putClientProperty("JTextField.showClearButton", true);
        filterBar.add(searchField);
        JButton searchBtn = btn("\ud83d\udd0d", "#0891B2");
        searchBtn.addActionListener(e -> searchBookings());
        filterBar.add(searchBtn);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton editBtn = btn("\u270f\ufe0f Edit",      "#0D9488"); editBtn.addActionListener(e -> loadSelectedToForm());
        JButton ciBtn   = btn("\u2705 Check-In",  "#16A34A"); ciBtn.addActionListener(e  -> doCheckIn());
        JButton coBtn   = btn("\ud83d\udeaa Check-Out", "#7C3AED"); coBtn.addActionListener(e  -> doCheckOut());
        JButton canBtn  = btn("\u274c Cancel",     "#DC2626"); canBtn.addActionListener(e -> doCancel());
        JButton delBtn  = btn("\ud83d\uddd1 Delete",    "#475569"); delBtn.addActionListener(e -> doDelete());
        JButton refBtn  = btn("\u21ba Refresh",   "#475569"); refBtn.addActionListener(e -> loadData());
        JButton expBtn  = btn("\u2b07 Export CSV", "#0F766E"); expBtn.addActionListener(e -> ExportUtil.exportTableToCSV(table, "bookings", BookingPanel.this));
        toolbar.add(editBtn); toolbar.add(ciBtn); toolbar.add(coBtn); toolbar.add(canBtn);
        toolbar.add(delBtn); toolbar.add(refBtn); toolbar.add(expBtn);

        UIConstants.applyModernTableStyle(table);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel topArea = new JPanel(new BorderLayout(0, 4));
        topArea.add(title,     BorderLayout.NORTH);
        topArea.add(filterBar, BorderLayout.CENTER);
        topArea.add(toolbar,   BorderLayout.SOUTH);

        p.add(topArea,                BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildRight() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createTitledBorder("New Booking"));
        p.setPreferredSize(new Dimension(260, 0));

        notesArea.setLineWrap(true); notesArea.setWrapStyleWord(true);
        pricePreview.setEditable(false);

        row(p, "Customer:",   customerCombo);
        row(p, "Room:",       roomCombo);
        row(p, "Check-in:",   checkinSpinner);
        row(p, "Check-out:",  checkoutSpinner);
        row(p, "Total (Rp):", pricePreview);
        row(p, "Notes:",      new JScrollPane(notesArea));

        bookBtn.setBackground(Color.decode("#2563EB"));
        bookBtn.setForeground(Color.WHITE);
        bookBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        bookBtn.setBorderPainted(false); bookBtn.setFocusPainted(false);
        bookBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bookBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        bookBtn.addActionListener(e -> saveBooking());
        p.add(bookBtn);

        p.add(Box.createVerticalStrut(4));

        JButton clearBtn = btn("\u21ba Clear / New", "#475569");
        clearBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        clearBtn.addActionListener(e -> clearForm());
        p.add(clearBtn);

        return p;
    }

    private void loadData() {
        tableModel.setRowCount(0);
        SwingWorker<List<Booking>, Void> w = new SwingWorker<>() {
            @Override protected List<Booking> doInBackground() { return bookingService.getAllBookings(); }
            @Override protected void done() {
                try { get().forEach(b -> tableModel.addRow(new Object[]{
                    b.getId(), b.getBookingCode(),
                    b.getCustomer().getName(),
                    b.getRoom().getRoomNumber() + " " + b.getRoom().getRoomType().getTypeName(),
                    DateUtil.format(b.getCheckinDate()),
                    DateUtil.format(b.getCheckoutDate()),
                    b.getNights(),
                    String.format("%,.0f", b.getTotalPrice()),
                    b.getStatus().name()
                })); } catch (Exception ex) { error(ex.getMessage()); }
            }
        };
        w.execute();
    }

    private void loadCustomers() {
        bookingService.getAllCustomers().forEach(customerCombo::addItem);
    }

    private void loadRooms() {
        roomService.getAllRooms().stream()
            .filter(r -> r.getStatus().name().equals("AVAILABLE"))
            .forEach(roomCombo::addItem);
    }

    private void applyFilter() {
        tableModel.setRowCount(0);
        List<Booking> list;
        if      (rbPending.isSelected())   list = bookingService.getByStatus(BookingStatus.PENDING);
        else if (rbConfirmed.isSelected()) list = bookingService.getByStatus(BookingStatus.CONFIRMED);
        else if (rbCheckedIn.isSelected()) list = bookingService.getByStatus(BookingStatus.CHECKED_IN);
        else                               list = bookingService.getAllBookings();

        list.forEach(b -> tableModel.addRow(new Object[]{
            b.getId(), b.getBookingCode(), b.getCustomer().getName(),
            b.getRoom().getRoomNumber(), DateUtil.format(b.getCheckinDate()),
            DateUtil.format(b.getCheckoutDate()), b.getNights(),
            String.format("%,.0f", b.getTotalPrice()), b.getStatus().name()
        }));
    }

    private void searchBookings() {
        String kw = searchField.getText().trim();
        if (kw.isEmpty()) { loadData(); return; }
        tableModel.setRowCount(0);
        bookingService.searchByCustomer(kw).forEach(b -> tableModel.addRow(new Object[]{
            b.getId(), b.getBookingCode(), b.getCustomer().getName(),
            b.getRoom().getRoomNumber(), DateUtil.format(b.getCheckinDate()),
            DateUtil.format(b.getCheckoutDate()), b.getNights(),
            String.format("%,.0f", b.getTotalPrice()), b.getStatus().name()
        }));
    }

    private void computePrice() {
        Room room = (Room) roomCombo.getSelectedItem();
        if (room == null) return;
        Date ci = (Date) checkinSpinner.getValue();
        Date co = (Date) checkoutSpinner.getValue();
        if (ci == null || co == null) return;
        LocalDate ciL = ci.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        LocalDate coL = co.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        long nights = ChronoUnit.DAYS.between(ciL, coL);
        if (nights <= 0) { pricePreview.setText("Invalid dates"); return; }
        BigDecimal total = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));
        pricePreview.setText(String.format("%,.0f  (%d night%s)", total, nights, nights > 1 ? "s" : ""));
    }

    // ── Edit: Load a selected booking into the right-side form ──────────────
    private void loadSelectedToForm() {
        int row = table.getSelectedRow();
        if (row < 0) { error("Select a booking first"); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        String status = (String) tableModel.getValueAt(row, 8);

        // Only PENDING or CONFIRMED bookings can be edited
        if (!"PENDING".equals(status) && !"CONFIRMED".equals(status)) {
            error("Only PENDING or CONFIRMED bookings can be edited.");
            return;
        }

        // Find the full booking object
        List<Booking> all = bookingService.getAllBookings();
        Booking found = null;
        for (Booking b : all) { if (b.getId() == id) { found = b; break; } }
        if (found == null) { error("Booking not found"); return; }

        editingBookingId = found.getId();

        // Select customer in combo
        for (int i = 0; i < customerCombo.getItemCount(); i++) {
            if (customerCombo.getItemAt(i).getId() == found.getCustomer().getId()) {
                customerCombo.setSelectedIndex(i); break;
            }
        }

        // Add the current room to combo if not present (it might be RESERVED now)
        Room currentRoom = found.getRoom();
        boolean roomFound = false;
        for (int i = 0; i < roomCombo.getItemCount(); i++) {
            if (roomCombo.getItemAt(i).getId() == currentRoom.getId()) {
                roomCombo.setSelectedIndex(i); roomFound = true; break;
            }
        }
        if (!roomFound) {
            roomCombo.addItem(currentRoom);
            roomCombo.setSelectedItem(currentRoom);
        }

        // Set dates
        checkinSpinner.setValue(java.sql.Date.valueOf(found.getCheckinDate()));
        checkoutSpinner.setValue(java.sql.Date.valueOf(found.getCheckoutDate()));

        notesArea.setText(found.getNotes() != null ? found.getNotes() : "");

        bookBtn.setText("\ud83d\udcbe Update Booking");
        bookBtn.setBackground(Color.decode("#0D9488"));

        computePrice();
    }

    private void clearForm() {
        editingBookingId = -1;
        notesArea.setText("");
        checkinSpinner.setValue(new Date());
        checkoutSpinner.setValue(new Date(System.currentTimeMillis() + 86400_000L));
        bookBtn.setText("\ud83d\udccb Create Booking");
        bookBtn.setBackground(Color.decode("#2563EB"));
        roomCombo.removeAllItems();
        loadRooms();
    }

    // ── Save: Create or Update ──────────────────────────────────────────────
    private void saveBooking() {
        if (editingBookingId > 0) {
            updateBooking();
        } else {
            createBooking();
        }
    }

    private void createBooking() {
        Customer customer = (Customer) customerCombo.getSelectedItem();
        Room room         = (Room)     roomCombo.getSelectedItem();
        if (customer == null || room == null) { error("Select customer and room"); return; }

        Date ci = (Date) checkinSpinner.getValue();
        Date co = (Date) checkoutSpinner.getValue();
        LocalDate ciL = ci.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        LocalDate coL = co.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();

        try {
            Booking b = bookingService.createBooking(room, customer, ciL, coL, notesArea.getText(), staff);
            JOptionPane.showMessageDialog(this,
                "Booking created!\nCode: " + b.getBookingCode() +
                "\nTotal: Rp " + String.format("%,.0f", b.getTotalPrice()));
            clearForm();
            loadData();
        } catch (InvalidDateRangeException ex) {
            error("Date Error: " + ex.getMessage());
        } catch (Exception ex) {
            LOGGER.error("Create booking failed", ex);
            error("System Error: " + ex.getMessage());
        }
    }

    private void updateBooking() {
        Customer customer = (Customer) customerCombo.getSelectedItem();
        Room room         = (Room)     roomCombo.getSelectedItem();
        if (customer == null || room == null) { error("Select customer and room"); return; }

        Date ci = (Date) checkinSpinner.getValue();
        Date co = (Date) checkoutSpinner.getValue();
        LocalDate ciL = ci.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        LocalDate coL = co.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();

        if (!ciL.isBefore(coL)) { error("Checkout date must be after check-in date"); return; }

        long nights = ChronoUnit.DAYS.between(ciL, coL);
        BigDecimal total = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));

        Booking booking = new Booking();
        booking.setId(editingBookingId);
        booking.setRoom(room);
        booking.setCustomer(customer);
        booking.setCheckinDate(ciL);
        booking.setCheckoutDate(coL);
        booking.setTotalPrice(total);
        booking.setNotes(notesArea.getText());
        // Retain CONFIRMED status during update
        booking.setStatus(BookingStatus.CONFIRMED);

        try {
            bookingService.updateBooking(booking);
            JOptionPane.showMessageDialog(this,
                "Booking updated!\nTotal: Rp " + String.format("%,.0f", total));
            clearForm();
            loadData();
        } catch (Exception ex) {
            LOGGER.error("Update booking failed", ex);
            error("Update Error: " + ex.getMessage());
        }
    }

    private void doCheckIn() {
        int id = getSelectedId(); if (id < 0) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Confirm check-in?", "Check-In", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                bookingService.checkIn(id); loadData();
            } catch (BookingNotFoundException | InvalidBookingStateException ex) {
                error(ex.getMessage());
            } catch (Exception ex) {
                LOGGER.error("Check-in failed", ex);
                error("System Error: " + ex.getMessage());
            }
        }
    }

    private void doCheckOut() {
        int id = getSelectedId(); if (id < 0) return;
        String[] methods = {"CASH", "CREDIT_CARD", "DEBIT_CARD", "TRANSFER"};
        JComboBox<String> methodBox = new JComboBox<>(methods);
        JTextField refField = new JTextField(15);
        JPanel dlg = new JPanel(new GridLayout(2, 2, 8, 8));
        dlg.add(new JLabel("Payment Method:")); dlg.add(methodBox);
        dlg.add(new JLabel("Reference No.:")); dlg.add(refField);
        int result = JOptionPane.showConfirmDialog(this, dlg, "Process Check-Out", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                bookingService.checkOut(id,
                    com.roombooking.model.enums.PaymentMethod.valueOf((String) methodBox.getSelectedItem()),
                    refField.getText(), staff);
                JOptionPane.showMessageDialog(this, "Check-out completed. Payment recorded.");
                loadData();
            } catch (BookingNotFoundException | InvalidBookingStateException ex) {
                error(ex.getMessage());
            } catch (Exception ex) {
                LOGGER.error("Check-out failed", ex);
                error("System Error: " + ex.getMessage());
            }
        }
    }

    private void doCancel() {
        int id = getSelectedId(); if (id < 0) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Cancel this booking?", "Cancel", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                bookingService.cancelBooking(id); loadData();
            } catch (BookingNotFoundException | InvalidBookingStateException ex) {
                error(ex.getMessage());
            } catch (Exception ex) {
                LOGGER.error("Cancellation failed", ex);
                error("System Error: " + ex.getMessage());
            }
        }
    }

    private void doDelete() {
        int id = getSelectedId(); if (id < 0) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Permanently delete booking?", "Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try { bookingService.deleteBooking(id); loadData(); }
            catch (Exception ex) { error(ex.getMessage()); }
        }
    }

    private int getSelectedId() {
        int row = table.getSelectedRow();
        if (row < 0) { error("Select a booking first"); return -1; }
        return (int) tableModel.getValueAt(row, 0);
    }

    private void row(JPanel p, String lbl, JComponent field) {
        JLabel l = new JLabel(lbl);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE,
            field instanceof JScrollPane ? 65 : 34));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(2)); p.add(field); p.add(Box.createVerticalStrut(8));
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
