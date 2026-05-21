package com.roombooking.config;

public final class AppConstants {
    public static final String APP_TITLE   = ConfigLoader.getProperty("app.title", "Hotel Room Booking System");
    public static final String APP_VERSION = ConfigLoader.getProperty("app.version", "1.0.0");
    public static final int    WINDOW_W    = ConfigLoader.getIntProperty("window.width", 1280);
    public static final int    WINDOW_H    = ConfigLoader.getIntProperty("window.height", 780);

    // UI Colors (used across all panels)
    public static final String COLOR_PRIMARY   = ConfigLoader.getProperty("color.primary", "#2563EB");
    public static final String COLOR_SUCCESS   = ConfigLoader.getProperty("color.success", "#16A34A");
    public static final String COLOR_DANGER    = ConfigLoader.getProperty("color.danger", "#DC2626");
    public static final String COLOR_WARNING   = ConfigLoader.getProperty("color.warning", "#D97706");
    public static final String COLOR_SIDEBAR   = ConfigLoader.getProperty("color.sidebar", "#1E293B");
    public static final String COLOR_BG        = ConfigLoader.getProperty("color.bg", "#F1F5F9");

    // Booking code prefix
    public static final String BOOKING_PREFIX = ConfigLoader.getProperty("booking.prefix", "BK");

    private AppConstants() {}
}
