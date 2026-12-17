package com.einventory;

import com.einventory.repository.DataStore;
import com.einventory.ui.AppFrame;
import com.einventory.util.Theme;

import javax.swing.SwingUtilities;

/**
 * Application entry point for the E-Inventory User Authentication, Shopping & Admin System.
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            Theme.applyGlobalDefaults();
            DataStore store = new DataStore();
            AppFrame frame = new AppFrame(store);
            frame.setVisible(true);
        });
    }
}
