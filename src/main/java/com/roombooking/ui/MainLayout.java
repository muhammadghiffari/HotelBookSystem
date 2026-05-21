package com.roombooking.ui;

import com.roombooking.model.Staff;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.InputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MainLayout extends JPanel {
    private static final Logger LOGGER = LoggerFactory.getLogger(MainLayout.class);

    private final CardLayout cardLayout = new CardLayout();
    private BufferedImage bgImage;

    private final JPanel contentPanel = new JPanel(cardLayout) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (bgImage != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                g2.dispose();
            }
        }
    };

    private static final String P_DASHBOARD = "DASHBOARD";
    private static final String P_ROOMS     = "ROOMS";
    private static final String P_CUSTOMERS = "CUSTOMERS";
    private static final String P_BOOKINGS  = "BOOKINGS";
    private static final String P_PAYMENTS  = "PAYMENTS";

    // ── FIX: Simpan referensi panel yang perlu di-refresh ───────────────────
    private final DashboardPanel dashboardPanel;
    private final BookingPanel   bookingPanel;
    private final CustomerPanel  customerPanel;
    private final PaymentPanel   paymentPanel;
    private final java.util.List<JButton> navButtons = new java.util.ArrayList<>();

    public MainLayout(MainFrame parent, Staff staff) {
        setLayout(new BorderLayout());

        try {
            InputStream is = getClass().getResourceAsStream("/images/app_bg.png");
            if (is != null) {
                bgImage = ImageIO.read(is);
            } else {
                LOGGER.warn("App background image not found!");
            }
        } catch (Exception e) {
            LOGGER.error("Failed to load app background image", e);
        }

        // Make panels slightly transparent so background can be seen
        contentPanel.setOpaque(false);

        // ── FIX: Buat DashboardPanel sebagai field, bukan anonymous ─────────
        dashboardPanel = new DashboardPanel(staff);
        bookingPanel   = new BookingPanel(staff);
        customerPanel  = new CustomerPanel(staff, bookingPanel);
        paymentPanel   = new PaymentPanel(staff);

        contentPanel.add(dashboardPanel,  P_DASHBOARD);
        contentPanel.add(new RoomPanel(staff), P_ROOMS);
        contentPanel.add(customerPanel,   P_CUSTOMERS);
        contentPanel.add(bookingPanel,    P_BOOKINGS);
        contentPanel.add(paymentPanel,    P_PAYMENTS);
        add(contentPanel, BorderLayout.CENTER);

        add(buildSidebar(staff), BorderLayout.WEST);
        cardLayout.show(contentPanel, P_DASHBOARD);
    }

    private JPanel buildSidebar(Staff staff) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(15, 23, 42)); // Slate 900
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(32, 16, 24, 16));

        JLabel logo = new JLabel("HOTELBOOK");
        logo.setForeground(Color.WHITE);
        logo.setFont(UIManager.getFont("Label.font").deriveFont(Font.BOLD, 20f));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(logo);
        
        sidebar.add(Box.createVerticalStrut(4));

        JLabel userLabel = new JLabel(staff.getName().toUpperCase());
        userLabel.setForeground(new Color(99, 102, 241)); // Indigo 500
        userLabel.setFont(UIManager.getFont("Label.font").deriveFont(Font.BOLD, 10f));
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(userLabel);
        
        sidebar.add(Box.createVerticalStrut(32));

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(30, 41, 59)); // Slate 800
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(24));

        // ── FIX: Dashboard button panggil refreshStats() sebelum show ───────
        addNavBtn(sidebar, "  Dashboard",  P_DASHBOARD, () -> dashboardPanel.refreshStats());
        addNavBtn(sidebar, "  Rooms",       P_ROOMS,     null); // Room panel usually auto-refreshes data on action
        addNavBtn(sidebar, "  Customers",   P_CUSTOMERS, null);
        addNavBtn(sidebar, "  Bookings",    P_BOOKINGS,  () -> bookingPanel.refreshAll());
        addNavBtn(sidebar, "  Payments",    P_PAYMENTS,  () -> paymentPanel.refreshData());

        // Set default active button
        if (!navButtons.isEmpty()) setActiveButton(navButtons.get(0));

        sidebar.add(Box.createVerticalGlue());

        JButton logoutBtn = new JButton("  Log Out");
        styleNavButton(logoutBtn, false);
        logoutBtn.addActionListener(e -> logout());
        sidebar.add(logoutBtn);

        return sidebar;
    }

    // ── FIX: Tambah parameter Runnable onBeforeShow ──────────────────────────
    private void addNavBtn(JPanel sidebar, String label, String panelKey, Runnable onBeforeShow) {
        JButton btn = new JButton(label);
        styleNavButton(btn, false);
        btn.addActionListener(e -> {
            setActiveButton(btn);
            if (onBeforeShow != null) onBeforeShow.run(); // refresh dulu sebelum tampil
            cardLayout.show(contentPanel, panelKey);
        });
        navButtons.add(btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(4));
    }

    private void setActiveButton(JButton activeBtn) {
        for (JButton btn : navButtons) {
            boolean isActive = (btn == activeBtn);
            btn.setBackground(isActive ? new Color(99, 102, 241) : new Color(15, 23, 42)); // Indigo-500 / Slate-900
            btn.setForeground(isActive ? Color.WHITE : new Color(148, 163, 184)); // White / Slate-400
            btn.setFont(UIManager.getFont("Label.font").deriveFont(isActive ? Font.BOLD : Font.PLAIN, 14f));
        }
    }

    private void styleNavButton(JButton btn, boolean active) {
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setForeground(active ? Color.WHITE : new Color(148, 163, 184));
        btn.setBackground(active ? new Color(99, 102, 241) : new Color(15, 23, 42));
        btn.setFont(UIManager.getFont("Label.font").deriveFont(active ? Font.BOLD : Font.PLAIN, 14f));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Logout from the system?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
            frame.dispose();
            new MainFrame().setVisible(true);
        }
    }
}