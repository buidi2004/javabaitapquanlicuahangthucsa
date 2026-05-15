package view;

import dao.KhachHangDAO;
import helper.UIHelper;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.KhachHang;

public class KhachHangPanel extends JPanel {
    private KhachHangDAO khachHangDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtMaKH, txtTenKH, txtSDT;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private JLabel lblError;

    public KhachHangPanel() {
        khachHangDAO = new KhachHangDAO();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIHelper.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Table Card
        ImageIcon iconKH = new ImageIcon(getClass().getResource("/icons/ic_customers.png"));
        iconKH = new ImageIcon(iconKH.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH));
        JPanel tableCard = UIHelper.createCardPanel(" DANH SÁCH KHÁCH HÀNG ", iconKH);
        
        // Search bar inside Table Card top (Optional but good for consistency)
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);
        JTextField txtSearch = new JTextField(20);
        UIHelper.setupIconTextField(txtSearch, "🔍", "Tìm kiếm khách hàng...");
        searchPanel.add(txtSearch);
        tableCard.add(searchPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"Mã KH", "Họ Tên", "Số Điện Thoại"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIHelper.styleTable(table);
        UIHelper.rightAlignColumns(table, 2); // SĐT
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        // Form Card (Right)
        JPanel formCard = UIHelper.createCardPanel(" CHI TIẾT KHÁCH HÀNG ", iconKH);
        formCard.setPreferredSize(new Dimension(450, 0));

        JPanel formContent = new JPanel(new GridBagLayout());
        formContent.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);

        String[] labels = {"Mã khách hàng", "Họ tên", "Số điện thoại"};
        JTextField[] fields = { txtMaKH = new JTextField(), txtTenKH = new JTextField(), txtSDT = new JTextField() };
        String[] icons = {"🆔", "👤", "📞"};
        String[] placeholders = {"KH001", "Nguyễn Văn A...", "090..."};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i*2;
            gbc.insets = new Insets(12, 10, 2, 10);
            JLabel lbl = UIHelper.createFormLabel(labels[i]);
            formContent.add(lbl, gbc);
            
            gbc.gridy = i*2 + 1;
            gbc.insets = new Insets(2, 10, 2, 10);
            fields[i].setPreferredSize(new Dimension(-1, 35));
            UIHelper.setupIconTextField(fields[i], icons[i], placeholders[i]);
            formContent.add(fields[i], gbc);
        }

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        btnPanel.setOpaque(false);
        btnAdd    = UIHelper.btnThem();
        btnUpdate = UIHelper.btnSua();
        btnDelete = UIHelper.btnXoa();
        btnClear  = UIHelper.btnLamMoi();
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete); btnPanel.add(btnClear);

        gbc.gridy = labels.length * 2; gbc.insets = new Insets(25, 5, 10, 5);
        formContent.add(btnPanel, gbc);

        lblError = UIHelper.errorLabel();
        gbc.gridy = labels.length * 2 + 1;
        formContent.add(lblError, gbc);

        // Vertical spacer
        gbc.gridy = labels.length * 2 + 2;
        gbc.weighty = 1.0;
        formContent.add(Box.createVerticalGlue(), gbc);

        JScrollPane scrollForm = new JScrollPane(formContent);
        UIHelper.styleScrollPane(scrollForm);
        
        formCard.add(scrollForm, BorderLayout.CENTER);
        add(formCard, BorderLayout.EAST);

        // Simple search logic
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                String key = txtSearch.getText().trim().toLowerCase();
                tableModel.setRowCount(0);
                for (KhachHang kh : khachHangDAO.getAll()) {
                    if (kh.getMaKH().toLowerCase().contains(key) || kh.getTenKH().toLowerCase().contains(key)) {
                        tableModel.addRow(new Object[]{kh.getMaKH(), kh.getTenKH(), kh.getSoDienThoai()});
                    }
                }
            }
        });

        btnAdd.addActionListener(e -> {
            String err = validateInput();
            if (err != null) { showError(err); return; }
            if (khachHangDAO.insert(new KhachHang(txtMaKH.getText().trim(), txtTenKH.getText().trim(), txtSDT.getText().trim()))) {
                loadData(); clearError();
            } else {
                showError("Loi them! Ma KH co the da ton tai.");
            }
        });

        btnUpdate.addActionListener(e -> {
            String err = validateInput();
            if (err != null) { showError(err); return; }
            if (khachHangDAO.update(new KhachHang(txtMaKH.getText().trim(), txtTenKH.getText().trim(), txtSDT.getText().trim()))) {
                loadData(); clearError();
            } else {
                showError("Loi sua! Kiem tra lai Ma KH.");
            }
        });

        btnDelete.addActionListener(e -> {
            if (txtMaKH.getText().trim().isEmpty()) { showError("Vui long chon khach hang can xoa!"); return; }
            if (khachHangDAO.delete(txtMaKH.getText().trim())) {
                loadData(); clearForm(); clearError();
            } else {
                showError("Loi xoa! Khach hang nay co the dang co hoa don.");
            }
        });

        btnClear.addActionListener(e -> { clearForm(); clearError(); });

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                txtMaKH.setText(table.getValueAt(row, 0).toString());
                txtTenKH.setText(table.getValueAt(row, 1).toString());
                txtSDT.setText(table.getValueAt(row, 2) != null ? table.getValueAt(row, 2).toString() : "");
                clearError();
            }
        });
    }

    private String validateInput() {
        if (txtMaKH.getText().trim().isEmpty())  return "Vui long nhap Ma KH!";
        if (txtTenKH.getText().trim().isEmpty()) return "Vui long nhap Ten KH!";
        return null;
    }

    private void showError(String msg) { lblError.setText(msg); }
    private void clearError() { lblError.setText(""); }
    private void clearForm() { txtMaKH.setText(""); txtTenKH.setText(""); txtSDT.setText(""); }

    private void loadData() {
        tableModel.setRowCount(0);
        for (KhachHang kh : khachHangDAO.getAll())
            tableModel.addRow(new Object[]{kh.getMaKH(), kh.getTenKH(), kh.getSoDienThoai()});
    }
}
