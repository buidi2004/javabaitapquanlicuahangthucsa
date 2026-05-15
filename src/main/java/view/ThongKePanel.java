package view;

import dao.HoaDonDAO;
import dao.SanPhamDAO;
import helper.ExcelHelper;
import helper.FormatHelper;
import helper.UIHelper;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.HoaDon;
import model.SanPham;

public class ThongKePanel extends JPanel {
    private SanPhamDAO sanPhamDAO;
    private HoaDonDAO hoaDonDAO;
    private JTable tableLowStock, tableExpiry, tableTopSP, tableHistory, tableHistoryDetail;
    private DefaultTableModel modelLowStock, modelExpiry, modelTopSP, modelHistory, modelHistoryDetail;
    private JLabel lblDoanhThuNgay, lblDoanhThuThang;
    private JTextField txtNgay, txtThang;
    private JTabbedPane tabPane;

    public ThongKePanel() {
        sanPhamDAO = new SanPhamDAO();
        hoaDonDAO = new HoaDonDAO();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIHelper.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // TOP: Date Filter Card
        ImageIcon iconTK = new ImageIcon(getClass().getResource("/icons/ic_stats.png"));
        iconTK = new ImageIcon(iconTK.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH));
        JPanel filterCard = UIHelper.createCardPanel(" BỘ LỘC THỐNG KÊ ", iconTK);
        JPanel filterContent = new JPanel(new GridLayout(1, 2, 20, 0));
        filterContent.setOpaque(false);

        // Doanh thu theo ngay
        JPanel ngayPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ngayPanel.setOpaque(false);
        ngayPanel.add(new JLabel("Ngày:"));
        txtNgay = new JTextField(LocalDate.now().toString(), 10);
        UIHelper.setupIconTextField(txtNgay, "📅", "");
        JButton btnNgay = UIHelper.createButton("LỌC", "🔍", UIHelper.PRIMARY_COLOR);
        lblDoanhThuNgay = new JLabel("0 VND");
        lblDoanhThuNgay.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblDoanhThuNgay.setForeground(new Color(40, 167, 69));
        ngayPanel.add(txtNgay); ngayPanel.add(btnNgay); ngayPanel.add(lblDoanhThuNgay);

        // Doanh thu theo thang
        JPanel thangPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        thangPanel.setOpaque(false);
        thangPanel.add(new JLabel("Tháng:"));
        txtThang = new JTextField(LocalDate.now().toString().substring(0, 7), 10);
        UIHelper.setupIconTextField(txtThang, "📅", "");
        JButton btnThang = UIHelper.createButton("LỌC", "🔍", UIHelper.PRIMARY_COLOR);
        lblDoanhThuThang = new JLabel("0 VND");
        lblDoanhThuThang.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblDoanhThuThang.setForeground(new Color(40, 167, 69));
        thangPanel.add(txtThang); thangPanel.add(btnThang); thangPanel.add(lblDoanhThuThang);

        filterContent.add(ngayPanel);
        filterContent.add(thangPanel);
        filterCard.add(filterContent, BorderLayout.CENTER);

        // CENTER: 3 Cards
        JPanel centerPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        centerPanel.setOpaque(false);

