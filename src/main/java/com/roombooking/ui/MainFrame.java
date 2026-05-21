package com.roombooking.ui;

import com.roombooking.config.AppConstants;
import com.roombooking.model.Staff;
import javax.swing.*;
import java.awt.*;

/**
 * Root application window.
 * Shows LoginPanel first. After login, switches to main layout:
 * [Sidebar | Content CardLayout]
 */
public class MainFrame extends JFrame {

    private final CardLayout  cardLayout  = new CardLayout();
    private final JPanel      contentArea = new JPanel(cardLayout);
    private       Staff       loggedInStaff;

    // Panel names for CardLayout
    public static final String PANEL_LOGIN     = "LOGIN";
    public static final String PANEL_MAIN      = "MAIN";

    public MainFrame() {
        super(AppConstants.APP_TITLE + " v" + AppConstants.APP_VERSION);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(AppConstants.WINDOW_W, AppConstants.WINDOW_H);
        setMinimumSize(new Dimension(1024, 680));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(contentArea, BorderLayout.CENTER);

        // Start with login
        LoginPanel loginPanel = new LoginPanel(this);
        contentArea.add(loginPanel, PANEL_LOGIN);
        cardLayout.show(contentArea, PANEL_LOGIN);
    }

    /** Called by LoginPanel after successful auth. */
    public void onLoginSuccess(Staff staff) {
        this.loggedInStaff = staff;
        MainLayout mainLayout = new MainLayout(this, staff);
        contentArea.add(mainLayout, PANEL_MAIN);
        cardLayout.show(contentArea, PANEL_MAIN);
    }

    public Staff getLoggedInStaff() { return loggedInStaff; }
}