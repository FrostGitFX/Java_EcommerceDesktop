package id.ac.uin.ecommerce.view;

import id.ac.uin.ecommerce.model.AuditLog;
import id.ac.uin.ecommerce.service.AuditLogService;
import id.ac.uin.ecommerce.util.FormatUtil;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AuditLogFrame extends JDialog {
    // Warna tema toko modern
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185); // Biru toko
    private static final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private static final Color ACCENT_COLOR = new Color(46, 204, 113); // Hijau
    private static final Color DANGER_COLOR = new Color(231, 76, 60); // Merah
    private static final Color WARNING_COLOR = new Color(241, 196, 15); // Kuning
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color CARD_COLOR = Color.WHITE;
    
    private final AuditLogService auditService = new AuditLogService();
    private final JTable table;
    private final AuditLogTableModel tableModel;
    private final JTextField txtFrom = new JTextField(10);
    private final JTextField txtTo = new JTextField(10);
    private final JComboBox<String> cbAction = new JComboBox<>(new String[]{
        "Semua", "LOGIN", "LOGOUT", "INSERT", "UPDATE", "DELETE"
    });
    private final JComboBox<String> cbTable = new JComboBox<>(new String[]{
        "Semua", "users", "products", "categories", "orders"
    });
    private final JButton btnFilter = new JButton("🔍 Filter");
    private final JButton btnReset = new JButton("🔄 Reset");
    private final JButton btnExport = new JButton("📊 Export CSV");
    private final JButton btnClose = new JButton("✖ Tutup");
    private List<AuditLog> logs = new ArrayList<>();

    public AuditLogFrame(Frame parent) {
        super(parent, "Audit Log - Catatan Aktivitas Sistem", true);
        setSize(1100, 600);
        setLocationRelativeTo(parent);
        
        tableModel = new AuditLogTableModel();
        table = new JTable(tableModel);
        
        initUI();
        initEvents();
        initDefaultDates();
        loadData();
    }

    private void initUI() {
        // Set background color
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ===== HEADER PANEL =====
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel("📋 AUDIT LOG - CATATAN AKTIVITAS");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        
        JLabel lblSubtitle = new JLabel("Monitor semua aktivitas pengguna dalam sistem");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(236, 240, 241));
        
        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setBackground(PRIMARY_COLOR);
        titlePanel.add(lblTitle);
        titlePanel.add(lblSubtitle);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);

        // ===== FILTER PANEL =====
        JPanel filterCard = new JPanel();
        filterCard.setBackground(CARD_COLOR);
        filterCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        filterCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // From Date
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblFrom = new JLabel("📅 Dari:");
        lblFrom.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterCard.add(lblFrom, gbc);
        
        gbc.gridx = 1;
        styleTextField(txtFrom);
        filterCard.add(txtFrom, gbc);

        // To Date
        gbc.gridx = 2;
        JLabel lblTo = new JLabel("📅 Sampai:");
        lblTo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterCard.add(lblTo, gbc);
        
        gbc.gridx = 3;
        styleTextField(txtTo);
        filterCard.add(txtTo, gbc);

        // Action
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblAction = new JLabel("⚡ Aksi:");
        lblAction.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterCard.add(lblAction, gbc);
        
        gbc.gridx = 1;
        styleComboBox(cbAction);
        filterCard.add(cbAction, gbc);

        // Table
        gbc.gridx = 2;
        JLabel lblTable = new JLabel("📊 Tabel:");
        lblTable.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterCard.add(lblTable, gbc);
        
        gbc.gridx = 3;
        styleComboBox(cbTable);
        filterCard.add(cbTable, gbc);

        // Buttons
        gbc.gridx = 4; gbc.gridy = 0; gbc.gridheight = 2;
        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        buttonPanel.setBackground(CARD_COLOR);
        
        styleButton(btnFilter, PRIMARY_COLOR);
        styleButton(btnReset, SECONDARY_COLOR);
        
        buttonPanel.add(btnFilter);
        buttonPanel.add(btnReset);
        filterCard.add(buttonPanel, gbc);

        // ===== TABLE PANEL =====
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(CARD_COLOR);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Style table
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(52, 73, 94));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.setSelectionBackground(new Color(174, 214, 241));
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(new Color(189, 195, 199));
        table.setShowGrid(true);

        // Custom cell renderer untuk action column
        table.getColumnModel().getColumn(2).setCellRenderer(new ActionCellRenderer());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // ===== BOTTOM PANEL =====
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomPanel.setBackground(BACKGROUND_COLOR);
        
        styleButton(btnExport, ACCENT_COLOR);
        styleButton(btnClose, DANGER_COLOR);
        
        bottomPanel.add(btnExport);
        bottomPanel.add(btnClose);

        // ===== ASSEMBLE =====
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(BACKGROUND_COLOR);
        centerPanel.add(filterCard, BorderLayout.NORTH);
        centerPanel.add(tableCard, BorderLayout.CENTER);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void styleButton(JButton btn, Color bgColor) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(120, 35));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor);
            }
        });
    }

    private void styleTextField(JTextField txt) {
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txt.setPreferredSize(new Dimension(100, 30));
        txt.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }

    private void styleComboBox(JComboBox<?> cb) {
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cb.setPreferredSize(new Dimension(120, 30));
        cb.setBackground(Color.WHITE);
    }

    private void initEvents() {
        btnFilter.addActionListener(e -> loadData());
        btnReset.addActionListener(e -> {
            initDefaultDates();
            cbAction.setSelectedIndex(0);
            cbTable.setSelectedIndex(0);
            loadData();
        });
        btnExport.addActionListener(e -> exportToCSV());
        btnClose.addActionListener(e -> dispose());
    }

    private void initDefaultDates() {
        LocalDate today = LocalDate.now();
        txtFrom.setText(today.minusDays(7).toString());
        txtTo.setText(today.toString());
    }

    private void loadData() {
        try {
            LocalDate from = LocalDate.parse(txtFrom.getText().trim());
            LocalDate to = LocalDate.parse(txtTo.getText().trim());
            
            String action = cbAction.getSelectedIndex() == 0 ? null : (String) cbAction.getSelectedItem();
            String tableName = cbTable.getSelectedIndex() == 0 ? null : (String) cbTable.getSelectedItem();
            
            logs = auditService.getAuditLogs(from, to, action, tableName);
            tableModel.setData(logs);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Format tanggal salah. Gunakan: yyyy-mm-dd",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportToCSV() {
        if (logs == null || logs.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Tidak ada data untuk diexport.",
                "Info",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Audit Log ke CSV");
        chooser.setSelectedFile(new java.io.File("audit_log_" + LocalDate.now() + ".csv"));
        
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try (java.io.FileWriter writer = new java.io.FileWriter(chooser.getSelectedFile())) {
                // Header
                writer.append("ID,Username,Action,Table,Record ID,Description,Created At\n");
                
                // Data
                for (AuditLog log : logs) {
                    writer.append(String.valueOf(log.getId())).append(",");
                    writer.append(safe(log.getUsername())).append(",");
                    writer.append(safe(log.getAction())).append(",");
                    writer.append(safe(log.getTableName())).append(",");
                    writer.append(log.getRecordId() != null ? String.valueOf(log.getRecordId()) : "").append(",");
                    writer.append(safe(log.getDescription())).append(",");
                    writer.append(FormatUtil.formatDateTime(log.getCreatedAt())).append("\n");
                }
                
                writer.flush();
                JOptionPane.showMessageDialog(this,
                    "Export berhasil!\nFile: " + chooser.getSelectedFile().getAbsolutePath(),
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error saat export: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String safe(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"")) {
            s = s.replace("\"", "\"\"");
            return "\"" + s + "\"";
        }
        return s;
    }

    // Custom cell renderer for Action column
    private static class ActionCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected && value != null) {
                String action = value.toString();
                switch (action) {
                    case "INSERT":
                        setBackground(new Color(46, 204, 113, 50));
                        setForeground(new Color(39, 174, 96));
                        break;
                    case "UPDATE":
                        setBackground(new Color(52, 152, 219, 50));
                        setForeground(new Color(41, 128, 185));
                        break;
                    case "DELETE":
                        setBackground(new Color(231, 76, 60, 50));
                        setForeground(new Color(192, 57, 43));
                        break;
                    case "LOGIN":
                        setBackground(new Color(155, 89, 182, 50));
                        setForeground(new Color(142, 68, 173));
                        break;
                    case "LOGOUT":
                        setBackground(new Color(149, 165, 166, 50));
                        setForeground(new Color(127, 140, 141));
                        break;
                    default:
                        setBackground(Color.WHITE);
                        setForeground(Color.BLACK);
                }
                setFont(new Font("Segoe UI", Font.BOLD, 11));
            }
            
            setHorizontalAlignment(CENTER);
            return c;
        }
    }

    // Table Model
    private static class AuditLogTableModel extends AbstractTableModel {
        private final String[] columns = {
            "ID", "Username", "Aksi", "Tabel", "Record ID", "Deskripsi", "Waktu"
        };
        private List<AuditLog> data = new ArrayList<>();

        public void setData(List<AuditLog> logs) {
            this.data = logs != null ? logs : new ArrayList<>();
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
            AuditLog log = data.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> log.getId();
                case 1 -> log.getUsername();
                case 2 -> log.getAction();
                case 3 -> log.getTableName();
                case 4 -> log.getRecordId() != null ? log.getRecordId() : "-";
                case 5 -> log.getDescription();
                case 6 -> FormatUtil.formatDateTime(log.getCreatedAt());
                default -> null;
            };
        }
    }
}