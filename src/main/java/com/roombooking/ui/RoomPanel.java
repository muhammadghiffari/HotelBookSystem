package com.roombooking.ui;

import com.roombooking.model.Room;
import com.roombooking.model.RoomType;
import com.roombooking.model.Staff;
import com.roombooking.model.enums.RoomStatus;
import com.roombooking.service.RoomService;
import com.roombooking.config.ServiceRegistry;
import com.roombooking.util.ExportUtil;
import com.roombooking.util.ValidationUtil;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * Room Management CRUD panel.
 * Components: JTable, JTextField, JComboBox, JSpinner,
 *             JTextArea, JButton, JScrollPane, JCheckBox (amenities)
 */
public class RoomPanel extends JPanel {

    private final RoomService  roomService = ServiceRegistry.getRoomService();
    private final Staff        staff;

    // ── Table ───────────────────────────────────────────────────────────────────
    private final String[]         COLS     = {"ID", "Room No.", "Type", "Floor", "Capacity", "Price/Night", "Status"};
    private final DefaultTableModel tableModel = new DefaultTableModel(COLS, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    // ── Form fields ─────────────────────────────────────────────────────────────
    private final JTextField  roomNumberField   = new JTextField(10);
    private final JComboBox<RoomType>   typeCombo  = new JComboBox<>();
    private final JSpinner    floorSpinner      = new JSpinner(new SpinnerNumberModel(1,1,50,1));
    private final JSpinner    capacitySpinner   = new JSpinner(new SpinnerNumberModel(2,1,10,1));
    private final JTextField  priceField        = new JTextField(10);
    private final JComboBox<RoomStatus> statusCombo = new JComboBox<>(RoomStatus.values());
    private final JTextArea   descArea          = new JTextArea(3, 20);
    private final JCheckBox   acBox             = new JCheckBox("AC");
    private final JCheckBox   wifiBox           = new JCheckBox("WiFi");
    private final JCheckBox   tvBox             = new JCheckBox("TV");
    private final JCheckBox   breakfastBox      = new JCheckBox("Breakfast");

    private int selectedRoomId = -1;

    public RoomPanel(Staff staff) {
        this.staff = staff;
        setLayout(new BorderLayout(16, 0));
        setBorder(new EmptyBorder(24, 24, 24, 24));

        add(buildLeft(),  BorderLayout.CENTER);
        add(buildRight(), BorderLayout.EAST);

        loadRoomTypes();
        loadData();
    }

    // ── LEFT: Table + search controls ──────────────────────────────────────────
    private final JTextField searchField = new JTextField(12);

    private JPanel buildLeft() {
        JPanel p = new JPanel(new BorderLayout(0, 12));

        JLabel title = new JLabel("Room Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton addBtn  = actionBtn("+ Add Room",    "#2563EB"); addBtn.addActionListener(e -> clearForm());
        JButton editBtn = actionBtn("✏ Edit",        "#16A34A"); editBtn.addActionListener(e -> loadSelectedToForm());
        JButton delBtn  = actionBtn("🗑 Delete",     "#DC2626"); delBtn.addActionListener(e -> deleteSelected());
        JButton refBtn  = actionBtn("↺ Refresh",    "#475569"); refBtn.addActionListener(e -> { searchField.setText(""); loadData(); });
        JButton expBtn  = actionBtn("⬇ Export CSV",  "#0F766E"); expBtn.addActionListener(e -> ExportUtil.exportTableToCSV(table, "rooms", RoomPanel.this));
        toolbar.add(addBtn); toolbar.add(editBtn); toolbar.add(delBtn); toolbar.add(refBtn); toolbar.add(expBtn);

        // Search bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchBar.add(new JLabel("Search:"));
        searchField.setToolTipText("Filter by room number or type");
        searchField.putClientProperty("JTextField.placeholderText", "Room no or type...");
        searchField.putClientProperty("JTextField.showClearButton", true);
        searchBar.add(searchField);
        JButton searchBtn = actionBtn("🔍", "#0891B2");
        searchBtn.addActionListener(e -> searchRooms());
        searchBar.add(searchBtn);

        // Table styling
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        com.roombooking.config.UIConstants.applyModernTableStyle(table);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.add(title, BorderLayout.WEST);
        header.add(toolbar, BorderLayout.SOUTH);
        header.add(searchBar, BorderLayout.EAST);

        p.add(header,     BorderLayout.NORTH);
        p.add(scrollPane, BorderLayout.CENTER);
        return p;
    }

    // ── RIGHT: CRUD Form ────────────────────────────────────────────────────────
    private JPanel buildRight() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createTitledBorder("Room Details"));
        p.setPreferredSize(new Dimension(280, 0));

        descArea.setLineWrap(true); descArea.setWrapStyleWord(true);

        addFormRow(p, "Room Number:", roomNumberField);
        addFormRow(p, "Type:",        typeCombo);
        addFormRow(p, "Floor:",       floorSpinner);
        addFormRow(p, "Capacity:",    capacitySpinner);
        addFormRow(p, "Price/Night:", priceField);
        addFormRow(p, "Status:",      statusCombo);
        addFormRow(p, "Description:", new JScrollPane(descArea));

        // Amenities checkboxes
        JPanel amenityPanel = new JPanel(new GridLayout(2, 2, 4, 4));
        amenityPanel.setBorder(BorderFactory.createTitledBorder("Amenities"));
        amenityPanel.add(acBox); amenityPanel.add(wifiBox);
        amenityPanel.add(tvBox); amenityPanel.add(breakfastBox);
        p.add(amenityPanel);
        p.add(Box.createVerticalStrut(12));

        JButton saveBtn = actionBtn("💾 Save Room", "#2563EB");
        saveBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        saveBtn.addActionListener(e -> saveRoom());
        p.add(saveBtn);

        return p;
    }

