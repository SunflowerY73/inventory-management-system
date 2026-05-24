package main.java.gui.panels;

import main.java.entity.Customer;
import main.java.entity.Goods;
import main.java.entity.SalesOrder;
import main.java.gui.dialogs.MainFrame;
import main.java.gui.dialogs.SearchResultDialog;
import main.java.service.SalesService;
import main.java.service.GoodsService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class SalesManagementPanel extends JPanel {
    private SalesService salesService;
    private GoodsService goodsService;
    private JTable salesTable;
    private DefaultTableModel tableModel;
    private JTextField customerSearchField;
    private JTextField goodsSearchField;
    private JTextField salesNoField;
    private JComboBox<Customer> customerCombo;
    private JComboBox<Goods> goodsCombo;
    private JTextField salesPriceField;
    private JTextField salesNumField;
    private JLabel priceTipsLabel;
    private JLabel stockInfoLabel;

    public SalesManagementPanel() {
        salesService = new SalesService();
        goodsService = new GoodsService();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建顶部面板
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        // 客户管理面板
        JPanel customerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        customerPanel.setBorder(BorderFactory.createTitledBorder("客户管理"));
        customerPanel.setBackground(new Color(245, 250, 255));

        customerPanel.add(new JLabel("搜索客户:"));
        customerSearchField = new JTextField(15);
        customerSearchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        customerPanel.add(customerSearchField);

        JButton searchCustomerBtn = new JButton("🔍 搜索");
        searchCustomerBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        searchCustomerBtn.setBackground(new Color(0, 122, 204));
        searchCustomerBtn.setForeground(Color.black);
        searchCustomerBtn.addActionListener(e -> searchCustomers());
        customerPanel.add(searchCustomerBtn);

        JButton addCustomerBtn = new JButton("➕ 新增");
        addCustomerBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        addCustomerBtn.setBackground(new Color(0, 153, 51));
        addCustomerBtn.setForeground(Color.black);
        addCustomerBtn.addActionListener(e -> showAddCustomerDialog());
        customerPanel.add(addCustomerBtn);

        // 在 customerPanel 中添加编辑和删除按钮
        JButton editCustomerBtn = new JButton("✏️ 编辑");
        editCustomerBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        editCustomerBtn.setBackground(new Color(255, 153, 0));
        editCustomerBtn.setForeground(Color.black);
        editCustomerBtn.addActionListener(e -> editSelectedCustomer());
        customerPanel.add(editCustomerBtn);

        JButton deleteCustomerBtn = new JButton("🗑️ 删除");
        deleteCustomerBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        deleteCustomerBtn.setBackground(new Color(204, 0, 0));
        deleteCustomerBtn.setForeground(Color.black);
        deleteCustomerBtn.addActionListener(e -> deleteSelectedCustomer());
        customerPanel.add(deleteCustomerBtn);
        topPanel.add(customerPanel, BorderLayout.NORTH);

        // 销售单创建面板
        JPanel createPanel = new JPanel(new GridBagLayout());
        createPanel.setBorder(BorderFactory.createTitledBorder("创建销售单"));
        createPanel.setBackground(new Color(255, 255, 240));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 客户
        gbc.gridx = 0;
        gbc.gridy = 0;
        createPanel.add(new JLabel("客户:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        customerCombo = new JComboBox<>();
        customerCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        loadCustomers();
        createPanel.add(customerCombo, gbc);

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

        // 销售单价
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        createPanel.add(new JLabel("销售单价:"), gbc);

        gbc.gridx = 1;
        salesPriceField = new JTextField();
        salesPriceField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        createPanel.add(salesPriceField, gbc);

        gbc.gridx = 2;
        priceTipsLabel = new JLabel("建议价格:");
        priceTipsLabel.setFont(new Font("微软雅黑", Font.ITALIC, 10));
        priceTipsLabel.setForeground(Color.BLUE);
        createPanel.add(priceTipsLabel, gbc);

        // 销售数量
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        createPanel.add(new JLabel("销售数量:"), gbc);

        gbc.gridx = 1;
        salesNumField = new JTextField();
        salesNumField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        salesNumField.setText("1");
        createPanel.add(salesNumField, gbc);

        gbc.gridx = 2;
        JButton calcTotalBtn = new JButton("计算总价");
        calcTotalBtn.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        calcTotalBtn.addActionListener(e -> calculateTotalAmount());
        createPanel.add(calcTotalBtn, gbc);

        // 库存信息
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        stockInfoLabel = new JLabel("选择商品查看库存信息");
        stockInfoLabel.setFont(new Font("微软雅黑", Font.ITALIC, 11));
        stockInfoLabel.setForeground(Color.BLUE);
        createPanel.add(stockInfoLabel, gbc);

        // 创建按钮
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        JButton createOrderBtn = new JButton("📝 创建销售单");
        createOrderBtn.setFont(new Font("微软雅黑", Font.BOLD, 12));
        createOrderBtn.setBackground(new Color(0, 153, 0));
        createOrderBtn.setForeground(Color.black);
        createOrderBtn.addActionListener(e -> createSalesOrder());
        createPanel.add(createOrderBtn, gbc);

        topPanel.add(createPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // 搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("销售单搜索"));
        searchPanel.setBackground(new Color(245, 245, 245));

        searchPanel.add(new JLabel("商品名称:"));
        goodsSearchField = new JTextField(15);
        goodsSearchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchPanel.add(goodsSearchField);

        searchPanel.add(new JLabel("销售单号:"));
        salesNoField = new JTextField(15);
        salesNoField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchPanel.add(salesNoField);

        JButton searchSalesBtn = new JButton("🔍 搜索");
        searchSalesBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        searchSalesBtn.setBackground(new Color(0, 122, 204));
        searchSalesBtn.setForeground(Color.black);
        searchSalesBtn.addActionListener(e -> searchSalesOrders());
        searchPanel.add(searchSalesBtn);

        JButton clearSearchBtn = new JButton("🔄 清空");
        clearSearchBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        clearSearchBtn.setBackground(new Color(102, 102, 102));
        clearSearchBtn.setForeground(Color.black);
        clearSearchBtn.addActionListener(e -> {
            goodsSearchField.setText("");
            salesNoField.setText("");
            loadData();
        });
        searchPanel.add(clearSearchBtn);

        // 销售单列表
        String[] columnNames = {"序号", "销售单号", "客户", "商品", "销售价", "数量", "总金额", "状态", "创建时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        salesTable = new JTable(tableModel);
        salesTable.setRowHeight(30);
        salesTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        salesTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽
        salesTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // 序号
        salesTable.getColumnModel().getColumn(1).setPreferredWidth(120);  // 销售单号
        salesTable.getColumnModel().getColumn(2).setPreferredWidth(120);  // 客户
        salesTable.getColumnModel().getColumn(3).setPreferredWidth(150);  // 商品
        salesTable.getColumnModel().getColumn(4).setPreferredWidth(80);   // 销售价
        salesTable.getColumnModel().getColumn(5).setPreferredWidth(60);   // 数量
        salesTable.getColumnModel().getColumn(6).setPreferredWidth(100);  // 总金额
        salesTable.getColumnModel().getColumn(7).setPreferredWidth(80);   // 状态
        salesTable.getColumnModel().getColumn(8).setPreferredWidth(150);  // 创建时间

        // 设置状态列的颜色
        salesTable.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = (String) value;
                if ("未出库".equals(status)) {
                    c.setForeground(Color.RED);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if ("已出库".equals(status)) {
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
        salesTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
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

        JScrollPane scrollPane = new JScrollPane(salesTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("📋 销售单列表"));

        // 操作按钮面板
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionPanel.setBackground(new Color(245, 245, 245));

        JButton refreshBtn = new JButton("🔄 刷新");
        refreshBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        refreshBtn.setBackground(new Color(0, 122, 204));
        refreshBtn.setForeground(Color.black);
        refreshBtn.addActionListener(e -> loadData());
        actionPanel.add(refreshBtn);

        JButton editSalesBtn = new JButton("✏️ 编辑");
        editSalesBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        editSalesBtn.setBackground(new Color(255, 153, 0));
        editSalesBtn.setForeground(Color.black);
        editSalesBtn.addActionListener(e -> editSalesOrder());
        actionPanel.add(editSalesBtn);

        JButton deleteSalesBtn = new JButton("🗑️ 删除");
        deleteSalesBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        deleteSalesBtn.setBackground(new Color(204, 0, 0));
        deleteSalesBtn.setForeground(Color.black);
        deleteSalesBtn.addActionListener(e -> deleteSalesOrder());
        actionPanel.add(deleteSalesBtn);

        JButton queryUnstockBtn = new JButton("📤 未出库");
        queryUnstockBtn.setFont(new Font("微软雅黑", Font.BOLD, 11));
        queryUnstockBtn.setBackground(new Color(153, 51, 255));
        queryUnstockBtn.setForeground(Color.black);
        queryUnstockBtn.addActionListener(e -> queryByStatus("未出库"));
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

        // 设置价格自动填充和库存验证
        setupPriceAndStockValidation();
    }

    private void setupPriceAndStockValidation() {
        goodsCombo.addActionListener(e -> {
            Goods selectedGoods = (Goods) goodsCombo.getSelectedItem();
            if (selectedGoods != null) {
                // 自动显示销售价
                BigDecimal salesPrice = selectedGoods.getSalesUnitPrice();
                salesPriceField.setText(salesPrice.toString());

                // 获取采购价并计算合理范围（保证利润）
                BigDecimal purchasePrice = selectedGoods.getPurchaseUnitPrice();
                BigDecimal minPrice = purchasePrice.multiply(new BigDecimal("1.1"));  // 最低10%利润
                BigDecimal maxPrice = purchasePrice.multiply(new BigDecimal("2.0"));  // 最高100%利润

                // 设置提示文本
                priceTipsLabel.setText(String.format(
                        "建议: %.2f - %.2f (采购价%.2f的110%%-200%%)",
                        minPrice, maxPrice, purchasePrice
                ));
                priceTipsLabel.setForeground(new Color(0, 102, 0));

                // 显示库存信息
                stockInfoLabel.setText(String.format(
                        "商品: %s | 当前库存: %d | 库存下限: %d | 库存上限: %d",
                        selectedGoods.getGoodsName(),
                        selectedGoods.getCurrentStock(),
                        selectedGoods.getStockMin(),
                        selectedGoods.getStockMax()
                ));

                // 根据库存情况设置颜色
                if (selectedGoods.getCurrentStock() < selectedGoods.getStockMin()) {
                    stockInfoLabel.setForeground(Color.RED);
                    stockInfoLabel.setText(stockInfoLabel.getText() + " ⚠️ 库存低于下限");
                } else if (selectedGoods.getCurrentStock() > selectedGoods.getStockMax()) {
                    stockInfoLabel.setForeground(Color.ORANGE);
                    stockInfoLabel.setText(stockInfoLabel.getText() + " ⚠️ 库存高于上限");
                } else {
                    stockInfoLabel.setForeground(new Color(0, 102, 0));
                }

                // 设置输入验证
                salesPriceField.setInputVerifier(new InputVerifier() {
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
                                        "价格过低！建议不低于: %.2f (保证10%%利润)", minPrice));
                                field.setForeground(Color.RED);
                                return false;
                            } else if (price.compareTo(purchasePrice.multiply(new BigDecimal("1.05"))) < 0) {
                                field.setToolTipText(String.format(
                                        "警告：价格仅高出采购价5%%，利润微薄！\n采购价: %.2f", purchasePrice));
                                field.setForeground(Color.ORANGE);
                                return true;
                            } else {
                                field.setToolTipText("价格合理");
                                field.setForeground(Color.black);
                                return true;
                            }
                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(SalesManagementPanel.this,
                                    "请输入有效的数字", "输入错误", JOptionPane.ERROR_MESSAGE);
                            return false;
                        }
                    }
                });

                // 设置数量验证
                salesNumField.setInputVerifier(new InputVerifier() {
                    @Override
                    public boolean verify(JComponent input) {
                        try {
                            JTextField field = (JTextField) input;
                            String text = field.getText().trim();
                            if (text.isEmpty()) return true;

                            int quantity = Integer.parseInt(text);

                            if (quantity <= 0) {
                                field.setToolTipText("数量必须大于0");
                                field.setForeground(Color.RED);
                                return false;
                            }

                            if (quantity > selectedGoods.getCurrentStock()) {
                                field.setToolTipText(String.format(
                                        "库存不足！当前库存: %d", selectedGoods.getCurrentStock()));
                                field.setForeground(Color.RED);
                                return false;
                            }

                            field.setToolTipText("数量合理");
                            field.setForeground(Color.black);
                            return true;

                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(SalesManagementPanel.this,
                                    "请输入有效的整数", "输入错误", JOptionPane.ERROR_MESSAGE);
                            return false;
                        }
                    }
                });
            }
        });
    }

    private void calculateTotalAmount() {
        try {
            BigDecimal price = new BigDecimal(salesPriceField.getText().trim());
            int quantity = Integer.parseInt(salesNumField.getText().trim());
            BigDecimal total = price.multiply(BigDecimal.valueOf(quantity));

            // 获取采购价计算利润
            Goods selectedGoods = (Goods) goodsCombo.getSelectedItem();
            if (selectedGoods != null) {
                BigDecimal purchasePrice = selectedGoods.getPurchaseUnitPrice();
                BigDecimal profitPerUnit = price.subtract(purchasePrice);
                BigDecimal totalProfit = profitPerUnit.multiply(BigDecimal.valueOf(quantity));
                BigDecimal profitMargin = profitPerUnit.divide(purchasePrice, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(new BigDecimal("100"));

                JOptionPane.showMessageDialog(this,
                        String.format("总金额: %.2f\n单价: %.2f × 数量: %d = %.2f\n\n" +
                                        "采购单价: %.2f\n单件利润: %.2f\n总利润: %.2f\n利润率: %.2f%%",
                                total, price, quantity, total,
                                purchasePrice, profitPerUnit, totalProfit, profitMargin),
                        "计算结果", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        String.format("总金额: %.2f\n单价: %.2f × 数量: %d = %.2f",
                                total, price, quantity, total),
                        "计算结果", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "请输入有效的单价和数量", "计算错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCustomers() {
        List<Customer> customers = salesService.getAllCustomers();
        customerCombo.removeAllItems();
        if (customers != null && !customers.isEmpty()) {
            for (Customer customer : customers) {
                customerCombo.addItem(customer);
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

        // 加载销售单数据
        List<SalesOrder> orders = salesService.getAllSalesOrders();
        if (orders != null) {
            int index = 1;
            for (SalesOrder order : orders) {
                Object[] row = {
                        index++,
                        order.getOrderNo(),
                        order.getCustomerName(),
                        order.getGoodsName(),
                        String.format("%.2f", order.getSalesUnitPrice()),
                        order.getSalesNum(),
                        String.format("%.2f", order.getTotalAmount()),
                        order.getOrderStatus(),
                        new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(order.getCreateTime())
                };
                tableModel.addRow(row);
            }
        }

        // 更新状态栏
        updateStatusLabel(orders != null ? orders.size() : 0);
    }

    private void searchCustomers() {
        String keyword = customerSearchField.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入客户名称", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 搜索客户
        List<Customer> customers = salesService.searchCustomers(keyword);

        if (customers == null || customers.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "未找到匹配的客户\n搜索关键词: " + keyword,
                    "搜索结果", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 使用统一的搜索结果对话框
        String[] columnNames = {"客户编码", "客户名称", "联系方式"};
        SearchResultDialog<Customer> dialog = new SearchResultDialog<>(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "客户搜索结果",
                columnNames,
                customers,
                customer -> new Object[]{
                        String.format("CUS%05d", customer.getCustomerId()),
                        customer.getCustomerName(),
                        customer.getContact() != null ? customer.getContact() : "未填写"
                }
        );

        dialog.setVisible(true);

        if (dialog.isItemSelected()) {
            Customer selectedCustomer = dialog.getSelectedItem();
            // 在搜索框中显示选中的客户名称
            customerSearchField.setText(selectedCustomer.getCustomerName());
            // 在下拉框中选中该客户
            for (int i = 0; i < customerCombo.getItemCount(); i++) {
                Customer c = customerCombo.getItemAt(i);
                if (c.getCustomerId() == selectedCustomer.getCustomerId()) {
                    customerCombo.setSelectedIndex(i);
                    break;
                }
            }

            JOptionPane.showMessageDialog(this,
                    String.format("已选择客户：%s\n联系方式：%s",
                            selectedCustomer.getCustomerName(),
                            selectedCustomer.getContact() != null ? selectedCustomer.getContact() : "未填写"),
                    "选择成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showAddCustomerDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "新增客户", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        dialog.setBackground(new Color(245, 250, 255));

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(new Color(245, 250, 255));

        formPanel.add(new JLabel("客户名称:"));
        JTextField nameField = new JTextField();
        nameField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(nameField);

        formPanel.add(new JLabel("联系方式:"));
        JTextField contactField = new JTextField();
        contactField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        contactField.setToolTipText("电话、邮箱等");
        formPanel.add(contactField);

        formPanel.add(new JLabel());
        JLabel tipLabel = new JLabel("💡 联系方式可以是电话、邮箱等");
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
        cancelBtn.setForeground(Color.black);

        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String contact = contactField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "客户名称不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = salesService.addCustomer(name, contact);
            if (success) {
                JOptionPane.showMessageDialog(dialog,
                        String.format("客户添加成功！\n\n名称: %s\n联系方式: %s", name, contact),
                        "成功",
                        JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadCustomers();
            } else {
                JOptionPane.showMessageDialog(dialog, "客户添加失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void createSalesOrder() {
        try {
            Customer customer = (Customer) customerCombo.getSelectedItem();
            Goods goods = (Goods) goodsCombo.getSelectedItem();

            if (customer == null || goods == null) {
                JOptionPane.showMessageDialog(this, "请选择客户和商品", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            BigDecimal salesPrice = new BigDecimal(salesPriceField.getText().trim());
            int salesNum = Integer.parseInt(salesNumField.getText().trim());

            if (salesPrice.compareTo(BigDecimal.ZERO) <= 0 || salesNum <= 0) {
                JOptionPane.showMessageDialog(this, "销售单价和数量必须大于0", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 价格验证
            BigDecimal purchasePrice = goods.getPurchaseUnitPrice();
            BigDecimal minPrice = purchasePrice.multiply(new BigDecimal("1.1"));  // 最低10%利润

            if (salesPrice.compareTo(minPrice) < 0) {
                JOptionPane.showMessageDialog(this,
                        String.format("销售价过低！建议不低于: %.2f (保证10%%利润)", minPrice),
                        "价格错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 警告检查（利润低于5%）
            if (salesPrice.compareTo(purchasePrice.multiply(new BigDecimal("1.05"))) < 0) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        String.format("警告：销售价仅高出采购价5%%，利润微薄！\n采购价: %.2f\n是否继续？", purchasePrice),
                        "价格警告", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            // 检查库存是否充足
            if (salesNum > goods.getCurrentStock()) {
                JOptionPane.showMessageDialog(this,
                        String.format("库存不足！当前库存：%d，销售数量：%d", goods.getCurrentStock(), salesNum),
                        "库存不足", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = salesService.createSalesOrder(
                    customer.getCustomerId(),
                    goods.getGoodsId(),
                    salesPrice,
                    salesNum
            );

            if (success) {
                // 计算利润信息
                BigDecimal totalAmount = salesPrice.multiply(BigDecimal.valueOf(salesNum));
                BigDecimal profitPerUnit = salesPrice.subtract(purchasePrice);
                BigDecimal totalProfit = profitPerUnit.multiply(BigDecimal.valueOf(salesNum));
                BigDecimal profitMargin = profitPerUnit.divide(purchasePrice, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(new BigDecimal("100"));

                JOptionPane.showMessageDialog(this,
                        String.format("销售单创建成功！\n\n客户: %s\n商品: %s\n数量: %d\n单价: %.2f\n总金额: %.2f\n\n" +
                                        "采购单价: %.2f\n单件利润: %.2f\n总利润: %.2f\n利润率: %.2f%%",
                                customer.getCustomerName(),
                                goods.getGoodsName(),
                                salesNum,
                                salesPrice,
                                totalAmount,
                                purchasePrice,
                                profitPerUnit,
                                totalProfit,
                                profitMargin),
                        "成功", JOptionPane.INFORMATION_MESSAGE);
                salesPriceField.setText("");
                salesNumField.setText("1");
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "销售单创建失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "输入数据格式错误: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void queryByStatus(String status) {
        tableModel.setRowCount(0);

        List<SalesOrder> orders;
        if ("全部".equals(status)) {
            orders = salesService.getAllSalesOrders();
        } else {
            orders = salesService.getSalesOrdersByStatus(status);
        }

        if (orders != null) {
            int index = 1;
            for (SalesOrder order : orders) {
                Object[] row = {
                        index++,
                        order.getOrderNo(),
                        order.getCustomerName(),
                        order.getGoodsName(),
                        String.format("%.2f", order.getSalesUnitPrice()),
                        order.getSalesNum(),
                        String.format("%.2f", order.getTotalAmount()),
                        order.getOrderStatus(),
                        new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(order.getCreateTime())
                };
                tableModel.addRow(row);
            }
        }

        updateStatusLabel(orders != null ? orders.size() : 0);
    }

    private void searchSalesOrders() {
        String goodsName = goodsSearchField.getText().trim();
        String salesNo = salesNoField.getText().trim();

        tableModel.setRowCount(0);

        List<SalesOrder> allOrders = salesService.getAllSalesOrders();
        List<SalesOrder> filteredOrders = new ArrayList<>();

        for (SalesOrder order : allOrders) {
            boolean match = true;

            if (!goodsName.isEmpty()) {
                if (!order.getGoodsName().toLowerCase().contains(goodsName.toLowerCase())) {
                    match = false;
                }
            }

            if (!salesNo.isEmpty()) {
                if (!order.getOrderNo().toLowerCase().contains(salesNo.toLowerCase())) {
                    match = false;
                }
            }

            if (match) {
                filteredOrders.add(order);
            }
        }

        int index = 1;
        for (SalesOrder order : filteredOrders) {
            Object[] row = {
                    index++,
                    order.getOrderNo(),
                    order.getCustomerName(),
                    order.getGoodsName(),
                    String.format("%.2f", order.getSalesUnitPrice()),
                    order.getSalesNum(),
                    String.format("%.2f", order.getTotalAmount()),
                    order.getOrderStatus(),
                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(order.getCreateTime())
            };
            tableModel.addRow(row);
        }

        updateStatusLabel(filteredOrders.size());
    }

    private void editSelectedCustomer() {
        try {
            // 获取当前选中的客户
            Customer selectedCustomer = (Customer) customerCombo.getSelectedItem();
            if (selectedCustomer == null) {
                JOptionPane.showMessageDialog(this, "请先选择一个客户", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 创建编辑对话框
            showEditCustomerDialog(selectedCustomer);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "编辑客户失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedCustomer() {
        try {
            // 获取当前选中的客户
            Customer selectedCustomer = (Customer) customerCombo.getSelectedItem();
            if (selectedCustomer == null) {
                JOptionPane.showMessageDialog(this, "请先选择一个客户", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    String.format("确定要删除客户 '%s' 吗？\n\n这将影响相关的销售单。", selectedCustomer.getCustomerName()),
                    "确认删除",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = salesService.deleteCustomer(selectedCustomer.getCustomerId());
                if (success) {
                    JOptionPane.showMessageDialog(this, "客户删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    loadCustomers(); // 刷新客户列表
                } else {
                    JOptionPane.showMessageDialog(this, "客户删除失败\n该客户可能已有相关的销售记录", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "删除客户失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showEditCustomerDialog(Customer customer) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "编辑客户", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setBackground(new Color(245, 250, 255));

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(new Color(245, 250, 255));

        formPanel.add(new JLabel("客户ID:"));
        JTextField idField = new JTextField(String.valueOf(customer.getCustomerId()));
        idField.setEditable(false);
        idField.setBackground(new Color(240, 240, 240));
        formPanel.add(idField);

        formPanel.add(new JLabel("客户名称:"));
        JTextField nameField = new JTextField(customer.getCustomerName());
        nameField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(nameField);

        formPanel.add(new JLabel("联系方式:"));
        JTextField contactField = new JTextField(customer.getContact());
        contactField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        contactField.setToolTipText("电话、邮箱等");
        formPanel.add(contactField);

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

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "客户名称不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (contact.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "联系方式不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = salesService.updateCustomer(customer.getCustomerId(), name, contact);
            if (success) {
                JOptionPane.showMessageDialog(dialog,
                        String.format("客户更新成功！\n\n名称: %s\n联系方式: %s", name, contact),
                        "成功",
                        JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadCustomers();
            } else {
                JOptionPane.showMessageDialog(dialog, "客户更新失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
    private void editSalesOrder() {
        int selectedRow = salesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要编辑的销售单", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String orderNo = (String) tableModel.getValueAt(selectedRow, 1);
        String status = (String) tableModel.getValueAt(selectedRow, 7);

        // 检查是否可以编辑（未出库的可以编辑）
        if ("已出库".equals(status)) {
            JOptionPane.showMessageDialog(this, "已出库的销售单不能编辑", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 获取销售单详情
        SalesOrder order = salesService.getSalesOrderByOrderNo(orderNo);

        if (order == null) {
            JOptionPane.showMessageDialog(this, "未找到销售单", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 创建编辑对话框
        showEditSalesDialog(order);
    }

    private void showEditSalesDialog(SalesOrder order) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "编辑销售单", true);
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

        // 销售单号（不可编辑）
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("销售单号:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        JTextField orderNoField = new JTextField(order.getOrderNo());
        orderNoField.setEditable(false);
        orderNoField.setFont(new Font("微软雅黑", Font.BOLD, 12));
        orderNoField.setForeground(Color.BLUE);
        orderNoField.setBackground(new Color(240, 240, 240));
        formPanel.add(orderNoField, gbc);

        // 客户（不可编辑）
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("客户:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        JTextField customerField = new JTextField(order.getCustomerName());
        customerField.setEditable(false);
        customerField.setBackground(new Color(240, 240, 240));
        formPanel.add(customerField, gbc);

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

        // 销售单价
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("销售单价:"), gbc);

        gbc.gridx = 1;
        JTextField priceField = new JTextField(order.getSalesUnitPrice().toString());
        priceField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        formPanel.add(priceField, gbc);

        gbc.gridx = 2;
        JLabel priceTipLabel = new JLabel("可修改");
        priceTipLabel.setFont(new Font("微软雅黑", Font.ITALIC, 10));
        priceTipLabel.setForeground(Color.GRAY);
        formPanel.add(priceTipLabel, gbc);

        // 销售数量
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("销售数量:"), gbc);

        gbc.gridx = 1;
        JTextField numField = new JTextField(order.getSalesNum().toString());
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
        saveBtn.setForeground(Color.black);
        JButton cancelBtn = new JButton("✗ 取消");
        cancelBtn.setFont(new Font("微软雅黑", Font.BOLD, 12));
        cancelBtn.setBackground(new Color(102, 102, 102));
        cancelBtn.setForeground(Color.black);

        saveBtn.addActionListener(e -> {
            try {
                BigDecimal newPrice = new BigDecimal(priceField.getText().trim());
                int newNum = Integer.parseInt(numField.getText().trim());

                if (newPrice.compareTo(BigDecimal.ZERO) <= 0 || newNum <= 0) {
                    JOptionPane.showMessageDialog(dialog, "销售单价和数量必须大于0", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 获取商品信息，检查库存
                Goods goods = goodsService.getGoodsById(order.getGoodsId());
                if (goods == null) {
                    JOptionPane.showMessageDialog(dialog, "商品不存在", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 计算可用的库存（当前库存 + 原销售数量）
                int availableStock = goods.getCurrentStock() + order.getSalesNum();
                if (newNum > availableStock) {
                    JOptionPane.showMessageDialog(dialog,
                            String.format("库存不足！可用库存：%d，销售数量：%d", availableStock, newNum),
                            "库存不足", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 计算总金额
                BigDecimal totalAmount = newPrice.multiply(BigDecimal.valueOf(newNum));

                // 更新销售单信息
                order.setSalesUnitPrice(newPrice);
                order.setSalesNum(newNum);
                order.setTotalAmount(totalAmount);

                // 调用Service更新销售单
                boolean success = salesService.updateSalesOrder(order);

                if (success) {
                    JOptionPane.showMessageDialog(dialog, "销售单更新成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "销售单更新失败", "错误", JOptionPane.ERROR_MESSAGE);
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

    private void deleteSalesOrder() {
        int selectedRow = salesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的销售单", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String orderNo = (String) tableModel.getValueAt(selectedRow, 1);
        String goodsName = (String) tableModel.getValueAt(selectedRow, 3);
        String status = (String) tableModel.getValueAt(selectedRow, 7);

        // 检查是否可以删除
        if ("已出库".equals(status)) {
            JOptionPane.showMessageDialog(this, "已出库的销售单不能删除", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("确定要删除销售单吗？\n\n销售单号: %s\n商品: %s", orderNo, goodsName),
                "确认删除",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // 调用删除服务方法
            boolean success = salesService.deleteSalesOrder(orderNo);
            if (success) {
                JOptionPane.showMessageDialog(this, "销售单删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "销售单删除失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateStatusLabel(int count) {
        Container parent = this;
        while (parent != null && !(parent instanceof MainFrame)) {
            parent = parent.getParent();
        }

        if (parent instanceof MainFrame) {
            MainFrame mainFrame = (MainFrame) parent;
            mainFrame.updateStatus("共 " + count + " 条销售单记录");
        }
    }
}