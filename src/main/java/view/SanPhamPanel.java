package view;

import dao.SanPhamDAO;
import helper.FormatHelper;
import helper.UIHelper;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.SanPham;

public class SanPhamPanel extends JPanel {
    private SanPhamDAO sanPhamDAO;
    private dao.NhaCungCapDAO nccDAO = new dao.NhaCungCapDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtMaSP, txtTenSP, txtHanSuDung, txtSearch;
    private JComboBox<String> cbLoaiHang, cbDonViTinh, cbMaNCC, cbGiaNhap, cbGiaBan, cbSoLuongTon;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private JLabel lblError;

    public SanPhamPanel() {
        sanPhamDAO = new SanPhamDAO();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIHelper.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Center Panel: Table in a Card
        ImageIcon iconSP = new ImageIcon(getClass().getResource("/icons/ic_products.png"));
        iconSP = new ImageIcon(iconSP.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH));
        JPanel tableCard = UIHelper.createCardPanel(" DANH SÁCH SẢN PHẨM ", iconSP);
        
        // Search bar inside Table Card top
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);
        txtSearch = new JTextField(20);
        UIHelper.setupIconTextField(txtSearch, "🔍", "Tìm kiếm theo mã hoặc tên...");
        searchPanel.add(txtSearch);
        tableCard.add(searchPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"Mã SP", "Tên SP", "Loại Hàng", "Đơn Vị", "Giá Nhập", "Giá Bán", "Tồn Kho", "Hạn SD"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIHelper.styleTable(table);
        UIHelper.rightAlignColumns(table, 4, 5, 6);
        UIHelper.applySmartAlerts(table, 7, 6);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        
        add(tableCard, BorderLayout.CENTER);

        // Right Panel: Form in a Card
        JPanel formCard = UIHelper.createCardPanel(" THÔNG TIN CHI TIẾT ", iconSP);
        formCard.setPreferredSize(new Dimension(450, 0));

        JPanel formContent = new JPanel(new GridBagLayout());
        formContent.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.weightx = 1.0;

        String[] labels = {"Mã sản phẩm", "Tên sản phẩm", "Loại hàng", "Đơn vị tính", "Giá nhập", "Giá bán", "Số lượng tồn", "Hạn sử dụng", "Mã NCC"};
        
        txtMaSP = new JTextField();
        txtTenSP = new JTextField();
        cbLoaiHang = new JComboBox<>(new String[]{"Phân bón NPK", "Thuốc xịt cỏ dại", "Thuốc phòng sâu bệnh", "Thuốc bảo mật cho xoài", "Hạt giống lúa", "Vật tư khác"});
        cbDonViTinh = new JComboBox<>(new String[]{"Bao", "Chai", "Bịch", "Túi", "Lít", "Kg"});
        cbGiaNhap = new JComboBox<>(new String[]{"50000", "150000", "250000", "450000", "1000000"});
        cbGiaBan = new JComboBox<>(new String[]{"65000", "185000", "295000", "550000", "1200000"});
        cbSoLuongTon = new JComboBox<>(new String[]{"10", "20", "50", "100", "200"});
        txtHanSuDung = new JTextField();
        cbMaNCC = new JComboBox<>();

        // ComboBoxes are set to editable and styled in UIHelper.setupIconComboBox

        // Load Suppliers into cbMaNCC
        for (model.NhaCungCap ncc : nccDAO.getAll()) {
            cbMaNCC.addItem(ncc.getMaNCC() + " - " + ncc.getTenNCC());
        }

        JComponent[] fields = {
            txtMaSP, txtTenSP, cbLoaiHang, cbDonViTinh,
            cbGiaNhap, cbGiaBan, cbSoLuongTon, txtHanSuDung, cbMaNCC
        };
        
        String[] icons = {"🆔", "🏷️", "📦", "📏", "💰", "💵", "🔢", "📅", "🏢"};
        String[] placeholders = {"SP001", "Tên SP...", "Phân bón...", "Bao/Chai...", "0", "0", "0", "yyyy-MM-dd", "NCC001"};

        for (int i = 0; i < labels.length; i++) {
            // Grouped Pairing Layout: Label then Field
            gbc.gridx = 0; gbc.gridy = i*2;
            gbc.insets = new Insets(12, 10, 2, 10); // More space ABOVE label
            JLabel lbl = UIHelper.createFormLabel(labels[i]);
            formContent.add(lbl, gbc);
            
            gbc.gridy = i*2 + 1;
            gbc.insets = new Insets(2, 10, 2, 10); // Tighter space between label and field
            fields[i].setPreferredSize(new Dimension(-1, 35));
            if (fields[i] instanceof JTextField) {
                UIHelper.setupIconTextField((JTextField)fields[i], icons[i], placeholders[i]);
            } else if (fields[i] instanceof JComboBox) {
                UIHelper.setupIconComboBox((JComboBox<?>)fields[i], icons[i], placeholders[i]);
            }
            formContent.add(fields[i], gbc);
        }

        // Logic tự động gợi ý đơn vị khi chọn loại hàng
        cbLoaiHang.addActionListener(e -> {
            String choice = cbLoaiHang.getEditor().getItem().toString().toLowerCase();
            if (choice.contains("phân bón")) cbDonViTinh.setSelectedItem("Bao");
            else if (choice.contains("thuốc")) cbDonViTinh.setSelectedItem("Chai");
            else if (choice.contains("hạt giống")) cbDonViTinh.setSelectedItem("Túi");
        });

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        btnPanel.setOpaque(false);
        btnAdd    = UIHelper.btnThem();
        btnUpdate = UIHelper.btnSua();
        btnDelete = UIHelper.btnXoa();
        btnClear  = UIHelper.btnLamMoi();
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete); btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = labels.length * 2; gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 10, 8, 10);
        formContent.add(btnPanel, gbc);

        lblError = new JLabel("", JLabel.CENTER);
        lblError.setForeground(new Color(220, 53, 69));
        gbc.gridy = labels.length * 2 + 1;
        formContent.add(lblError, gbc);
        
        // Vertical spacer to push everything up
        gbc.gridy = labels.length * 2 + 2;
        gbc.weighty = 1.0;
        formContent.add(Box.createVerticalGlue(), gbc);

        JScrollPane scrollForm = new JScrollPane(formContent);
        UIHelper.styleScrollPane(scrollForm);
        
        formCard.add(scrollForm, BorderLayout.CENTER);
        add(formCard, BorderLayout.EAST);

        // Events
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                txtMaSP.setText(table.getValueAt(row, 0).toString());
                txtTenSP.setText(table.getValueAt(row, 1).toString());
                cbLoaiHang.setSelectedItem(table.getValueAt(row, 2).toString());
                cbDonViTinh.setSelectedItem(table.getValueAt(row, 3).toString());
                cbGiaNhap.setSelectedItem(table.getValueAt(row, 4).toString().replace(" VNĐ", "").replace(",", ""));
                cbGiaBan.setSelectedItem(table.getValueAt(row, 5).toString().replace(" VNĐ", "").replace(",", ""));
                cbSoLuongTon.setSelectedItem(table.getValueAt(row, 6).toString());
                txtHanSuDung.setText(table.getValueAt(row, 7) != null ? table.getValueAt(row, 7).toString() : "");
                
                // Set NCC from table (table only has ID, search for full string in CB)
                String nccID = tableModel.getValueAt(row, 8) != null ? tableModel.getValueAt(row, 8).toString() : "";
                for (int i = 0; i < cbMaNCC.getItemCount(); i++) {
                    if (cbMaNCC.getItemAt(i).startsWith(nccID)) {
                        cbMaNCC.setSelectedIndex(i); break;
                    }
                }
            }
        });

        btnAdd.addActionListener(e -> {
            String err = validateForm();
            if (err != null) { lblError.setText(err); return; }
            SanPham sp = getSanPhamFromForm();
            if (sanPhamDAO.insert(sp)) { loadData(); clearForm(); lblError.setText(""); }
            else { lblError.setText("Loi them! Ma NCC phai ton tai trong Nha Cung Cap."); }
        });

        btnUpdate.addActionListener(e -> {
            String err = validateForm();
            if (err != null) { lblError.setText(err); return; }
            SanPham sp = getSanPhamFromForm();
            if (sanPhamDAO.update(sp)) { loadData(); lblError.setText(""); }
            else { lblError.setText("Loi sua! Ma NCC phai ton tai trong Nha Cung Cap."); }
        });

        btnDelete.addActionListener(e -> {
            String id = txtMaSP.getText().trim();
            if (id.isEmpty()) { lblError.setText("Vui long chon san pham can xoa!"); return; }
            if (sanPhamDAO.delete(id)) { loadData(); clearForm(); lblError.setText(""); }
            else { lblError.setText("Loi xoa! San pham nay dang duoc su dung trong hoa don."); }
        });

        btnClear.addActionListener(e -> { clearForm(); lblError.setText(""); });

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { search(); }
            public void removeUpdate(DocumentEvent e) { search(); }
            public void changedUpdate(DocumentEvent e) { search(); }
        });
    }

    private void loadData() {
        List<SanPham> list = sanPhamDAO.getAll();
        renderTable(list);
    }

    private void search() {
        List<SanPham> list = sanPhamDAO.search(txtSearch.getText());
        renderTable(list);
    }

    private void renderTable(List<SanPham> list) {
        tableModel.setRowCount(0);
        for (SanPham sp : list) {
            tableModel.addRow(new Object[]{
                sp.getMaSP(), sp.getTenSP(), sp.getLoaiHang(), sp.getDonViTinh(),
                FormatHelper.formatCurrency(sp.getGiaNhap()),
                FormatHelper.formatCurrency(sp.getGiaBan()),
                sp.getSoLuongTon(), sp.getHanSuDung(), sp.getMaNCC()
            });
        }
    }

    private String validateForm() {
        if (txtMaSP.getText().trim().isEmpty()) return "Ma SP khong duoc de trong!";
        if (txtTenSP.getText().trim().isEmpty()) return "Ten SP khong duoc de trong!";
        if (cbLoaiHang.getEditor().getItem().toString().trim().isEmpty()) return "Loai hang khong duoc de trong!";
        if (cbDonViTinh.getEditor().getItem().toString().trim().isEmpty()) return "Don vi tinh khong duoc de trong!";
        if (cbMaNCC.getEditor().getItem().toString().trim().isEmpty()) return "Ma NCC khong duoc de trong!";
        
        try { Double.parseDouble(cbGiaNhap.getEditor().getItem().toString()); } catch (NumberFormatException e) { return "Gia Nhap phai la so!"; }
        try { Double.parseDouble(cbGiaBan.getEditor().getItem().toString()); }  catch (NumberFormatException e) { return "Gia Ban phai la so!"; }
        try { Integer.parseInt(cbSoLuongTon.getEditor().getItem().toString()); } catch (NumberFormatException e) { return "So Luong phai la so nguyen!"; }
        return null;
    }

    private SanPham getSanPhamFromForm() {
        String nccFull = cbMaNCC.getEditor().getItem().toString();
        String nccID = nccFull.contains(" - ") ? nccFull.split(" - ")[0] : nccFull;
        
        return new SanPham(
            txtMaSP.getText().trim(),
            txtTenSP.getText().trim(),
            cbLoaiHang.getEditor().getItem().toString().trim(),
            cbDonViTinh.getEditor().getItem().toString().trim(),
            Double.parseDouble(cbGiaNhap.getEditor().getItem().toString().isEmpty() ? "0" : cbGiaNhap.getEditor().getItem().toString()),
            Double.parseDouble(cbGiaBan.getEditor().getItem().toString().isEmpty() ? "0" : cbGiaBan.getEditor().getItem().toString()),
            Integer.parseInt(cbSoLuongTon.getEditor().getItem().toString().isEmpty() ? "0" : cbSoLuongTon.getEditor().getItem().toString()),
            txtHanSuDung.getText().trim(),
            nccID.trim()
        );
    }

    private void clearForm() {
        txtMaSP.setText(""); txtTenSP.setText(""); 
        cbLoaiHang.setSelectedIndex(0); cbDonViTinh.setSelectedIndex(0);
        cbGiaNhap.setSelectedIndex(0); cbGiaBan.setSelectedIndex(0);
        cbSoLuongTon.setSelectedIndex(0); txtHanSuDung.setText("");
        cbMaNCC.setSelectedIndex(-1);
    }
}
