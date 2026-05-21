package com.roombooking.ui;

import com.roombooking.config.UIConstants;
import com.roombooking.model.Staff;
import com.roombooking.service.StaffService;
import com.roombooking.config.ServiceRegistry;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.InputStream;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoginPanel extends JPanel {
    private static final Logger LOGGER = LoggerFactory.getLogger(LoginPanel.class);

    private final JTextField     usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JButton        loginButton   = new JButton("Login");
    private final JLabel         errorLabel    = new JLabel(" ");

    private final MainFrame parent;
    private final StaffService staffService = ServiceRegistry.getStaffService();
    private BufferedImage bgImage;

    public LoginPanel(MainFrame parent) {
        this.parent = parent;
        setLayout(new GridBagLayout());
        
        try {
            InputStream is = getClass().getResourceAsStream("/images/login_bg.png");
            if (is != null) {
                bgImage = ImageIO.read(is);
            } else {
                LOGGER.warn("Background image not found!");
            }
        } catch (Exception e) {
            LOGGER.error("Failed to load background image", e);
        }

        add(buildCard());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgImage != null) {
            // Draw image covering the entire panel, maintaining aspect ratio or just filling it
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
            
            // Add a dark semi-transparent overlay to ensure text is readable
            g2.setColor(new Color(0, 0, 0, 100));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    private JPanel buildCard() {
        // Glassmorphism Card
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 23, 42, 220)); // Translucent Slate-900 (Glassmorphism)
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 32, 32);
                
                // Subtle bright border for the glass effect
                g2.setColor(new Color(255, 255, 255, 30));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 32, 32);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(48, 48, 48, 48));
        card.setPreferredSize(new Dimension(420, 500));

        JLabel title = new JLabel("HotelBook System", SwingConstants.CENTER);
        title.setFont(UIConstants.FONT_TITLE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to continue", SwingConstants.CENTER);
        subtitle.setFont(UIConstants.FONT_SUBTITLE);
        subtitle.setForeground(UIConstants.COLOR_SUBTITLE_FOREGROUND);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.setOpaque(false);

        JLabel userLbl = makeLabel("Username");
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.putClientProperty("JTextField.placeholderText", "Enter your username");
        usernameField.putClientProperty("JTextField.showClearButton", true);

        JLabel passLbl = makeLabel("Password");
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.putClientProperty("JTextField.placeholderText", "Enter your password");
        passwordField.putClientProperty("JTextField.showToggleButton", true); // Shows eye icon for password

        formPanel.add(userLbl);
        formPanel.add(Box.createVerticalStrut(4));
        formPanel.add(usernameField);
        formPanel.add(Box.createVerticalStrut(16));
        formPanel.add(passLbl);
        formPanel.add(Box.createVerticalStrut(4));
        formPanel.add(passwordField);

        errorLabel.setForeground(UIConstants.COLOR_ERROR_FOREGROUND);
        errorLabel.setFont(UIConstants.FONT_ERROR_MESSAGE);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setBackground(UIConstants.COLOR_PRIMARY_BUTTON_BACKGROUND);
        loginButton.setForeground(UIConstants.COLOR_PRIMARY_BUTTON_FOREGROUND);
        loginButton.setFont(UIConstants.FONT_BUTTON);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> doLogin());
        passwordField.addActionListener(e -> doLogin());

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(32));
        card.add(formPanel);
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(loginButton);

        return card;
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIConstants.FONT_LABEL);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Username and password required"); return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Signing in...");

        SwingWorker<Optional<Staff>, Void> worker = new SwingWorker<>() {
            @Override protected Optional<Staff> doInBackground() {
                return staffService.login(username, password);
            }
            @Override protected void done() {
                try {
                    Optional<Staff> staffOpt = get();
                    if (staffOpt.isPresent()) {
                        parent.onLoginSuccess(staffOpt.get());
                    } else {
                        showError("Invalid username or password");
                        passwordField.setText("");
                    }
                } catch (Exception ex) {
                    LOGGER.error("Login error", ex);
                    showError("Login failed: " + ex.getMessage());
                } finally {
                    loginButton.setEnabled(true);
                    loginButton.setText("Login");
                }
            }
        };
        worker.execute();
    }

    private void showError(String msg) { errorLabel.setText(msg); }
}
