package com.roombooking.util;

import javax.swing.ImageIcon;
import java.net.URL;

public class IconUtil {

    private IconUtil() {
        // Private constructor to prevent instantiation
    }

    public static ImageIcon loadImageIcon(String path, String description) {
        URL imgURL = IconUtil.class.getResource("/icons/" + path);
        if (imgURL != null) {
            return new ImageIcon(imgURL, description);
        } else {
            System.err.println("Couldn't find file: " + path);
            return null;
        }
    }
}