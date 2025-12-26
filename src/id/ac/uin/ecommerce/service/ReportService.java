package id.ac.uin.ecommerce.service;

import id.ac.uin.ecommerce.dao.ReportDAO;
import id.ac.uin.ecommerce.model.ReportRow;
import id.ac.uin.ecommerce.util.CsvExporter;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

public class ReportService {

    private final ReportDAO reportDAO = new ReportDAO();

    public List<ReportRow> getSalesReport(LocalDate from, LocalDate to, Integer categoryId) {
        return reportDAO.getSalesReport(from, to, categoryId);
    }

    public boolean exportSalesReportToCsv(List<ReportRow> data, File file) {
        if (data == null || data.isEmpty() || file == null) {
            return false;
        }
        return CsvExporter.exportSalesReport(data, file);
    }
}
