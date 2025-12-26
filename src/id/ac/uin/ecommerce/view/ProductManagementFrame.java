package id.ac.uin.ecommerce.view;

import id.ac.uin.ecommerce.model.Category;
import id.ac.uin.ecommerce.model.Product;
import id.ac.uin.ecommerce.model.User;
import id.ac.uin.ecommerce.service.AuditLogService;
import id.ac.uin.ecommerce.service.ProductService;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ProductManagementFrame extends JDialog {
    private final ProductService productService = new ProductService();
    private final AuditLogService auditService = new AuditLogService();
    private final User currentUser;
    private final JTable table;
    private final ProductTableModel tableModel;
    private final JComboBox<Category> cbCategoryFilter = new JComboBox<>();
    private final JTextField txtSearch = new JTextField(15);
    private final JButton btnSearch = new JButton("Cari");
    private final JButton btnReset = new JButton("Reset");
    private final JButton btnAdd = new JButton("Tambah");
    private final JButton btnEdit = new JButton("Edit");
    private final JButton btnDelete = new JButton("Hapus");
    private final JButton btnRefresh = new JButton("Refresh");
    private List<Product> products = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();

    public ProductManagementFrame(Frame parent, User user) {
        super(parent, "Manajemen Produk", true);
        this.currentUser = user;
        setSize(900, 500);
        setLocationRelativeTo(parent);
        tableModel = new ProductTableModel();
        table = new JTable(tableModel);
        initUI();
        initEvents();
        loadCategories();
        loadProducts();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel lblTitle = new JLabel("Daftar Produk");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(lblTitle, BorderLayout.WEST);
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.add(new JLabel("Kategori:"));
        filterPanel.add(cbCategoryFilter);
        filterPanel.add(new JLabel("Cari:"));
        filterPanel.add(txtSearch);
        filterPanel.add(btnSearch);
        filterPanel.add(btnReset);
        topPanel.add(filterPanel, BorderLayout.EAST);
        
        JScrollPane scrollPane = new JScrollPane(table);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(btnAdd);
        bottomPanel.add(btnEdit);
        bottomPanel.add(btnDelete);
        bottomPanel.add(btnRefresh);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }

    private void initEvents() {
        btnSearch.addActionListener(e -> searchProducts());
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cbCategoryFilter.setSelectedIndex(0);
            loadProducts();
        });
        btnAdd.addActionListener(e -> doAdd());
        btnEdit.addActionListener(e -> doEdit());
        btnDelete.addActionListener(e -> doDelete());
        btnRefresh.addActionListener(e -> loadProducts());
    }

    private void loadCategories() {
        categories = productService.getAllActiveCategories();
        cbCategoryFilter.removeAllItems();
        cbCategoryFilter.addItem(null);
        for (Category c : categories) {
            cbCategoryFilter.addItem(c);
        }
    }

    private void loadProducts() {
        products = productService.getAllProducts();
        tableModel.setData(products);
    }

    private void searchProducts() {
        String keyword = txtSearch.getText().trim();
        Category selectedCategory = (Category) cbCategoryFilter.getSelectedItem();
        Integer catId = selectedCategory != null ? selectedCategory.getId() : null;
        products = productService.searchProducts(keyword, catId);
        tableModel.setData(products);
    }

    private void doAdd() {
        ProductFormDialog dlg = new ProductFormDialog(this, null, categories);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            Product newProduct = dlg.getProduct();
            boolean success = productService.saveProduct(newProduct);
            if (success) {
                auditService.logInsert(currentUser, "products", newProduct.getId(), 
                    newProduct, "Tambah produk: " + newProduct.getName());
                JOptionPane.showMessageDialog(this, "Produk berhasil ditambahkan.");
                loadProducts();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menambahkan produk.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void doEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih produk terlebih dahulu.");
            return;
        }
        Product selected = products.get(row);
        Product oldProduct = productService.getProductById(selected.getId());
        
        ProductFormDialog dlg = new ProductFormDialog(this, selected, categories);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            Product updatedProduct = dlg.getProduct();
            boolean success = productService.saveProduct(updatedProduct);
            if (success) {
                auditService.logUpdate(currentUser, "products", updatedProduct.getId(), 
                    oldProduct, updatedProduct, "Update produk: " + updatedProduct.getName());
                JOptionPane.showMessageDialog(this, "Produk berhasil diupdate.");
                loadProducts();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal mengupdate produk.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih produk yang akan dihapus.");
            return;
        }
        Product selected = products.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus produk: " + selected.getName() + "?\n" +
                "Perhatian: Data transaksi terkait mungkin akan terpengaruh.",
                "Konfirmasi Hapus", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = productService.deleteProduct(selected.getId());
            if (success) {
                auditService.logDelete(currentUser, "products", selected.getId(), 
                    selected, "Hapus produk: " + selected.getName());
                JOptionPane.showMessageDialog(this, "Produk berhasil dihapus.");
                loadProducts();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Gagal menghapus produk.\nProduk mungkin masih digunakan dalam transaksi.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static class ProductTableModel extends AbstractTableModel {
        private final String[] columns = { "ID", "Kode", "Nama", "Kategori", "Harga", "Stok", "Status" };
        private List<Product> data = new ArrayList<>();

        public void setData(List<Product> products) {
            this.data = products != null ? products : new ArrayList<>();
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return data.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Product p = data.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> p.getId();
                case 1 -> p.getCode();
                case 2 -> p.getName();
                case 3 -> p.getCategory() != null ? p.getCategory().getName() : "";
                case 4 -> p.getPrice();
                case 5 -> p.getStock();
                case 6 -> p.getStatus();
                default -> null;
            };
        }
    }
}