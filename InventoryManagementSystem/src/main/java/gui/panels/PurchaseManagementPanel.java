package main.java.gui.panels;

import main.java.entity.Goods;
import main.java.entity.Supplier;
import main.java.entity.PurchaseOrder;
import main.java.gui.dialogs.MainFrame;
import main.java.gui.dialogs.SearchResultDialog;
import main.java.service.GoodsService;
import main.java.service.PurchaseService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PurchaseManagementPanel extends JPanel {
    private PurchaseService purchaseService;
    private GoodsService goodsService;
    private JTable purchaseTable;
    private DefaultTableModel tableModel;
    private JTextField supplierSearchField;
    private JTextField goodsSearchField;
    private JTextField purchaseNoField;
    private JComboBox<Supplier> supplierCombo;
    private JComboBox<Goods> goodsCombo;
    private JTextField purchasePriceField;
    private JTextField purchaseNumField;
    private JLabel priceTipsLabel;

    public PurchaseManagementPanel() {
        purchaseService = new PurchaseService();
        goodsService = new GoodsService();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        // 供应商管理面板 - 先创建对象
        JPanel supplierPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        supplierPanel.setBorder(BorderFactory.createTitledBorder("供应商管理"));
        supplierPanel.setBackground(new Color(245, 250, 255));

        supplierPanel.add(new JLabel("搜索供应商:"));
        supplierSearchField = new JTextField(15);
        supplierSearchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        supplierPanel.add(supplierSearchField);

        JButton searchSupplierBtn = new JButton("🔍 搜索");
        searchSupplierBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        searchSupplierBtn.setBackground(new Color(0, 122, 204));
        searchSupplierBtn.setForeground(Color.black);
        searchSupplierBtn.addActionListener(e -> searchSuppliers());
        supplierPanel.add(searchSupplierBtn);

        JButton addSupplierBtn = new JButton("➕ 新增");
        addSupplierBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        addSupplierBtn.setBackground(new Color(0, 153, 51));
        addSupplierBtn.setForeground(Color.black);
        addSupplierBtn.addActionListener(e -> showAddSupplierDialog());
        supplierPanel.add(addSupplierBtn);

        // 在 supplierPanel 中添加编辑和删除按钮 - 在对象创建后添加
        JButton editSupplierBtn = new JButton("✏️ 编辑");
        editSupplierBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        editSupplierBtn.setBackground(new Color(255, 153, 0));
        editSupplierBtn.setForeground(Color.black);
        editSupplierBtn.addActionListener(e -> editSelectedSupplier());
        supplierPanel.add(editSupplierBtn);

        JButton deleteSupplierBtn = new JButton("🗑️ 删除");
        deleteSupplierBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        deleteSupplierBtn.setBackground(new Color(204, 0, 0));
        deleteSupplierBtn.setForeground(Color.black);
        deleteSupplierBtn.addActionListener(e -> deleteSelectedSupplier());
        supplierPanel.add(deleteSupplierBtn);

        topPanel.add(supplierPanel, BorderLayout.NORTH);

        // 采购单创建面板
        JPanel createPanel = new JPanel(new GridBagLayout());
        createPanel.setBorder(BorderFactory.createTitledBorder("创建采购单"));
        createPanel.setBackground(new Color(255, 255, 240));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 供应商
        gbc.gridx = 0;
        gbc.gridy = 0;
        createPanel.add(new JLabel("供应商:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        supplierCombo = new JComboBox<>();
        supplierCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        loadSuppliers();
        createPanel.add(supplierCombo, gbc);

        // 商品
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        createPanel.add(new JLabel("商品:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        goodsCombo = new JComboBox<>();
        goodsCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        loadGoods();
        createPanel.add(goodsCombo, gbc);

        // 采购单价
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        createPanel.add(new JLabel("采购单价:"), gbc);

        gbc.gridx = 1;
        purchasePriceField = new JTextField();
        purchasePriceField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        createPanel.add(purchasePriceField, gbc);

        gbc.gridx = 2;
        priceTipsLabel = new JLabel("建议价格:");
        priceTipsLabel.setFont(new Font("微软雅黑", Font.ITALIC, 10));
        priceTipsLabel.setForeground(Color.BLUE);
        createPanel.add(priceTipsLabel, gbc);

        // 采购数量
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        createPanel.add(new JLabel("采购数量:"), gbc);

        gbc.gridx = 1;
        purchaseNumField = new JTextField();
        purchaseNumField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        purchaseNumField.setText("1");
        createPanel.add(purchaseNumField, gbc);

        gbc.gridx = 2;
        JButton calcTotalBtn = new JButton("计算总价");
        calcTotalBtn.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        calcTotalBtn.addActionListener(e -> calculateTotalAmount());
        createPanel.add(calcTotalBtn, gbc);

        // 创建按钮
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        JButton createOrderBtn = new JButton("📝 创建采购单");
        createOrderBtn.setFont(new Font("微软雅黑", Font.BOLD, 12));
        createOrderBtn.setBackground(new Color(0, 153, 0));
        createOrderBtn.setForeground(Color.black);
        createOrderBtn.addActionListener(e -> createPurchaseOrder());
        createPanel.add(createOrderBtn, gbc);

        topPanel.add(createPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // 搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("采购单搜索"));
        searchPanel.setBackground(new Color(245, 245, 245));

        searchPanel.add(new JLabel("商品名称:"));
        goodsSearchField = new JTextField(15);
        goodsSearchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchPanel.add(goodsSearchField);

        searchPanel.add(new JLabel("采购单号:"));
        purchaseNoField = new JTextField(15);
        purchaseNoField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchPanel.add(purchaseNoField);

        JButton searchPurchaseBtn = new JButton("🔍 搜索");
        searchPurchaseBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        searchPurchaseBtn.setBackground(new Color(0, 122, 204));
        searchPurchaseBtn.setForeground(Color.black);
        searchPurchaseBtn.addActionListener(e -> searchPurchaseOrders());
        searchPanel.add(searchPurchaseBtn);

        JButton clearSearchBtn = new JButton("🔄 清空");
        clearSearchBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        clearSearchBtn.setBackground(new Color(102, 102, 102));
        clearSearchBtn.setForeground(Color.black);
        clearSearchBtn.addActionListener(e -> {
            goodsSearchField.setText("");
            purchaseNoField.setText("");
            loadData();
        });
        searchPanel.add(clearSearchBtn);

        // 采购单列表
        String[] columnNames = {"序号", "采购单号", "供应商", "商品", "采购价", "数量", "总金额", "状态", "创建时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        purchaseTable = new JTable(tableModel);
        purchaseTable.setRowHeight(30);
        purchaseTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        purchaseTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽
        purchaseTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // 序号
        purchaseTable.getColumnModel().getColumn(1).setPreferredWidth(120);  // 采购单号
        purchaseTable.getColumnModel().getColumn(2).setPreferredWidth(120);  // 供应商
        purchaseTable.getColumnModel().getColumn(3).setPreferredWidth(150);  // 商品
        purchaseTable.getColumnModel().getColumn(4).setPreferredWidth(80);   // 采购价
        purchaseTable.getColumnModel().getColumn(5).setPreferredWidth(60);   // 数量
        purchaseTable.getColumnModel().getColumn(6).setPreferredWidth(100);  // 总金额
        purchaseTable.getColumnModel().getColumn(7).setPreferredWidth(80);   // 状态
        purchaseTable.getColumnModel().getColumn(8).setPreferredWidth(150);  // 创建时间

        // 设置状态列的颜色
        purchaseTable.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = (String) value;
                if ("未入库".equals(status)) {
                    c.setForeground(Color.RED);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if ("已入库".equals(status)) {
                    c.setForeground(new Color(0, 153, 0));
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else {
                    c.setForeground(Color.black);
                }
                setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        });
// 设置隔行变色
        purchaseTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (row % 2 == 0) {
                    c.setBackground(isSelected ? new Color(200, 220, 255) : new Color(245, 250, 255));
                } else {
                    c.setBackground(isSelected ? new Color(200, 220, 255) : Color.white);
                }

                // 数字列右对齐
                if (column == 4 || column == 5 || column == 6) {
                    setHorizontalAlignment(JLabel.RIGHT);
                }

                return c;
            }
        });
        JScrollPane scrollPane = new JScrollPane(purchaseTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("📋 采购单列表"));

        // 操作按钮面板
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionPanel.setBackground(new Color(245, 245, 245));

        JButton refreshBtn = new JButton("🔄 刷新");
        refreshBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        refreshBtn.setBackground(new Color(0, 122, 204));
        refreshBtn.setForeground(Color.black);
        refreshBtn.addActionListener(e -> loadData());
        actionPanel.add(refreshBtn);

        JButton editPurchaseBtn = new JButton("✏️ 编辑");
        editPurchaseBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        editPurchaseBtn.setBackground(new Color(255, 153, 0));
        editPurchaseBtn.setForeground(Color.black);
        editPurchaseBtn.addActionListener(e -> editPurchaseOrder());
        actionPanel.add(editPurchaseBtn);

        JButton deletePurchaseBtn = new JButton("🗑️ 删除");
        deletePurchaseBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        deletePurchaseBtn.setBackground(new Color(204, 0, 0));
        deletePurchaseBtn.setForeground(Color.black);
        deletePurchaseBtn.addActionListener(e -> deletePurchaseOrder());
        actionPanel.add(deletePurchaseBtn);

        JButton queryUnstockBtn = new JButton("📦 未入库");
        queryUnstockBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        queryUnstockBtn.setBackground(new Color(153, 51, 255));
        queryUnstockBtn.setForeground(Color.black);
        queryUnstockBtn.addActionListener(e -> queryByStatus("未入库"));
        actionPanel.add(queryUnstockBtn);

        JButton queryAllBtn = new JButton("📊 全部");
        queryAllBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        queryAllBtn.setBackground(new Color(102, 102, 102));
        queryAllBtn.setForeground(Color.black);
        queryAllBtn.addActionListener(e -> queryByStatus("全部"));
        actionPanel.add(queryAllBtn);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(actionPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // 设置价格自动填充和验证
        setupPriceAutoFillAndValidation();
    }

    private void setupPriceAutoFillAndValidation() {
        goodsCombo.addActionListener(e -> {
            Goods selectedGoods = (Goods) goodsCombo.getSelectedItem();
            if (selectedGoods != null) {
                // 自动显示采购价
                BigDecimal purchasePrice = selectedGoods.getPurchaseUnitPrice();
                purchasePriceField.setText(purchasePrice.toString());

                // 获取销售价并计算合理范围
                BigDecimal salesPrice = selectedGoods.getSalesUnitPrice();
                BigDecimal minPrice = salesPrice.multiply(new BigDecimal("0.5"));
                BigDecimal maxPrice = salesPrice.multiply(new BigDecimal("0.85"));

                // 设置提示文本
                priceTipsLabel.setText(String.format(
                        "建议: %.2f - %.2f (销售价%.2f的50%%-85%%)",
                        minPrice, maxPrice, salesPrice
                ));
                priceTipsLabel.setForeground(new Color(0, 102, 0));

                // 设置输入验证
                purchasePriceField.setInputVerifier(new InputVerifier() {
                    @Override
                    public boolean verify(JComponent input) {
                        try {
                            JTextField field = (JTextField) input;
                            String text = field.getText().trim();
                            if (text.isEmpty()) return true;

                            BigDecimal price = new BigDecimal(text);

                            // 检查价格范围
                            if (price.compareTo(minPrice) < 0) {
                                field.setToolTipText(String.format(
                                        "价格过低！建议不低于: %.2f (销售价的50%%)", minPrice));
                                field.setForeground(Color.RED);
                                return false;
                            } else if (price.compareTo(maxPrice) > 0) {
                                field.setToolTipText(String.format(
                                        "价格过高！建议不高于: %.2f (销售价的85%%)", maxPrice));
                                field.setForeground(Color.RED);
                                return false;
                            } else {
                                // 检查是否可能亏本
                                BigDecimal warningPrice = salesPrice.multiply(new BigDecimal("0.9"));
                                if (price.compareTo(warningPrice) > 0) {
                                    field.setToolTipText(String.format(
                                            "警告：采购价接近销售价，可能导致亏本！\n当前销售价: %.2f", salesPrice));
                                    field.setForeground(Color.ORANGE);
                                } else {
                                    field.setToolTipText("价格合理");
                                    field.setForeground(Color.black);
                                }
                                return true;
                            }
                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(PurchaseManagementPanel.this,
                                    "请输入有效的数字", "输入错误", JOptionPane.ERROR_MESSAGE);
                            return false;
                        }
                    }
                });
            }
        });
    }

    private void calculateTotalAmount() {
        try {
            BigDecimal price = new BigDecimal(purchasePriceField.getText().trim());
            int quantity = Integer.parseInt(purchaseNumField.getText().trim());
            BigDecimal total = price.multiply(BigDecimal.valueOf(quantity));

            JOptionPane.showMessageDialog(this,
                    String.format("总金额: %.2f\n单价: %.2f × 数量: %d = %.2f",
                            total, price, quantity, total),
                    "计算结果", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "请输入有效的单价和数量", "计算错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSuppliers() {
        List<Supplier> suppliers = purchaseService.getAllSuppliers();
        supplierCombo.removeAllItems();
        if (suppliers != null && !suppliers.isEmpty()) {
            for (Supplier supplier : suppliers) {
                supplierCombo.addItem(supplier);
            }
        }
    }

    private void loadGoods() {
        List<Goods> goodsList = goodsService.getAllGoods();
        goodsCombo.removeAllItems();
        if (goodsList != null && !goodsList.isEmpty()) {
            for (Goods goods : goodsList) {
                goodsCombo.addItem(goods);
            }
        }
    }

    private void loadData() {
        // 清空表格
        tableModel.setRowCount(0);

        // 加载采购单数据
        List<PurchaseOrder> orders = purchaseService.getAllPurchaseOrders();
        if (orders != null) {
            int index = 1;
            for (PurchaseOrder order : orders) {
                Object[] row = {
                        index++,  // 序号
                        order.getOrderNo(),
                        order.getSupplierName(),
                        order.getGoodsName(),
                        String.format("%.2f", order.getPurchaseUnitPrice()),
                        order.getPurchaseNum(),
                        String.format("%.2f", order.getTotalAmount()),
                        order.getOrderStatus(),
                        order.getCreateTime()
                };
                tableModel.addRow(row);
            }
        }

        // 更新状态栏
        updateStatusLabel(orders != null ? orders.size() : 0);
    }

    private void updateStatusLabel(int count) {
        Container parent = this;
        while (parent != null && !(parent instanceof MainFrame)) {
            parent = parent.getParent();
        }

        if (parent instanceof MainFrame) {
            MainFrame mainFrame = (MainFrame) parent;
            mainFrame.updateStatus("共 " + count + " 条采购单记录");
        }
    }

    private void searchSuppliers() {
        String keyword = supplierSearchField.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入供应商名称", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 搜索供应商
        List<Supplier> suppliers = purchaseService.searchSuppliers(keyword);

        if (suppliers == null) {
            JOptionPane.showMessageDialog(this,
                    "搜索服务返回null，可能是数据库连接问题",
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (suppliers.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "未找到匹配的供应商\n搜索关键词: " + keyword,
                    "搜索结果",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 使用统一的搜索结果对话框
        String[] columnNames = {"供应商编码", "供应商名称", "联系方式", "合作状态"};
        SearchResultDialog<Supplier> dialog = new SearchResultDialog<>(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "供应商搜索结果",
                columnNames,
                suppliers,
                supplier -> new Object[]{
                        String.format("SUP%05d", supplier.getSupplierId()),
                        supplier.getSupplierName(),
                        supplier.getContact() != null ? supplier.getContact() : "未填写",
                        supplier.getCooperationStatus() != null ? supplier.getCooperationStatus() : "正常"
                }
        );

        dialog.setVisible(true);

        if (dialog.isItemSelected()) {
            Supplier selectedSupplier = dialog.getSelectedItem();
            // 在搜索框中显示选中的供应商名称
            supplierSearchField.setText(selectedSupplier.getSupplierName());
            // 在下拉框中选中该供应商
            selectSupplierInCombo(selectedSupplier.getSupplierId());

            JOptionPane.showMessageDialog(this,
                    String.format("已选择供应商：%s\n联系方式：%s",
                            selectedSupplier.getSupplierName(),
                            selectedSupplier.getContact() != null ? selectedSupplier.getContact() : "未填写"),
                    "选择成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void selectSupplierInCombo(int supplierId) {
        for (int i = 0; i < supplierCombo.getItemCount(); i++) {
            Supplier supplier = supplierCombo.getItemAt(i);
            if (supplier.getSupplierId() == supplierId) {
                supplierCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void showAddSupplierDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "新增供应商", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setBackground(new Color(245, 250, 255));

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(new Color(245, 250, 255));

        formPanel.add(new JLabel("供应商名称:"));
        JTextField nameField = new JTextField();
        nameField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(nameField);

        formPanel.add(new JLabel("联系方式:"));
        JTextField contactField = new JTextField();
        contactField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        contactField.setToolTipText("电话、邮箱、地址等");
        formPanel.add(contactField);

        formPanel.add(new JLabel("合作状态:"));
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"正常", "暂停"});
        statusCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(statusCombo);

        formPanel.add(new JLabel());
        JLabel tipLabel = new JLabel("💡 联系方式可以是电话、邮箱、地址等");
        tipLabel.setFont(new Font("微软雅黑", Font.ITALIC, 11));
        tipLabel.setForeground(Color.GRAY);
        formPanel.add(tipLabel);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(245, 250, 255));
        JButton saveBtn = new JButton("💾 保存");
        saveBtn.setFont(new Font("微软雅黑", Font.BOLD, 12));
        saveBtn.setBackground(new Color(0, 153, 51));
        saveBtn.setForeground(Color.black);
        JButton cancelBtn = new JButton("✗ 取消");
        cancelBtn.setFont(new Font("微软雅黑", Font.BOLD, 12));
        cancelBtn.setBackground(new Color(102, 102, 102));
        cancelBtn.setForeground(Color.WHITE);

        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String contact = contactField.getText().trim();
            String status = (String) statusCombo.getSelectedItem();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "供应商名称不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (contact.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "联系方式不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = purchaseService.addSupplier(name, contact, status);
            if (success) {
                JOptionPane.showMessageDialog(dialog,
                        String.format("供应商添加成功！\n\n名称: %s\n联系方式: %s\n状态: %s",
                                name, contact, status),
                        "成功",
                        JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadSuppliers();
            } else {
                JOptionPane.showMessageDialog(dialog, "供应商添加失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void createPurchaseOrder() {
        try {
            Supplier supplier = (Supplier) supplierCombo.getSelectedItem();
            Goods goods = (Goods) goodsCombo.getSelectedItem();

            if (supplier == null || goods == null) {
                JOptionPane.showMessageDialog(this, "请选择供应商和商品", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            BigDecimal purchasePrice = new BigDecimal(purchasePriceField.getText().trim());
            int purchaseNum = Integer.parseInt(purchaseNumField.getText().trim());

            if (purchasePrice.compareTo(BigDecimal.ZERO) <= 0 || purchaseNum <= 0) {
                JOptionPane.showMessageDialog(this, "采购单价和数量必须大于0", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 价格验证
            BigDecimal salesPrice = goods.getSalesUnitPrice();
            BigDecimal minPrice = salesPrice.multiply(new BigDecimal("0.5"));
            BigDecimal maxPrice = salesPrice.multiply(new BigDecimal("0.85"));

            if (purchasePrice.compareTo(minPrice) < 0) {
                JOptionPane.showMessageDialog(this,
                        String.format("采购价过低！建议不低于: %.2f (销售价的50%%)", minPrice),
                        "价格错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (purchasePrice.compareTo(maxPrice) > 0) {
                JOptionPane.showMessageDialog(this,
                        String.format("采购价过高！建议不高于: %.2f (销售价的85%%)", maxPrice),
                        "价格错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 警告检查
            if (purchasePrice.compareTo(salesPrice.multiply(new BigDecimal("0.9"))) > 0) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        String.format("警告：采购价接近销售价，可能导致亏本！\n当前销售价: %.2f\n是否继续？", salesPrice),
                        "价格警告", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            boolean success = purchaseService.createPurchaseOrder(
                    supplier.getSupplierId(),
                    goods.getGoodsId(),
                    purchasePrice,
                    purchaseNum
            );

            if (success) {
                JOptionPane.showMessageDialog(this,
                        String.format("采购单创建成功！\n\n采购单号: 自动生成\n供应商: %s\n商品: %s\n数量: %d\n单价: %.2f\n总金额: %.2f",
                                supplier.getSupplierName(),
                                goods.getGoodsName(),
                                purchaseNum,
                                purchasePrice,
                                purchasePrice.multiply(BigDecimal.valueOf(purchaseNum))),
                        "成功", JOptionPane.INFORMATION_MESSAGE);
                purchasePriceField.setText("");
                purchaseNumField.setText("1");
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "采购单创建失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "输入数据格式错误: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void queryByStatus(String status) {
        tableModel.setRowCount(0);

        List<PurchaseOrder> orders;
        if ("全部".equals(status)) {
            orders = purchaseService.getAllPurchaseOrders();
        } else {
            orders = purchaseService.getPurchaseOrdersByStatus(status);
        }

        if (orders != null) {
            int index = 1;
            for (PurchaseOrder order : orders) {
                Object[] row = {
                        index++,
                        order.getOrderNo(),
                        order.getSupplierName(),
                        order.getGoodsName(),
                        String.format("%.2f", order.getPurchaseUnitPrice()),
                        order.getPurchaseNum(),
                        String.format("%.2f", order.getTotalAmount()),
                        order.getOrderStatus(),
                        order.getCreateTime()
                };
                tableModel.addRow(row);
            }
        }

        updateStatusLabel(orders != null ? orders.size() : 0);
    }

    private void searchPurchaseOrders() {
        String goodsName = goodsSearchField.getText().trim();
        String purchaseNo = purchaseNoField.getText().trim();

        tableModel.setRowCount(0);

        List<PurchaseOrder> allOrders = purchaseService.getAllPurchaseOrders();
        List<PurchaseOrder> filteredOrders = new ArrayList<>();

        for (PurchaseOrder order : allOrders) {
            boolean match = true;

            if (!goodsName.isEmpty()) {
                if (!order.getGoodsName().toLowerCase().contains(goodsName.toLowerCase())) {
                    match = false;
                }
            }

            if (!purchaseNo.isEmpty()) {
                if (!order.getOrderNo().toLowerCase().contains(purchaseNo.toLowerCase())) {
                    match = false;
                }
            }

            if (match) {
                filteredOrders.add(order);
            }
        }

        int index = 1;
        for (PurchaseOrder order : filteredOrders) {
            Object[] row = {
                    index++,
                    order.getOrderNo(),
                    order.getSupplierName(),
                    order.getGoodsName(),
                    String.format("%.2f", order.getPurchaseUnitPrice()),
                    order.getPurchaseNum(),
                    String.format("%.2f", order.getTotalAmount()),
                    order.getOrderStatus(),
                    order.getCreateTime()
            };
            tableModel.addRow(row);
        }

        updateStatusLabel(filteredOrders.size());
    }

    private void editPurchaseOrder() {
        int selectedRow = purchaseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要编辑的采购单", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String orderNo = (String) tableModel.getValueAt(selectedRow, 1);
        String status = (String) tableModel.getValueAt(selectedRow, 7);

        // 检查是否可以编辑（未入库的可以编辑）
        if ("已入库".equals(status)) {
            JOptionPane.showMessageDialog(this, "已入库的采购单不能编辑", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 获取采购单详情
        PurchaseOrder order = purchaseService.getPurchaseOrderByOrderNo(orderNo);

        if (order == null) {
            JOptionPane.showMessageDialog(this, "未找到采购单", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 创建编辑对话框
        showEditPurchaseDialog(order);
    }

    private void showEditPurchaseDialog(PurchaseOrder order) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "编辑采购单", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setBackground(new Color(255, 255, 240));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(new Color(255, 255, 240));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 采购单号（不可编辑）
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("采购单号:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        JTextField orderNoField = new JTextField(order.getOrderNo());
        orderNoField.setEditable(false);
        orderNoField.setFont(new Font("微软雅黑", Font.BOLD, 12));
        orderNoField.setForeground(Color.BLUE);
        orderNoField.setBackground(new Color(240, 240, 240));
        formPanel.add(orderNoField, gbc);

        // 供应商（不可编辑）
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("供应商:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        JTextField supplierField = new JTextField(order.getSupplierName());
        supplierField.setEditable(false);
        supplierField.setBackground(new Color(240, 240, 240));
        formPanel.add(supplierField, gbc);

        // 商品（不可编辑）
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("商品:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        JTextField goodsField = new JTextField(order.getGoodsName());
        goodsField.setEditable(false);
        goodsField.setBackground(new Color(240, 240, 240));
        formPanel.add(goodsField, gbc);

        // 采购单价
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("采购单价:"), gbc);

        gbc.gridx = 1;
        JTextField priceField = new JTextField(order.getPurchaseUnitPrice().toString());
        priceField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(priceField, gbc);

        gbc.gridx = 2;
        JLabel priceTipLabel = new JLabel("可修改");
        priceTipLabel.setFont(new Font("微软雅黑", Font.ITALIC, 10));
        priceTipLabel.setForeground(Color.GRAY);
        formPanel.add(priceTipLabel, gbc);

        // 采购数量
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("采购数量:"), gbc);

        gbc.gridx = 1;
        JTextField numField = new JTextField(order.getPurchaseNum().toString());
        numField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(numField, gbc);

        gbc.gridx = 2;
        JButton calcBtn = new JButton("计算");
        calcBtn.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        calcBtn.addActionListener(e -> {
            try {
                BigDecimal price = new BigDecimal(priceField.getText());
                int num = Integer.parseInt(numField.getText());
                BigDecimal total = price.multiply(BigDecimal.valueOf(num));
                JOptionPane.showMessageDialog(dialog,
                        String.format("总金额: %.2f", total), "计算结果", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "请输入有效数字", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        formPanel.add(calcBtn, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(255, 255, 240));
        JButton saveBtn = new JButton("💾 保存");
        saveBtn.setFont(new Font("微软雅黑", Font.BOLD, 12));
        saveBtn.setBackground(new Color(0, 153, 51));
        saveBtn.setForeground(Color.WHITE);
        JButton cancelBtn = new JButton("✗ 取消");
        cancelBtn.setFont(new Font("微软雅黑", Font.BOLD, 12));
        cancelBtn.setBackground(new Color(102, 102, 102));
        cancelBtn.setForeground(Color.WHITE);

        saveBtn.addActionListener(e -> {
            try {
                BigDecimal newPrice = new BigDecimal(priceField.getText().trim());
                int newNum = Integer.parseInt(numField.getText().trim());

                if (newPrice.compareTo(BigDecimal.ZERO) <= 0 || newNum <= 0) {
                    JOptionPane.showMessageDialog(dialog, "采购单价和数量必须大于0", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 计算总金额
                BigDecimal totalAmount = newPrice.multiply(BigDecimal.valueOf(newNum));

                // 更新采购单信息
                order.setPurchaseUnitPrice(newPrice);
                order.setPurchaseNum(newNum);
                order.setTotalAmount(totalAmount);

                // 调用Service更新采购单
                boolean success = purchaseService.updatePurchaseOrder(order);

                if (success) {
                    JOptionPane.showMessageDialog(dialog, "采购单更新成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "采购单更新失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "输入数据格式错误: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void deletePurchaseOrder() {
        int selectedRow = purchaseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的采购单", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String orderNo = (String) tableModel.getValueAt(selectedRow, 1);
        String goodsName = (String) tableModel.getValueAt(selectedRow, 3);
        String status = (String) tableModel.getValueAt(selectedRow, 7);

        // 检查是否可以删除
        if ("已入库".equals(status)) {
            JOptionPane.showMessageDialog(this, "已入库的采购单不能删除", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("确定要删除采购单吗？\n\n采购单号: %s\n商品: %s", orderNo, goodsName),
                "确认删除",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // 调用删除服务方法
            boolean success = purchaseService.deletePurchaseOrder(orderNo);
            if (success) {
                JOptionPane.showMessageDialog(this, "采购单删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "采购单删除失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editSelectedSupplier() {
        try {
            // 获取当前选中的供应商
            Supplier selectedSupplier = (Supplier) supplierCombo.getSelectedItem();
            if (selectedSupplier == null) {
                JOptionPane.showMessageDialog(this, "请先选择一个供应商", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 创建编辑对话框
            showEditSupplierDialog(selectedSupplier);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "编辑供应商失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedSupplier() {
        try {
            // 获取当前选中的供应商
            Supplier selectedSupplier = (Supplier) supplierCombo.getSelectedItem();
            if (selectedSupplier == null) {
                JOptionPane.showMessageDialog(this, "请先选择一个供应商", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    String.format("确定要删除供应商 '%s' 吗？\n\n这将影响相关的采购单。", selectedSupplier.getSupplierName()),
                    "确认删除",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                // 这里需要调用PurchaseService中的deleteSupplier方法
                // 你需要确保PurchaseService中有这个方法
                boolean success = purchaseService.deleteSupplier(selectedSupplier.getSupplierId());
                if (success) {
                    JOptionPane.showMessageDialog(this, "供应商删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    loadSuppliers(); // 刷新供应商列表
                    loadData(); // 刷新采购单列表
                } else {
                    JOptionPane.showMessageDialog(this, "供应商删除失败\n该供应商可能已有相关的采购记录", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "删除供应商失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showEditSupplierDialog(Supplier supplier) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "编辑供应商", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setBackground(new Color(245, 250, 255));

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(new Color(245, 250, 255));

        formPanel.add(new JLabel("供应商ID:"));
        JTextField idField = new JTextField(String.valueOf(supplier.getSupplierId()));
        idField.setEditable(false);
        idField.setBackground(new Color(240, 240, 240));
        formPanel.add(idField);

        formPanel.add(new JLabel("供应商名称:"));
        JTextField nameField = new JTextField(supplier.getSupplierName());
        nameField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(nameField);

        formPanel.add(new JLabel("联系方式:"));
        JTextField contactField = new JTextField(supplier.getContact());
        contactField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        contactField.setToolTipText("电话、邮箱、地址等");
        formPanel.add(contactField);

        formPanel.add(new JLabel("合作状态:"));
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"正常", "暂停"});
        statusCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statusCombo.setSelectedItem(supplier.getCooperationStatus());
        formPanel.add(statusCombo);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(245, 250, 255));
        JButton saveBtn = new JButton("💾 保存");
        saveBtn.setFont(new Font("微软雅黑", Font.BOLD, 12));
        saveBtn.setBackground(new Color(0, 153, 51));
        saveBtn.setForeground(Color.black);
        JButton cancelBtn = new JButton("✗ 取消");
        cancelBtn.setFont(new Font("微软雅黑", Font.BOLD, 12));
        cancelBtn.setBackground(new Color(102, 102, 102));
        cancelBtn.setForeground(Color.black);

        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String contact = contactField.getText().trim();
            String status = (String) statusCombo.getSelectedItem();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "供应商名称不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (contact.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "联系方式不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 这里需要调用PurchaseService中的updateSupplier方法
            // 你需要确保PurchaseService中有这个方法
            boolean success = purchaseService.updateSupplier(supplier.getSupplierId(), name, contact, status);
            if (success) {
                JOptionPane.showMessageDialog(dialog,
                        String.format("供应商更新成功！\n\n名称: %s\n联系方式: %s\n状态: %s",
                                name, contact, status),
                        "成功",
                        JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadSuppliers(); // 刷新供应商列表
            } else {
                JOptionPane.showMessageDialog(dialog, "供应商更新失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
}