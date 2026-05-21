package com.roombooking.ui;

import com.roombooking.model.Staff;
import com.roombooking.model.enums.BookingStatus;
import com.roombooking.service.BookingService;
import com.roombooking.service.RoomService;
import com.roombooking.config.ServiceRegistry;
import com.roombooking.util.DateUtil;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.AncestorEvent;       // ← FIX: import baru
import javax.swing.event.AncestorListener;    // ← FIX: import baru
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DashboardPanel extends JPanel {

    private final BookingService bookingService = ServiceRegistry.getBookingService();
    private final RoomService    roomService    = ServiceRegistry.getRoomService();

    // ── FIX: Simpan referensi label agar bisa diupdate tanpa rebuild panel ──
    private final JLabel valAvailRooms  = makeValLabel("#2563EB");
    private final JLabel valPending     = makeValLabel("#D97706");
    private final JLabel valConfirmed   = makeValLabel("#16A34A");
    private final JLabel valCheckedIn   = makeValLabel("#7C3AED");
    private final JLabel valCheckedOut  = makeValLabel("#0891B2");
    private final JLabel valRevenue     = makeValLabel("#DC2626");

    public DashboardPanel(Staff staff) {
        setOpaque(false); // Let the MainLayout app_bg shine through
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));

        add(buildHeader(staff), BorderLayout.NORTH);
        add(buildStats(),       BorderLayout.CENTER);

        // ── FIX: Setiap kali tab Dashboard aktif → reload semua stats ──────
        addAncestorListener(new AncestorListener() {
            @Override public void ancestorAdded(AncestorEvent e)   {}
            @Override public void ancestorMoved(AncestorEvent e)   { refreshStats(); } // ← user switch ke tab ini
            @Override public void ancestorRemoved(AncestorEvent e) {}
        });

        refreshStats(); // load pertama kali
    }

    // ── FIX: Public method — bisa dipanggil dari luar (misal MainLayout) ────
    public void refreshStats() {
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            int availRooms, pendingBk, confirmedBk, checkedIn, checkedOut;
            BigDecimal revenue;

            @Override protected Void doInBackground() {
                availRooms  = (int) roomService.countAvailableRooms();
                pendingBk   = bookingService.countByStatus(BookingStatus.PENDING);
                confirmedBk = bookingService.countByStatus(BookingStatus.CONFIRMED);
                checkedIn   = bookingService.countByStatus(BookingStatus.CHECKED_IN);
                checkedOut  = bookingService.countByStatus(BookingStatus.CHECKED_OUT);
                revenue     = bookingService.getTotalRevenue();
                return null;
            }

            @Override protected void done() {
                // Update label langsung — tidak rebuild panel, SEKARANG DENGAN ANIMASI!
                animateValue(valAvailRooms, availRooms);
                animateValue(valPending, pendingBk);
                animateValue(valConfirmed, confirmedBk);
                animateValue(valCheckedIn, checkedIn);
                animateValue(valCheckedOut, checkedOut);
                animateCurrency(valRevenue, revenue);
            }
        };
        w.execute();
    }

    private void animateValue(JLabel label, int targetValue) {
        if (targetValue <= 0) { label.setText("0"); return; }
        int steps = 20;
        int delay = 25; // 20 * 25ms = 500ms
        float stepValue = (float) targetValue / steps;
        
        Timer timer = new Timer(delay, null);
        timer.addActionListener(new java.awt.event.ActionListener() {
            int currentStep = 0;
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                currentStep++;
                if (currentStep >= steps) {
                    label.setText(String.valueOf(targetValue));
                    timer.stop();
                } else {
                    int currentVal = (int) (stepValue * currentStep);
                    label.setText(String.valueOf(currentVal));
                }
            }
        });
        timer.start();
    }

    private void animateCurrency(JLabel label, BigDecimal targetValue) {
        if (targetValue == null || targetValue.compareTo(BigDecimal.ZERO) <= 0) {
            label.setText("0"); return;
        }
        int steps = 20;
        int delay = 25;
        double target = targetValue.doubleValue();
        double stepValue = target / steps;
        
        Timer timer = new Timer(delay, null);
        timer.addActionListener(new java.awt.event.ActionListener() {
            int currentStep = 0;
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                currentStep++;
                if (currentStep >= steps) {
                    label.setText(formatCurrency(targetValue));
                    timer.stop();
                } else {
                    double currentVal = stepValue * currentStep;
                    label.setText(formatCurrency(BigDecimal.valueOf(currentVal)));
                }
            }
        });
        timer.start();
    }

    private JPanel buildHeader(Staff staff) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(0, 0, 32, 0));

        JLabel title = new JLabel("Overview");
        title.setFont(UIManager.getFont("Label.font").deriveFont(Font.BOLD, 28f));
        p.add(title, BorderLayout.WEST);

        JLabel dateLabel = new JLabel("Welcome, " + staff.getName() + "  |  " + DateUtil.format(LocalDateTime.now()), SwingConstants.RIGHT);
        dateLabel.setFont(UIManager.getFont("Label.font").deriveFont(Font.PLAIN, 13f));
        dateLabel.setForeground(new Color(148, 163, 184)); // Slate 400
        p.add(dateLabel, BorderLayout.EAST);
        return p;
    }

    private JPanel buildStats() {
        JPanel grid = new JPanel(new GridLayout(2, 3, 16, 16));

        // Clean minimalist titles (No Emojis)
        grid.add(statCard("AVAILABLE ROOMS",    valAvailRooms, "#6366F1")); // Indigo 500
        grid.add(statCard("PENDING BOOKINGS",   valPending,    "#F59E0B")); // Amber 500
        grid.add(statCard("CONFIRMED",          valConfirmed,  "#10B981")); // Emerald 500
        grid.add(statCard("CHECKED IN",         valCheckedIn,  "#8B5CF6")); // Violet 500
        grid.add(statCard("CHECKED OUT",        valCheckedOut, "#06B6D4")); // Cyan 500
        grid.add(statCard("TOTAL REVENUE",      valRevenue,    "#F43F5E")); // Rose 500

        return grid;
    }

    // ── FIX: statCard terima JLabel dari luar, bukan buat value label baru ──
    private JPanel statCard(String title, JLabel valLabel, String color) {
        JPanel card = new JPanel() {
            private Color bgColor = new Color(30, 41, 59); // Slate-800
            private final Color accentColor = Color.decode(color);

            {
                setOpaque(false);
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        bgColor = new Color(51, 65, 85); // Slate-700
                        setCursor(new Cursor(Cursor.HAND_CURSOR));
                        repaint();
                    }
                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        bgColor = new Color(30, 41, 59); // Back to original
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw rounded background
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                // Draw left accent line smoothly matching the corner radius
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, 10, getHeight(), 20, 20);
                g2.fillRect(5, 0, 5, getHeight()); // fill the gap on the right side of the accent
                
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(24, 28, 24, 24));

        valLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIManager.getFont("Label.font").deriveFont(Font.BOLD, 12f));
        titleLabel.setForeground(new Color(148, 163, 184)); // Slate-400
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(valLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(titleLabel);
        return card;
    }

    // ── FIX: Helper buat value label dengan warna & font sesuai ─────────────
    private static JLabel makeValLabel(String color) {
        JLabel lbl = new JLabel("...");  // placeholder saat loading
        lbl.setFont(UIManager.getFont("Label.font").deriveFont(Font.BOLD, 36f));
        lbl.setForeground(Color.decode(color));
        return lbl;
    }

    private String formatCurrency(BigDecimal v) {
        if (v == null) return "0";
        return String.format("%,.0f", v);
    }
}