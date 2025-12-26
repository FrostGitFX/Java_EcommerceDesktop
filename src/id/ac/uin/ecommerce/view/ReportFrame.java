package id.ac.uin.ecommerce.view;

import id.ac.uin.ecommerce.model.Category;
import id.ac.uin.ecommerce.model.ReportRow;
import id.ac.uin.ecommerce.service.ProductService;
import id.ac.uin.ecommerce.service.ReportService;
import id.ac.uin.ecommerce.util.FormatUtil;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportFrame extends JDialog {
    private final ReportService reportService = new ReportService();
    private final ProductService productService = new ProductService();
    private final JTable table;
    private final ReportTableModel tableModel;
    private final JTextField txtFrom = new JTextField(10); // yyyy-mm-dd
    private final JTextField txtTo = new JTextField(10);
    private final JComboBox<Category> cbCategory = new JComboBox<>();
    private final JButton btnFilter = new JButton("Tampilkan");
    private final JButton btnExport = new JButton("Export CSV");
    private final JButton btnClose = new JButton("Tutup");
    private List<ReportRow> data = new ArrayList<>();

    public ReportFrame(Frame parent) {
        super(parent, "Laporan Penjualan", true);
        setSize(900, 500);
        setLocationRelativeTo(parent);
        tableModel = new ReportTableModel();
        table = new JTable(tableModel);
        initUI();
        initEvents();
        loadCategories();
        initDefaultDates();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lblTitle = new JLabel("Laporan Penjualan");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFilter.add(new JLabel("Dari (yyyy-mm-dd):"));
        panelFilter.add(txtFrom);
        panelFilter.add(new JLabel("Sampai:"));
        panelFilter.add(txtTo);
        panelFilter.add(new JLabel("Kategori:"));
        panelFilter.add(cbCategory);
        panelFilter.add(btnFilter);
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(panelFilter, BorderLayout.SOUTH);
        JScrollPane scrollPane = new JScrollPane(table);
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(btnExport);
        bottomPanel.add(btnClose);
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        setContentPane(mainPanel);
    }

    private void initEvents() {
        btnFilter.addActionListener(e -> doFilter());
        btnExport.addActionListener(e -> doExport());
        btnClose.addActionListener(e -> dispose());
    }

    private void loadCategories() {
        List<Category> categories = productService.getAllActiveCategories();
        cbCategory.removeAllItems();
        cbCategory.addItem(null); // semua kategori
        for (Category c : categories) {
            cbCategory.addItem(c);
        }
    }

    private void initDefaultDates() {
        LocalDate today = LocalDate.now();
        txtFrom.setText(today.withDayOfMonth(1).toString()); // awal bulan
        txtTo.setText(today.toString());
    }

    private void doFilter() {
        LocalDate from, to;
        try {
            from = LocalDate.parse(txtFrom.getText().trim());
            to = LocalDate.parse(txtTo.getText().trim());
            if (to.isBefore(from)) {
                JOptionPane.showMessageDialog(this, "Tanggal akhir tidak boleh sebelum tanggal awal.");
                return;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Format tanggal salah. Gunakan yyyy-mm-dd.");
            return;
        }
        Category cat = (Category) cbCategory.getSelectedItem();
        Integer catId = cat != null ? cat.getId() : null;
        data = reportService.getSalesReport(from, to, catId);
        tableModel.setData(data);
    }

    private void doExport() {
        if (data == null || data.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Data laporan kosong. Tidak ada yang diexport.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan sebagai CSV");
        chooser.setSelectedFile(new File("laporan_penjualan.csv"));
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            boolean ok = reportService.exportSalesReportToCsv(data, file);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Laporan berhasil disimpan ke: " + file.getAbsolutePath());
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan laporan.");
            }
        }
    }

    private static class ReportTableModel extends AbstractTableModel {
        private final String[] cols = { "Tanggal", "Kategori", "Kode Produk", "Nama Produk", "Qty", "Total" };
        private List<ReportRow> data = new ArrayList<>();

        public void setData(List<ReportRow> data) {
            this.data = data != null ? data : new ArrayList<>();
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return data.size();
        }

        @Override
        public int getColumnCount() {
            return cols.length;
        }

        @Override
        public String getColumnName(int column) {
            return cols[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            ReportRow r = data.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> r.getDate();
                case 1 -> r.getCategoryName();
                case 2 -> r.getProductCode();
                case 3 -> r.getProductName();
                case 4 -> r.getQuantity();
                case 5 -> r.getTotalAmount();
                default -> null;
            };
        }
    }
}
