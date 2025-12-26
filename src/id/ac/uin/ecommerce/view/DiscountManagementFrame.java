package id.ac.uin.ecommerce.view;

import id.ac.uin.ecommerce.dao.DiscountDAO;
import id.ac.uin.ecommerce.model.Discount;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DiscountManagementFrame extends JDialog {
    private final DiscountDAO discountDAO = new DiscountDAO();
    private final JTable table;
    private final DiscountTableModel tableModel;
    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnClose = new JButton("Tutup");
    private List<Discount> discounts = new ArrayList<>();

    public DiscountManagementFrame(Frame parent) {
        super(parent, "Daftar Aturan Diskon", true);
        setSize(800, 400);
        setLocationRelativeTo(parent);
        tableModel = new DiscountTableModel();
        table = new JTable(tableModel);
        initUI();
        initEvents();
        loadData();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lblTitle = new JLabel("Aturan Diskon Aktif");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(lblTitle, BorderLayout.WEST);
        JScrollPane scrollPane = new JScrollPane(table);
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(btnRefresh);
        bottomPanel.add(btnClose);
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        setContentPane(mainPanel);
    }

    private void initEvents() {
        btnRefresh.addActionListener(e -> loadData());
        btnClose.addActionListener(e -> dispose());
    }

    private void loadData() {
        discounts = discountDAO.findAllActive();
        tableModel.setData(discounts);
    }

    private static class DiscountTableModel extends AbstractTableModel {
        private final String[] cols = {
                "ID", "Nama", "Tipe", "Produk ID", "Kategori ID",
                "Min Order", "Persen", "Mulai", "Selesai", "Aktif"
        };
        private List<Discount> data = new ArrayList<>();

        public void setData(List<Discount> discounts) {
            this.data = discounts != null ? discounts : new ArrayList<>();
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
            Discount d = data.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> d.getId();
                case 1 -> d.getName();
                case 2 -> d.getType().name();
                case 3 -> d.getProductId();
                case 4 -> d.getCategoryId();
                case 5 -> d.getMinOrderTotal();
                case 6 -> d.getPercentage();
                case 7 -> d.getStartDate();
                case 8 -> d.getEndDate();
                case 9 -> d.isActive() ? "Ya" : "Tidak";
                default -> null;
            };
        }
    }
}
