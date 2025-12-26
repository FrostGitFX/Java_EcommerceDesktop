package id.ac.uin.ecommerce.view;

import id.ac.uin.ecommerce.model.CartItem;
import id.ac.uin.ecommerce.service.CartService;
import id.ac.uin.ecommerce.util.FormatUtil;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;

public class CartDialog extends JDialog {
    private final CartService cartService;
    private final JTable table;
    private final CartTableModel tableModel;
    private final JLabel lblTotal = new JLabel("Total: Rp 0");
    private final JButton btnRemove = new JButton("Hapus Item");
    private final JButton btnClear = new JButton("Kosongkan");
    private final JButton btnClose = new JButton("Tutup");

    // Constructor untuk dipanggil dari Frame
    public CartDialog(Frame parent, CartService cartService) {
        super(parent, "Keranjang Belanja", true);
        this.cartService = cartService;
        setSize(700, 400);
        setLocationRelativeTo(parent);
        tableModel = new CartTableModel(cartService);
        table = new JTable(tableModel);
        initUI();
        initEvents();
        refreshTotal();
    }

    // Constructor untuk dipanggil dari Dialog
    public CartDialog(Dialog parent, CartService cartService) {
        super(parent, "Keranjang Belanja", true);
        this.cartService = cartService;
        setSize(700, 400);
        setLocationRelativeTo(parent);
        tableModel = new CartTableModel(cartService);
        table = new JTable(tableModel);
        initUI();
        initEvents();
        refreshTotal();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel lblTitle = new JLabel("Keranjang Belanja");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(lblTitle, BorderLayout.WEST);
        
        JScrollPane scrollPane = new JScrollPane(table);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel panelButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelButtons.add(btnRemove);
        panelButtons.add(btnClear);
        
        JPanel panelTotal = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panelTotal.add(lblTotal);
        panelTotal.add(btnClose);
        
        bottomPanel.add(panelButtons, BorderLayout.WEST);
        bottomPanel.add(panelTotal, BorderLayout.EAST);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }

    private void initEvents() {
        btnRemove.addActionListener(e -> removeSelected());
        btnClear.addActionListener(e -> clearCart());
        btnClose.addActionListener(e -> dispose());
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item yang akan dihapus.");
            return;
        }
        CartItem ci = cartService.getItems().get(row);
        cartService.removeItem(ci.getProduct());
        tableModel.fireTableDataChanged();
        refreshTotal();
    }

    private void clearCart() {
        if (cartService.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang sudah kosong.");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin mengosongkan keranjang?", 
                "Konfirmasi", 
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            cartService.clear();
            tableModel.fireTableDataChanged();
            refreshTotal();
        }
    }

    private void refreshTotal() {
        double total = cartService.getTotalBeforeDiscount();
        lblTotal.setText("Total: " + FormatUtil.formatCurrency(total));
    }

    private static class CartTableModel extends AbstractTableModel {
        private final String[] cols = { "Produk", "Harga Satuan", "Qty", "Subtotal" };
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
                case 1 -> FormatUtil.formatCurrency(ci.getProduct().getPrice());
                case 2 -> ci.getQuantity();
                case 3 -> FormatUtil.formatCurrency(ci.getSubtotalBeforeDiscount());
                default -> null;
            };
        }
    }
}