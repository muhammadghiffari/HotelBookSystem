package com.roombooking.util;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility class for exporting JTable data to a CSV file.
 */
public final class ExportUtil {

    private ExportUtil() {}

    /**
     * Opens a save-file dialog and writes the given table's data as CSV.
     *
     * @param table        the JTable to export
     * @param defaultName  suggested base file name (without extension)
     * @param parent       parent component for the dialog
     */
    public static void exportTableToCSV(JTable table, String defaultName, Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save as CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        chooser.setSelectedFile(new File(defaultName + "_" + timestamp + ".csv"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file), java.nio.charset.StandardCharsets.UTF_8))) {

            TableModel model = table.getModel();
            int colCount = model.getColumnCount();
            int rowCount = model.getRowCount();

            // Header row
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < colCount; c++) {
                sb.append(escapeCsv(model.getColumnName(c)));
                if (c < colCount - 1) sb.append(",");
            }
            pw.println(sb);

            // Data rows
            for (int r = 0; r < rowCount; r++) {
                sb.setLength(0);
                for (int c = 0; c < colCount; c++) {
                    Object val = model.getValueAt(r, c);
                    sb.append(escapeCsv(val == null ? "" : val.toString()));
                    if (c < colCount - 1) sb.append(",");
                }
                pw.println(sb);
            }

            JOptionPane.showMessageDialog(parent,
                "Exported " + rowCount + " rows to:\n" + file.getAbsolutePath(),
                "Export Successful", JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent,
                "Export failed: " + ex.getMessage(),
                "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        // If value contains comma, quote, or newline → wrap in quotes and escape inner quotes
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
