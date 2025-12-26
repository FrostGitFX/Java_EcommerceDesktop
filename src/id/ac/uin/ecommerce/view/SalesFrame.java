package id.ac.uin.ecommerce.view;

import id.ac.uin.ecommerce.model.CartItem;
import id.ac.uin.ecommerce.model.Category;
import id.ac.uin.ecommerce.model.Product;
import id.ac.uin.ecommerce.model.User;
import id.ac.uin.ecommerce.service.CartService;
import id.ac.uin.ecommerce.service.OrderService;
import id.ac.uin.ecommerce.service.ProductService;
import id.ac.uin.ecommerce.util.FormatUtil;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SalesFrame extends JDialog {
    private final User currentUser;
    private final ProductService productService = new ProductService();
    private final CartService cartService = new CartService();
    private final OrderService orderService = new OrderService();
    private final JTable tblProducts;
    private final ProductTableModel productTableModel;
    private final JTable tblCart;
    private final CartTableModel cartTableModel;
    private final JComboBox<Category> cbCategoryFilter = new JComboBox<>();
    private final JTextField txtSearch = new JTextField(15);
    private final JButton btnSearch = new JButton("Cari");
    private final JButton btnReset = new JButton("Reset");
    private final JButton btnAddToCart = new JButton("Tambah ke Keranjang");
    private final JButton btnRemoveFromCart = new JButton("Hapus dari Keranjang");
    private final JButton btnViewCart = new JButton("Lihat Keranjang");
    private final JButton btnCheckout = new JButton("Checkout");
    private final JLabel lblTotalBefore = new JLabel("Total Sebelum Diskon: Rp 0");
    private final JLabel lblInfoUser = new JLabel();
    private List<Product> products = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();

    public SalesFrame(Frame parent, User user) {
        super(parent, "Transaksi Penjualan (POS)", true);
        this.currentUser = user;
        setSize(1000, 600);
        setLocationRelativeTo(parent);
        productTableModel = new ProductTableModel();
        tblProducts = new JTable(productTableModel);
        cartTableModel = new CartTableModel(cartService);
        tblCart = new JTable(cartTableModel);
        initUI();
        initEvents();
        loadCategories();
        loadProducts();
        updateTotal();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // TOP
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("Point of Sale - E-Commerce Desktop");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblInfoUser.setText("Kasir: " + currentUser.getFullName() + " (" + currentUser.getUsername() + ")");
        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(lblInfoUser, BorderLayout.EAST);
        
        // LEFT: Produk
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Daftar Produk"));
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Kategori:"));
        filterPanel.add(cbCategoryFilter);
        filterPanel.add(new JLabel("Cari:"));
        filterPanel.add(txtSearch);
        filterPanel.add(btnSearch);
        filterPanel.add(btnReset);
        JScrollPane scrollProduk = new JScrollPane(tblProducts);
        JPanel panelAddCart = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelAddCart.add(btnAddToCart);
        leftPanel.add(filterPanel, BorderLayout.NORTH);
        leftPanel.add(scrollProduk, BorderLayout.CENTER);
        leftPanel.add(panelAddCart, BorderLayout.SOUTH);
        
        // RIGHT: Keranjang
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Keranjang Belanja"));
        JScrollPane scrollCart = new JScrollPane(tblCart);
        JPanel panelCartButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCartButtons.add(btnRemoveFromCart);
        panelCartButtons.add(btnViewCart);
        JPanel panelTotalCheckout = new JPanel(new BorderLayout());
        JPanel panelTotal = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTotal.add(lblTotalBefore);
        JPanel panelCheckout = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelCheckout.add(btnCheckout);
        panelTotalCheckout.add(panelTotal, BorderLayout.WEST);
        panelTotalCheckout.add(panelCheckout, BorderLayout.EAST);
        rightPanel.add(scrollCart, BorderLayout.CENTER);
        rightPanel.add(panelCartButtons, BorderLayout.NORTH);
        rightPanel.add(panelTotalCheckout, BorderLayout.SOUTH);
        
        // CENTER: Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setResizeWeight(0.5);
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    private void initEvents() {
        btnSearch.addActionListener(e -> searchProducts());
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cbCategoryFilter.setSelectedIndex(0);
            loadProducts();
        });
        btnAddToCart.addActionListener(e -> addSelectedProductToCart());
        btnRemoveFromCart.addActionListener(e -> removeSelectedCartItem());
        btnViewCart.addActionListener(e -> openCartDialog());
        btnCheckout.addActionListener(e -> doCheckout());
    }

    private void loadCategories() {
        categories = productService.getAllActiveCategories();
        cbCategoryFilter.removeAllItems();
        cbCategoryFilter.addItem(null); // semua kategori
        for (Category c : categories) {
            cbCategoryFilter.addItem(c);
        }
    }

    private void loadProducts() {
        products = productService.getAllProducts();
        productTableModel.setData(products);
    }

    private void searchProducts() {
        String keyword = txtSearch.getText().trim();
        Category selected = (Category) cbCategoryFilter.getSelectedItem();
        Integer catId = selected != null ? selected.getId() : null;
        products = productService.searchProducts(keyword, catId);
        productTableModel.setData(products);
    }

    private void addSelectedProductToCart() {
        int row = tblProducts.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih produk terlebih dahulu.");
            return;
        }
        Product p = products.get(row);
        
        // Cek status produk
        if (!"ACTIVE".equalsIgnoreCase(p.getStatus())) {
            JOptionPane.showMessageDialog(this, "Produk tidak aktif.");
            return;
        }
        
        // Cek stok
        if (p.getStock() <= 0) {
            JOptionPane.showMessageDialog(this, "Stok produk habis.");
            return;
        }
        
        String qtyStr = JOptionPane.showInputDialog(this,
                "Masukkan jumlah:", "1");
        if (qtyStr == null)
            return;
        
        int qty;
        try {
            qty = Integer.parseInt(qtyStr);
            if (qty <= 0)
                throw new NumberFormatException();
            if (qty > p.getStock()) {
                JOptionPane.showMessageDialog(this, "Stok tidak mencukupi. Stok tersedia: " + p.getStock());
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah harus angka > 0.");
            return;
        }
        
        cartService.addItem(p, qty);
        cartTableModel.fireTableDataChanged();
        updateTotal();
    }

    private void removeSelectedCartItem() {
        int row = tblCart.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item keranjang yang akan dihapus.");
            return;
        }
        CartItem ci = cartService.getItems().get(row);
        cartService.removeItem(ci.getProduct());
        cartTableModel.fireTableDataChanged();
        updateTotal();
    }

    private void openCartDialog() {
        CartDialog dlg = new CartDialog((Dialog) this, cartService);
        dlg.setVisible(true);
        cartTableModel.fireTableDataChanged();
        updateTotal();
    }

    private void updateTotal() {
        double total = cartService.getTotalBeforeDiscount();
        lblTotalBefore.setText("Total Sebelum Diskon: " + FormatUtil.formatCurrency(total));
    }

    private void doCheckout() {
        if (cartService.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong.");
            return;
        }
        
        String[] methods = { "CASH", "TRANSFER", "QRIS" };
        String payment = (String) JOptionPane.showInputDialog(this,
                "Pilih metode pembayaran:",
                "Metode Pembayaran",
                JOptionPane.QUESTION_MESSAGE,
                null,
                methods,
                methods[0]);
        if (payment == null)
            return;
        
        String note = JOptionPane.showInputDialog(this,
                "Catatan (opsional):", "");
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Lanjutkan checkout?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION)
            return;
        
        int orderId = orderService.checkout(currentUser, cartService, payment, note);
        if (orderId <= 0) {
            JOptionPane.showMessageDialog(this, "Checkout gagal. Silakan coba lagi.");
        } else {
            JOptionPane.showMessageDialog(this, "Checkout berhasil. ID Order: " + orderId);
            cartTableModel.fireTableDataChanged();
            updateTotal();
            loadProducts(); // refresh stok
        }
    }

    private static class ProductTableModel extends AbstractTableModel {
        private final String[] cols = { "Kode", "Nama", "Kategori", "Harga", "Stok" };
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
            return cols.length;
        }

        @Override
        public String getColumnName(int column) {
            return cols[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Product p = data.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> p.getCode();
                case 1 -> p.getName();
                case 2 -> p.getCategory() != null ? p.getCategory().getName() : "";
                case 3 -> p.getPrice();
                case 4 -> p.getStock();
                default -> null;
            };
        }
    }

    private static class CartTableModel extends AbstractTableModel {
        private final String[] cols = { "Produk", "Harga", "Qty", "Subtotal" };
        private final CartService cartService;

        public CartTableModel(CartService cartService) {
            this.cartService = cartService;
        }

        @Override
        public int getRowCount() {
            return cartService.getItems().size();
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
            CartItem ci = cartService.getItems().get(rowIndex);
            return switch (columnIndex) {
                case 0 -> ci.getProduct().getName();
                case 1 -> ci.getProduct().getPrice();
                case 2 -> ci.getQuantity();
                case 3 -> ci.getSubtotalBeforeDiscount();
                default -> null;
            };
        }
    }
}