        // Top san pham ban chay Card
        JPanel panelTop = UIHelper.createCardPanel(" 🏆 TOP 5 BÁN CHẠY ", iconTK);
        modelTopSP = new DefaultTableModel(new Object[]{"Mã SP", "Tên SP", "Đã bán", "Doanh thu"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableTopSP = new JTable(modelTopSP);
        UIHelper.styleTable(tableTopSP);
        UIHelper.rightAlignColumns(tableTopSP, 2, 3);
        JScrollPane scrollTop = new JScrollPane(tableTopSP);
        UIHelper.styleScrollPane(scrollTop);
        panelTop.add(scrollTop, BorderLayout.CENTER);

        // Hang sap het Card
        JPanel panelLowStock = UIHelper.createCardPanel(" ⚠️ SẮP HẾT HÀNG ", iconTK);
        modelLowStock = new DefaultTableModel(new Object[]{"Mã SP", "Tên SP", "Số lượng"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableLowStock = new JTable(modelLowStock);
        UIHelper.styleTable(tableLowStock);
        UIHelper.rightAlignColumns(tableLowStock, 2);
        JScrollPane scrollLow = new JScrollPane(tableLowStock);
        UIHelper.styleScrollPane(scrollLow);
        panelLowStock.add(scrollLow, BorderLayout.CENTER);

        // Hang sap het han Card
        JPanel panelExpiry = UIHelper.createCardPanel(" ⏳ SẮP HẾT HẠN ", iconTK);
        modelExpiry = new DefaultTableModel(new Object[]{"Mã SP", "Tên SP", "Hạn SD"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableExpiry = new JTable(modelExpiry);
        UIHelper.styleTable(tableExpiry);
        UIHelper.applySmartAlerts(tableExpiry, 2, -1);
        JScrollPane scrollExp = new JScrollPane(tableExpiry);
        UIHelper.styleScrollPane(scrollExp);
        panelExpiry.add(scrollExp, BorderLayout.CENTER);

        centerPanel.add(panelTop);
        centerPanel.add(panelLowStock);
        centerPanel.add(panelExpiry);

        // BOTTOM: Xuất Excel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setOpaque(false);
        JButton btnExcel = UIHelper.createButton("XUẤT DANH SÁCH RA EXCEL", "📊", new Color(33, 115, 70));
        btnExcel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        bottomPanel.add(btnExcel);

        // --- TAB 1: OVERVIEW & DASHBOARD ---
        JPanel overviewTab = new JPanel(new BorderLayout(15, 15));
        overviewTab.setOpaque(false);
        overviewTab.add(filterCard, BorderLayout.NORTH);
        overviewTab.add(centerPanel, BorderLayout.CENTER);
        overviewTab.add(bottomPanel, BorderLayout.SOUTH);

        // --- TAB 2: INVOICE HISTORY ---
        JPanel historyTab = new JPanel(new BorderLayout(15, 15));
        historyTab.setOpaque(false);
        historyTab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel historyCard = UIHelper.createCardPanel(" LỊCH SỬ HÓA ĐƠN BÁN HÀNG ", iconTK);
        modelHistory = new DefaultTableModel(new Object[]{"Mã HĐ", "Ngày Lập", "Tổng Tiền", "Khách Hàng", "Người Lập"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableHistory = new JTable(modelHistory);
        UIHelper.styleTable(tableHistory);
        UIHelper.rightAlignColumns(tableHistory, 2);
        JScrollPane scrollHistory = new JScrollPane(tableHistory);
        UIHelper.styleScrollPane(scrollHistory);
        historyCard.add(scrollHistory, BorderLayout.CENTER);
        
        JButton btnViewDetail = UIHelper.createButton("XEM CHI TIẾT ĐƠN HÀNG", "📝", UIHelper.PRIMARY_COLOR);
        btnViewDetail.addActionListener(e -> showInvoiceDetail());
        historyCard.add(btnViewDetail, BorderLayout.SOUTH);
        historyTab.add(historyCard, BorderLayout.CENTER);

        // --- TAB 3: STOCK MOVEMENT DETAIL ---
        JPanel movementTab = new JPanel(new BorderLayout(15, 15));
        movementTab.setOpaque(false);
        movementTab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel movementCard = UIHelper.createCardPanel(" CHI TIẾT XUẤT/NHẬP HÀNG (SỐ LƯỢNG) ", iconTK);
        modelHistoryDetail = new DefaultTableModel(new Object[]{"Mã HĐ", "Tên SP", "Số Lượng", "Đơn Giá", "Thành Tiền"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableHistoryDetail = new JTable(modelHistoryDetail);
        UIHelper.styleTable(tableHistoryDetail);
        UIHelper.rightAlignColumns(tableHistoryDetail, 2, 3, 4);
        JScrollPane scrollDetail = new JScrollPane(tableHistoryDetail);
        UIHelper.styleScrollPane(scrollDetail);
        movementCard.add(scrollDetail, BorderLayout.CENTER);
        movementTab.add(movementCard, BorderLayout.CENTER);

        // --- ASSEMBLE TABS ---
        tabPane = new JTabbedPane();
        tabPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabPane.addTab("TỔNG QUAN", overviewTab);
        tabPane.addTab("LỊCH SỬ HÓA ĐƠN", historyTab);
        tabPane.addTab("CHI TIẾT XUẤT/NHẬP", movementTab);
        
        add(tabPane, BorderLayout.CENTER);

        // Events
        btnNgay.addActionListener(e -> {
            double dt = hoaDonDAO.getDoanhThuTheoNgay(txtNgay.getText().trim());
            lblDoanhThuNgay.setText(FormatHelper.formatCurrency(dt));
        });

        btnThang.addActionListener(e -> {
            double dt = hoaDonDAO.getDoanhThuTheoThang(txtThang.getText().trim());
            lblDoanhThuThang.setText(FormatHelper.formatCurrency(dt));
        });

        btnExcel.addActionListener(e -> {
            String path = System.getProperty("user.dir") + "/DanhSachSanPham.xlsx";
            if (ExcelHelper.exportSanPham(sanPhamDAO.getAll(), path)) {
                JOptionPane.showMessageDialog(this, "Da xuat file tai:\n" + path);
                try {
                    Desktop.getDesktop().open(new java.io.File(path));
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Loi xuat Excel!", "Loi", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public void loadData() {
        // Top san pham
        modelTopSP.setRowCount(0);
        for (Object[] row : hoaDonDAO.getTopSanPham(5))
            modelTopSP.addRow(new Object[]{row[0], row[1], row[2], FormatHelper.formatCurrency((double) row[3])});

        List<SanPham> all = sanPhamDAO.getAll();

        // Low stock
        modelLowStock.setRowCount(0);
        all.stream().filter(sp -> sp.getSoLuongTon() < 5)
           .forEach(sp -> modelLowStock.addRow(new Object[]{sp.getMaSP(), sp.getTenSP(), sp.getSoLuongTon()}));

        // Near expiry
        LocalDate now = LocalDate.now();
        LocalDate next30 = now.plusDays(30);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        modelExpiry.setRowCount(0);
        all.stream().filter(sp -> sp.getHanSuDung() != null && !sp.getHanSuDung().isEmpty())
           .forEach(sp -> {
               try {
                   LocalDate exp = LocalDate.parse(sp.getHanSuDung(), fmt);
                   if (!exp.isBefore(now) && !exp.isAfter(next30))
                       modelExpiry.addRow(new Object[]{sp.getMaSP(), sp.getTenSP(), sp.getHanSuDung()});
               } catch (Exception ignored) {}
           });

        // History
        modelHistory.setRowCount(0);
        modelHistoryDetail.setRowCount(0);
        List<HoaDon> allHD = hoaDonDAO.getAll();
        for (HoaDon hd : allHD) {
            modelHistory.addRow(new Object[]{hd.getMaHD(), hd.getNgayLap(), FormatHelper.formatCurrency(hd.getTongTien()), hd.getMaKH(), hd.getNguoiLap()});
            
            // Collect details for Tab 3
            for (model.ChiTietHoaDon ct : hoaDonDAO.getChiTiet(hd.getMaHD())) {
                modelHistoryDetail.addRow(new Object[]{
                    ct.getMaHD(), 
                    ct.getTenSP(), 
                    ct.getSoLuong(), 
                    FormatHelper.formatCurrency(ct.getDonGia()), 
                    FormatHelper.formatCurrency(ct.getThanhTien())
                });
            }
        }

        // Tính doanh thu tháng hiện tại
        String thangHienTai = LocalDate.now().toString().substring(0, 7);
        lblDoanhThuThang.setText(FormatHelper.formatCurrency(hoaDonDAO.getDoanhThuTheoThang(thangHienTai)));
        lblDoanhThuNgay.setText(FormatHelper.formatCurrency(hoaDonDAO.getDoanhThuTheoNgay(LocalDate.now().toString())));
    }

    private void showInvoiceDetail() {
        int row = tableHistory.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn!");
            return;
        }
        String maHD = modelHistory.getValueAt(row, 0).toString();
        List<model.ChiTietHoaDon> details = hoaDonDAO.getChiTiet(maHD);
        
        StringBuilder sb = new StringBuilder("CHI TIẾT HÓA ĐƠN: " + maHD + "\n\n");
        sb.append(String.format("%-15s %-10s %-15s %-15s\n", "Mã SP", "SL", "Đơn Giá", "Thành Tiền"));
        sb.append("------------------------------------------------------------\n");
        for (model.ChiTietHoaDon ct : details) {
            sb.append(String.format("%-15s %-10d %-15s %-15s\n", 
                ct.getMaSP(), ct.getSoLuong(), 
                FormatHelper.formatCurrency(ct.getDonGia()), 
                FormatHelper.formatCurrency(ct.getThanhTien())));
        }
        
        JTextArea area = new JTextArea(sb.toString());
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Chi tiết hóa đơn", JOptionPane.INFORMATION_MESSAGE);
    }
}
