package id.ac.uin.ecommerce.view;

import id.ac.uin.ecommerce.model.User;
import id.ac.uin.ecommerce.service.AuditLogService;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    // Warna tema toko modern
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private static final Color ACCENT_COLOR = new Color(46, 204, 113);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color CARD_COLOR = Color.WHITE;
    
    private final User currentUser;
    private final AuditLogService auditService = new AuditLogService();
    private JLabel lblStatusUser;

    public MainFrame(User user) {
        this.currentUser = user;
        setTitle("E-Commerce Desktop - " + user.getUsername());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        
        // Log login
        auditService.logLogin(currentUser, "User login ke sistem");
        
        initUI();
    }

    private void initUI() {
        // Set background color
        getContentPane().setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout());

        // ===== MENU BAR =====
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(PRIMARY_COLOR);
        menuBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JMenu menuFile = createStyledMenu("File");
        JMenuItem miLogout = createStyledMenuItem("Logout");
        JMenuItem miExit = createStyledMenuItem("Keluar");
        menuFile.add(miLogout);
        menuFile.addSeparator();
        menuFile.add(miExit);

        JMenu menuMaster = createStyledMenu("Master Data");
        JMenuItem miCategory = createStyledMenuItem("Kategori Produk");
        JMenuItem miProduct = createStyledMenuItem("Produk");
        JMenuItem miDiscount = createStyledMenuItem("Diskon");
        JMenuItem miUser = createStyledMenuItem("Manajemen User");
        menuMaster.add(miCategory);
        menuMaster.add(miProduct);
        menuMaster.add(miDiscount);
        menuMaster.addSeparator();
        menuMaster.add(miUser);

        JMenu menuTransaksi = createStyledMenu("Transaksi");
        JMenuItem miPenjualan = createStyledMenuItem("Penjualan (POS)");
        menuTransaksi.add(miPenjualan);

        JMenu menuLaporan = createStyledMenu("Laporan");
        JMenuItem miLaporanPenjualan = createStyledMenuItem("Laporan Penjualan");
        JMenuItem miAuditLog = createStyledMenuItem("Audit Log");
        menuLaporan.add(miLaporanPenjualan);
        menuLaporan.add(miAuditLog);

        menuBar.add(menuFile);
        menuBar.add(menuMaster);
        menuBar.add(menuTransaksi);
        menuBar.add(menuLaporan);
        setJMenuBar(menuBar);

        // ===== DASHBOARD PANEL =====
        JPanel dashboardPanel = new JPanel(new BorderLayout(20, 20));
        dashboardPanel.setBackground(BACKGROUND_COLOR);
        dashboardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        headerPanel.setLayout(new BorderLayout());

        JLabel lblWelcome = new JLabel("SELAMAT DATANG DI IMPIANSAJA - STORE");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblRole = new JLabel("Role: " + currentUser.getRole() + " | " + currentUser.getFullName());
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblRole.setForeground(new Color(236, 240, 241));
        lblRole.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel headerTextPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        headerTextPanel.setBackground(PRIMARY_COLOR);
        headerTextPanel.add(lblWelcome);
        headerTextPanel.add(lblRole);

        headerPanel.add(headerTextPanel, BorderLayout.CENTER);

        // Cards Panel
        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        cardsPanel.setBackground(BACKGROUND_COLOR);

        // Card 1: Master Data
        JPanel cardMaster = createDashboardCard(
            "MASTER DATA",
            "Kelola Kategori, Produk, dan Diskon",
            PRIMARY_COLOR
        );

        // Card 2: Transaksi
        JPanel cardTransaksi = createDashboardCard(
            "TRANSAKSI",
            "Point of Sale - Proses Penjualan",
            ACCENT_COLOR
        );

        // Card 3: Laporan
        JPanel cardLaporan = createDashboardCard(
            "LAPORAN",
            "Lihat Laporan Penjualan dan Audit Log",
            SECONDARY_COLOR
        );

        // Card 4: Info
        JPanel cardInfo = createInfoCard();

        cardsPanel.add(cardMaster);
        cardsPanel.add(cardTransaksi);
        cardsPanel.add(cardLaporan);
        cardsPanel.add(cardInfo);

        dashboardPanel.add(headerPanel, BorderLayout.NORTH);
        dashboardPanel.add(cardsPanel, BorderLayout.CENTER);

        add(dashboardPanel, BorderLayout.CENTER);

        // ===== STATUS BAR =====
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(52, 73, 94));
        statusBar.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        
        lblStatusUser = new JLabel("Login sebagai: " + currentUser.getUsername() + 
                                   " (" + currentUser.getRole() + ")");
        lblStatusUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStatusUser.setForeground(Color.WHITE);
        
        JLabel lblTime = new JLabel("🕐 " + java.time.LocalDateTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm")));
        lblTime.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTime.setForeground(new Color(189, 195, 199));
        
        statusBar.add(lblStatusUser, BorderLayout.WEST);
        statusBar.add(lblTime, BorderLayout.EAST);
        
        add(statusBar, BorderLayout.SOUTH);

        // ===== EVENT HANDLERS =====
        miExit.addActionListener(e -> doExit());
        miLogout.addActionListener(e -> doLogout());
        miCategory.addActionListener(e -> openCategoryManagement());
        miProduct.addActionListener(e -> openProductManagement());
        miDiscount.addActionListener(e -> openDiscountManagement());
        miUser.addActionListener(e -> openUserManagement());
        miPenjualan.addActionListener(e -> openSalesFrame());
        miLaporanPenjualan.addActionListener(e -> openReportFrame());
        miAuditLog.addActionListener(e -> openAuditLogFrame());

        // ===== AKSES ROLE =====
        if (!currentUser.isAdmin()) {
            menuMaster.setEnabled(false);
        }
    }

    private JMenu createStyledMenu(String text) {
        JMenu menu = new JMenu(text);
        menu.setFont(new Font("Segoe UI", Font.BOLD, 13));
        menu.setForeground(Color.WHITE);
        menu.setOpaque(true);
        menu.setBackground(PRIMARY_COLOR);
        return menu;
    }

    private JMenuItem createStyledMenuItem(String text) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        item.setBackground(Color.WHITE);
        item.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return item;
    }

    private JPanel createDashboardCard(String title, String description, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Accent bar
        JPanel accentBar = new JPanel();
        accentBar.setBackground(accentColor);
        accentBar.setPreferredSize(new Dimension(5, 0));

        JPanel contentPanel = new JPanel(new BorderLayout(0, 10));
        contentPanel.setBackground(CARD_COLOR);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(new Color(52, 73, 94));

        JLabel lblDesc = new JLabel("<html>" + description + "</html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(new Color(127, 140, 141));

        contentPanel.add(lblTitle, BorderLayout.NORTH);
        contentPanel.add(lblDesc, BorderLayout.CENTER);

        card.add(accentBar, BorderLayout.WEST);
        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createInfoCard() {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBackground(new Color(241, 196, 15));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(243, 156, 18), 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblTitle = new JLabel("ℹ️ INFORMASI SISTEM");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);

        JTextArea txtInfo = new JTextArea(
            "Sistem E-Commerce Desktop\n" +
            "Versi: 1.0.0\n\n" +
            "Fitur:\n" +
            "• Manajemen Produk & Kategori\n" +
            "• Point of Sale (POS)\n" +
            "• Laporan Penjualan\n" +
            "• Audit Log Aktivitas\n" +
            "• Sistem Diskon Otomatis"
        );
        txtInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtInfo.setForeground(Color.WHITE);
        txtInfo.setBackground(new Color(241, 196, 15));
        txtInfo.setEditable(false);
        txtInfo.setFocusable(false);
        txtInfo.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel contentPanel = new JPanel(new BorderLayout(0, 5));
        contentPanel.setBackground(new Color(241, 196, 15));
        contentPanel.add(lblTitle, BorderLayout.NORTH);
        contentPanel.add(txtInfo, BorderLayout.CENTER);

        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    private void doExit() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin keluar dari aplikasi?",
            "Konfirmasi Keluar",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            auditService.logLogout(currentUser, "User logout dari sistem");
            System.exit(0);
        }
    }

    private void doLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin logout?",
            "Konfirmasi Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            auditService.logLogout(currentUser, "User logout dari sistem");
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    private void openCategoryManagement() {
        new CategoryManagementFrame(this, currentUser).setVisible(true);
    }

    private void openProductManagement() {
        new ProductManagementFrame(this, currentUser).setVisible(true);
    }

    private void openDiscountManagement() {
        new DiscountManagementFrame(this).setVisible(true);
    }

    private void openUserManagement() {
        new UserManagementFrame(this).setVisible(true);
    }

    private void openSalesFrame() {
        new SalesFrame(this, currentUser).setVisible(true);
    }

    private void openReportFrame() {
        new ReportFrame(this).setVisible(true);
    }

    private void openAuditLogFrame() {
        new AuditLogFrame(this).setVisible(true);
    }
}