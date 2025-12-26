package id.ac.uin.ecommerce.util;

import id.ac.uin.ecommerce.model.ReportRow;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CsvExporter {
    /**
     * Export laporan penjualan ke file CSV
     */
    public static boolean exportSalesReport(List<ReportRow> data, java.io.File file) {
        if (data == null || data.isEmpty() || file == null) {
            return false;
        }
        try (FileWriter writer = new FileWriter(file)) {
            // Header CSV
            writer.append("Tanggal,Category,Product Code,Product Name,Quantity,Total Amount\n");
            // Isi baris data
            for (ReportRow row : data) {
                writer.append(row.getDate().toString()).append(",");
                writer.append(safe(row.getCategoryName())).append(",");
                writer.append(safe(row.getProductCode())).append(",");
                writer.append(safe(row.getProductName())).append(",");
                writer.append(String.valueOf(row.getQuantity())).append(",");
                writer.append(String.valueOf(row.getTotalAmount())).append("\n");
            }
            writer.flush();
            return true;
        } catch (IOException e) {
            System.out.println("Error CsvExporter.exportSalesReport : " + e.getMessage());
            return false;
        }
    }

    private static String safe(String s) {
        if (s == null)
            return "";
        if (s.contains(",") || s.contains("\"")) {
            s = s.replace("\"", "\"\"");
            return "\"" + s + "\"";
        }
        return s;
    }
}