    // ── Data methods ────────────────────────────────────────────────────────────
    private void loadData() {
        tableModel.setRowCount(0);
        SwingWorker<List<Room>, Void> worker = new SwingWorker<>() {
            @Override protected List<Room> doInBackground() { return roomService.getAllRooms(); }
            @Override protected void done() {
                try {
                    get().forEach(r -> tableModel.addRow(new Object[]{
                        r.getId(), r.getRoomNumber(),
                        r.getRoomType().getTypeName(), r.getFloor(),
                        r.getCapacity(),
                        String.format("%,.0f", r.getPricePerNight()),
                        r.getStatus().name()
                    }));
                } catch (Exception ex) { showError(ex.getMessage()); }
            }
        };
        worker.execute();
    }

    private void loadRoomTypes() {
        roomService.getAllRoomTypes().forEach(typeCombo::addItem);
    }

    private void searchRooms() {
        String kw = searchField.getText().trim().toLowerCase();
        if (kw.isEmpty()) { loadData(); return; }
        tableModel.setRowCount(0);
        roomService.getAllRooms().stream()
            .filter(r -> r.getRoomNumber().toLowerCase().contains(kw)
                      || r.getRoomType().getTypeName().toLowerCase().contains(kw)
                      || r.getStatus().name().toLowerCase().contains(kw))
            .forEach(r -> tableModel.addRow(new Object[]{
                r.getId(), r.getRoomNumber(),
                r.getRoomType().getTypeName(), r.getFloor(),
                r.getCapacity(),
                String.format("%,.0f", r.getPricePerNight()),
                r.getStatus().name()
            }));
    }

    private void loadSelectedToForm() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Select a room first"); return; }
        selectedRoomId = (int) tableModel.getValueAt(row, 0);
        roomService.getRoomById(selectedRoomId).ifPresent(r -> {
            roomNumberField.setText(r.getRoomNumber());
            for (int i = 0; i < typeCombo.getItemCount(); i++)
                if (typeCombo.getItemAt(i).getId() == r.getRoomType().getId()) typeCombo.setSelectedIndex(i);
            floorSpinner.setValue(r.getFloor());
            capacitySpinner.setValue(r.getCapacity());
            priceField.setText(r.getPricePerNight().toPlainString());
            statusCombo.setSelectedItem(r.getStatus());
            descArea.setText(r.getDescription());
            acBox.setSelected(r.getAmenities().contains("AC"));
            wifiBox.setSelected(r.getAmenities().contains("WiFi"));
            tvBox.setSelected(r.getAmenities().contains("TV"));
            breakfastBox.setSelected(r.getAmenities().contains("Breakfast"));
        });
    }

    private void saveRoom() {
        if (!ValidationUtil.notEmpty(roomNumberField.getText())) { showError("Room number required"); return; }
        if (!ValidationUtil.isPositive(priceField.getText()))    { showError("Invalid price");       return; }

        Room room = selectedRoomId > 0
            ? roomService.getRoomById(selectedRoomId).orElse(new Room())
            : new Room();

        room.setRoomNumber(roomNumberField.getText().trim());
        room.setRoomType((RoomType) typeCombo.getSelectedItem());
        room.setFloor((int) floorSpinner.getValue());
        room.setCapacity((int) capacitySpinner.getValue());
        room.setPricePerNight(new BigDecimal(priceField.getText().trim()));
        room.setStatus((RoomStatus) statusCombo.getSelectedItem());
        room.setDescription(descArea.getText().trim());

        List<String> amenities = new java.util.ArrayList<>();
        if (acBox.isSelected())        amenities.add("AC");
        if (wifiBox.isSelected())      amenities.add("WiFi");
        if (tvBox.isSelected())        amenities.add("TV");
        if (breakfastBox.isSelected()) amenities.add("Breakfast");
        room.setAmenities(amenities);

        try {
            if (selectedRoomId > 0) roomService.updateRoom(room);
            else                    roomService.saveRoom(room);
            JOptionPane.showMessageDialog(this, "Room saved successfully!");
            clearForm(); loadData();
        } catch (Exception ex) { showError("Save failed: " + ex.getMessage()); }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Select a room first"); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete room " + tableModel.getValueAt(row, 1) + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try { roomService.deleteRoom(id); loadData(); }
            catch (Exception ex) { showError("Delete failed: " + ex.getMessage()); }
        }
    }

    private void clearForm() {
        selectedRoomId = -1;
        roomNumberField.setText(""); priceField.setText(""); descArea.setText("");
        floorSpinner.setValue(1); capacitySpinner.setValue(2);
        statusCombo.setSelectedIndex(0);
        Arrays.asList(acBox, wifiBox, tvBox, breakfastBox).forEach(cb -> cb.setSelected(false));
    }

    // ── Helpers ─────────────────────────────────────────────────────────────────
    private void addFormRow(JPanel p, String label, JComponent field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE,
            field instanceof JScrollPane ? 70 : 32));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl); p.add(Box.createVerticalStrut(2)); p.add(field); p.add(Box.createVerticalStrut(8));
    }

    private JButton actionBtn(String text, String color) {
        JButton btn = new JButton(text);
        btn.setBackground(Color.decode(color));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}