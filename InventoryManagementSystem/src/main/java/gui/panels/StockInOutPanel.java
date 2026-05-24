package main.java.gui.panels;

import main.java.entity.Goods;
import main.java.entity.PurchaseOrder;
import main.java.entity.SalesOrder;
import main.java.gui.dialogs.MainFrame;
import main.java.service.GoodsService;
import main.java.service.PurchaseService;
import main.java.service.SalesService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class StockInOutPanel extends JPanel {
    private GoodsService goodsService;
    private PurchaseService purchaseService;
    private SalesService salesService;
    private JTable inOutTable;
    private DefaultTableModel tableModel;

    // 入库相关组件
    private JComboBox<PurchaseOrder> purchaseOrderCombo;
    private JTextField quantityInField;
    private JButton inConfirmButton;
    private JLabel inStockInfoLabel;

    // 出库相关组件
    private JComboBox<SalesOrder> salesOrderCombo;
    private JTextField quantityOutField;
    private JButton outConfirmButton;
    private JLabel outStockInfoLabel;

    // 查询相关组件
    private JComboBox<String> queryTypeCombo;
    private JTextField searchGoodsNameField;
    private JTextField searchOrderNoField;
    private JTextField startDateField;
    private JTextField endDateField;

    public StockInOutPanel() {
        goodsService = new GoodsService();
        purchaseService = new PurchaseService();
        salesService = new SalesService();
        initComponents();
        // 自动加载数据
        SwingUtilities.invokeLater(() -> {
            loadPurchaseOrders();
            loadSalesOrders();
            loadInOutRecords();
        });
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建主面板，使用选项卡分隔入库和出库
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 入库面板
        JPanel inPanel = createInPanel();
        tabbedPane.addTab("📦 入库操作", inPanel);

        // 出库面板
        JPanel outPanel = createOutPanel();
        tabbedPane.addTab("📤 出库操作", outPanel);

        add(tabbedPane, BorderLayout.NORTH);

        // 创建记录表格
        String[] columnNames = {"记录编码", "操作类型", "商品名称", "数量", "关联单号", "操作时间", "操作后库存"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        inOutTable = new JTable(tableModel);
        inOutTable.setRowHeight(35);
        inOutTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        inOutTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽
        inOutTable.getColumnModel().getColumn(0).setPreferredWidth(100);  // 记录编码
        inOutTable.getColumnModel().getColumn(1).setPreferredWidth(80);   // 操作类型
        inOutTable.getColumnModel().getColumn(2).setPreferredWidth(180);  // 商品名称
        inOutTable.getColumnModel().getColumn(3).setPreferredWidth(80);   // 数量
        inOutTable.getColumnModel().getColumn(4).setPreferredWidth(180);  // 关联单号
        inOutTable.getColumnModel().getColumn(5).setPreferredWidth(180);  // 操作时间
        inOutTable.getColumnModel().getColumn(6).setPreferredWidth(120);  // 操作后库存

        // 设置渲染器 - 修复：将白色字体改为黑色
        inOutTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // 设置默认字体颜色为黑色
                c.setForeground(Color.black);

                // 隔行变色
                if (row % 2 == 0) {
                    c.setBackground(isSelected ? new Color(200, 220, 255) : new Color(245, 250, 255));
                } else {
                    c.setBackground(isSelected ? new Color(200, 220, 255) : Color.white);
                }

                // 设置对齐方式
                if (column == 3 || column == 6) { // 数量和库存列右对齐
                    setHorizontalAlignment(JLabel.RIGHT);
                } else if (column == 1) { // 操作类型列居中
                    setHorizontalAlignment(JLabel.CENTER);
                    if ("入库".equals(value)) {
                        c.setForeground(new Color(0, 153, 0)); // 绿色
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else if ("出库".equals(value)) {
                        c.setForeground(new Color(204, 0, 0)); // 红色
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    }
                } else if (column == 0) { // 编码列居中
                    setHorizontalAlignment(JLabel.CENTER);
                } else {
                    setHorizontalAlignment(JLabel.LEFT);
                }

                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(inOutTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "📋 出入库记录"
        ));
        add(scrollPane, BorderLayout.CENTER);

        // 创建查询面板
        JPanel queryPanel = createQueryPanel();
        add(queryPanel, BorderLayout.SOUTH);
    }

    private JPanel createInPanel() {
        JPanel inPanel = new JPanel(new BorderLayout(10, 10));
        inPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        inPanel.setBackground(new Color(245, 255, 245));

        // 创建入库表单
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(245, 255, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 标题
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        JLabel titleLabel = new JLabel("📦 入库操作（关联采购单）");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titleLabel.setForeground(new Color(0, 102, 0));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        formPanel.add(titleLabel, gbc);

        // 分隔线
        gbc.gridy = 1;
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(0, 153, 0));
        formPanel.add(separator, gbc);

        // 采购单选择
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        JLabel purchaseLabel = new JLabel("选择采购单:");
        purchaseLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        formPanel.add(purchaseLabel, gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        purchaseOrderCombo = new JComboBox<>();
        purchaseOrderCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        purchaseOrderCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof PurchaseOrder) {
                    PurchaseOrder order = (PurchaseOrder) value;
                    setText(String.format("%s - %s (采购数量: %d)",
                            order.getOrderNo(),
                            order.getGoodsName(),
                            order.getPurchaseNum()));
                } else if (value == null) {
                    setText("请选择采购单...");
                    setForeground(Color.GRAY);
                }
                return this;
            }
        });
        formPanel.add(purchaseOrderCombo, gbc);

        // 入库数量
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        JLabel quantityLabel = new JLabel("入库数量:");
        quantityLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        formPanel.add(quantityLabel, gbc);

        gbc.gridx = 1;
        quantityInField = new JTextField();
        quantityInField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        quantityInField.setToolTipText("请输入入库数量，不能超过采购数量");
        formPanel.add(quantityInField, gbc);

        gbc.gridx = 2;
        JButton loadInBtn = new JButton("🔄 刷新");
        loadInBtn.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        loadInBtn.setBackground(new Color(0, 122, 204));
        loadInBtn.setForeground(Color.black);
        loadInBtn.setFocusPainted(false);
        loadInBtn.addActionListener(e -> loadPurchaseOrders());
        formPanel.add(loadInBtn, gbc);

        // 库存信息显示
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        inStockInfoLabel = new JLabel("请选择采购单查看商品库存信息");
        inStockInfoLabel.setFont(new Font("微软雅黑", Font.ITALIC, 11));
        inStockInfoLabel.setForeground(Color.black);
        formPanel.add(inStockInfoLabel, gbc);

        // 操作按钮
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        inConfirmButton = new JButton("✅ 确认入库");
        inConfirmButton.setFont(new Font("微软雅黑", Font.BOLD, 13));
        inConfirmButton.setBackground(new Color(0, 153, 0));
        inConfirmButton.setForeground(Color.black);
        inConfirmButton.setFocusPainted(false);
        inConfirmButton.setPreferredSize(new Dimension(150, 40));
        inConfirmButton.addActionListener(e -> performInStock());
        formPanel.add(inConfirmButton, gbc);

        // 添加采购单选择监听，显示库存信息
        purchaseOrderCombo.addActionListener(e -> {
            PurchaseOrder selectedOrder = (PurchaseOrder) purchaseOrderCombo.getSelectedItem();
            if (selectedOrder != null) {
                try {
                    Goods goods = goodsService.getGoodsById(selectedOrder.getGoodsId());
                    if (goods != null) {
                        inStockInfoLabel.setText(String.format(
                                "商品: %s | 当前库存: %d | 采购数量: %d | 采购单价: %.2f",
                                goods.getGoodsName(),
                                goods.getCurrentStock(),
                                selectedOrder.getPurchaseNum(),
                                selectedOrder.getPurchaseUnitPrice()
                        ));
                        inStockInfoLabel.setForeground(new Color(0, 102, 0));

                        // 自动填充入库数量为采购数量
                        quantityInField.setText(String.valueOf(selectedOrder.getPurchaseNum()));
                    }
                } catch (Exception ex) {
                    inStockInfoLabel.setText("获取商品信息失败: " + ex.getMessage());
                    inStockInfoLabel.setForeground(Color.RED);
                }
            } else {
                inStockInfoLabel.setText("请选择采购单查看商品库存信息");
                inStockInfoLabel.setForeground(Color.black);
                quantityInField.setText("");
            }
        });

        inPanel.add(formPanel, BorderLayout.CENTER);

        return inPanel;
    }

    private JPanel createOutPanel() {
        JPanel outPanel = new JPanel(new BorderLayout(10, 10));
        outPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        outPanel.setBackground(new Color(255, 245, 245));

        // 创建出库表单
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(255, 245, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 标题
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        JLabel titleLabel = new JLabel("📤 出库操作（关联销售单）");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titleLabel.setForeground(new Color(153, 0, 0));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        formPanel.add(titleLabel, gbc);

        // 分隔线
        gbc.gridy = 1;
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(153, 0, 0));
        formPanel.add(separator, gbc);

        // 销售单选择
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        JLabel salesLabel = new JLabel("选择销售单:");
        salesLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        formPanel.add(salesLabel, gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        salesOrderCombo = new JComboBox<>();
        salesOrderCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        salesOrderCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof SalesOrder) {
                    SalesOrder order = (SalesOrder) value;
                    setText(String.format("%s - %s (销售数量: %d)",
                            order.getOrderNo(),
                            order.getGoodsName(),
                            order.getSalesNum()));
                } else if (value == null) {
                    setText("请选择销售单...");
                    setForeground(Color.GRAY);
                }
                return this;
            }
        });
        formPanel.add(salesOrderCombo, gbc);

        // 出库数量
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        JLabel quantityLabel = new JLabel("出库数量:");
        quantityLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        formPanel.add(quantityLabel, gbc);

        gbc.gridx = 1;
        quantityOutField = new JTextField();
        quantityOutField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        quantityOutField.setToolTipText("请输入出库数量，不能超过销售数量且不能超过库存");
        formPanel.add(quantityOutField, gbc);

        gbc.gridx = 2;
        JButton loadOutBtn = new JButton("🔄 刷新");
        loadOutBtn.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        loadOutBtn.setBackground(new Color(0, 122, 204));
        loadOutBtn.setForeground(Color.black);
        loadOutBtn.setFocusPainted(false);
        loadOutBtn.addActionListener(e -> loadSalesOrders());
        formPanel.add(loadOutBtn, gbc);

        // 库存信息显示
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        outStockInfoLabel = new JLabel("请选择销售单查看商品库存信息");
        outStockInfoLabel.setFont(new Font("微软雅黑", Font.ITALIC, 11));
        outStockInfoLabel.setForeground(Color.black);
        formPanel.add(outStockInfoLabel, gbc);

        // 操作按钮
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        outConfirmButton = new JButton("✅ 确认出库");
        outConfirmButton.setFont(new Font("微软雅黑", Font.BOLD, 13));
        outConfirmButton.setBackground(new Color(204, 0, 0));
        outConfirmButton.setForeground(Color.black);
        outConfirmButton.setFocusPainted(false);
        outConfirmButton.setPreferredSize(new Dimension(150, 40));
        outConfirmButton.addActionListener(e -> performOutStock());
        formPanel.add(outConfirmButton, gbc);

        // 添加销售单选择监听，显示库存信息
        salesOrderCombo.addActionListener(e -> {
            SalesOrder selectedOrder = (SalesOrder) salesOrderCombo.getSelectedItem();
            if (selectedOrder != null) {
                try {
                    Goods goods = goodsService.getGoodsById(selectedOrder.getGoodsId());
                    if (goods != null) {
                        outStockInfoLabel.setText(String.format(
                                "商品: %s | 当前库存: %d | 销售数量: %d | 销售单价: %.2f",
                                goods.getGoodsName(),
                                goods.getCurrentStock(),
                                selectedOrder.getSalesNum(),
                                selectedOrder.getSalesUnitPrice()
                        ));

                        // 根据库存情况设置颜色
                        if (goods.getCurrentStock() < selectedOrder.getSalesNum()) {
                            outStockInfoLabel.setForeground(Color.RED);
                            outStockInfoLabel.setText(outStockInfoLabel.getText() + " ⚠️ 库存不足");
                        } else if (goods.getCurrentStock() < goods.getStockMin()) {
                            outStockInfoLabel.setForeground(Color.ORANGE);
                            outStockInfoLabel.setText(outStockInfoLabel.getText() + " ⚠️ 库存低于下限");
                        } else {
                            outStockInfoLabel.setForeground(new Color(0, 102, 0));
                        }

                        // 自动填充出库数量为销售数量，但不能超过库存
                        int maxOut = Math.min(selectedOrder.getSalesNum(), goods.getCurrentStock());
                        quantityOutField.setText(String.valueOf(maxOut));
                    }
                } catch (Exception ex) {
                    outStockInfoLabel.setText("获取商品信息失败: " + ex.getMessage());
                    outStockInfoLabel.setForeground(Color.RED);
                }
            } else {
                outStockInfoLabel.setText("请选择销售单查看商品库存信息");
                outStockInfoLabel.setForeground(Color.black);
                quantityOutField.setText("");
            }
        });

        outPanel.add(formPanel, BorderLayout.CENTER);

        return outPanel;
    }

    private JPanel createQueryPanel() {
        JPanel queryPanel = new JPanel(new GridBagLayout());
        queryPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "🔍 记录查询"
        ));
        queryPanel.setBackground(new Color(245, 245, 245));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 第一行
        gbc.gridx = 0;
        gbc.gridy = 0;
        queryPanel.add(new JLabel("操作类型:"), gbc);

        gbc.gridx = 1;
        queryTypeCombo = new JComboBox<>(new String[]{"全部", "入库", "出库"});
        queryTypeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        queryPanel.add(queryTypeCombo, gbc);

        gbc.gridx = 2;
        queryPanel.add(new JLabel("商品名称:"), gbc);

        gbc.gridx = 3;
        searchGoodsNameField = new JTextField(15);
        searchGoodsNameField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        queryPanel.add(searchGoodsNameField, gbc);

        gbc.gridx = 4;
        queryPanel.add(new JLabel("关联单号:"), gbc);

        gbc.gridx = 5;
        searchOrderNoField = new JTextField(15);
        searchOrderNoField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        queryPanel.add(searchOrderNoField, gbc);

        // 第二行
        gbc.gridx = 0;
        gbc.gridy = 1;
        queryPanel.add(new JLabel("开始日期:"), gbc);

        gbc.gridx = 1;
        startDateField = new JTextField(10);
        startDateField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        startDateField.setToolTipText("格式：2025-12-01");
        queryPanel.add(startDateField, gbc);

        gbc.gridx = 2;
        queryPanel.add(new JLabel("结束日期:"), gbc);

        gbc.gridx = 3;
        endDateField = new JTextField(10);
        endDateField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        endDateField.setToolTipText("格式：2025-12-31");
        queryPanel.add(endDateField, gbc);

        gbc.gridx = 4;
        JButton queryButton = new JButton("🔍 查询");
        queryButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        queryButton.setBackground(new Color(0, 122, 204));
        queryButton.setForeground(Color.black);
        queryButton.addActionListener(e -> queryRecords());
        queryPanel.add(queryButton, gbc);

        gbc.gridx = 5;
        JButton refreshButton = new JButton("🔄 重置");
        refreshButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        refreshButton.setBackground(new Color(102, 102, 102));
        refreshButton.setForeground(Color.black);
        refreshButton.addActionListener(e -> {
            queryTypeCombo.setSelectedIndex(0);
            searchGoodsNameField.setText("");
            searchOrderNoField.setText("");
            startDateField.setText("");
            endDateField.setText("");
            loadInOutRecords();
        });
        queryPanel.add(refreshButton, gbc);

        return queryPanel;
    }

    private void loadPurchaseOrders() {
        SwingUtilities.invokeLater(() -> {
            try {
                List<PurchaseOrder> orders = purchaseService.getPurchaseOrdersByStatus("未入库");
                purchaseOrderCombo.removeAllItems();
                if (orders.isEmpty()) {
                    purchaseOrderCombo.addItem(null);
                    purchaseOrderCombo.setToolTipText("暂无未入库的采购单");
                    inStockInfoLabel.setText("暂无未入库的采购单");
                } else {
                    for (PurchaseOrder order : orders) {
                        purchaseOrderCombo.addItem(order);
                    }
                    purchaseOrderCombo.setToolTipText("共 " + orders.size() + " 个未入库采购单");
                    purchaseOrderCombo.setSelectedIndex(0); // 默认选择第一个
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "加载采购单失败：" + e.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void loadSalesOrders() {
        SwingUtilities.invokeLater(() -> {
            try {
                List<SalesOrder> orders = salesService.getUnstockedSalesOrders();
                salesOrderCombo.removeAllItems();
                if (orders.isEmpty()) {
                    salesOrderCombo.addItem(null);
                    salesOrderCombo.setToolTipText("暂无未出库的销售单");
                    outStockInfoLabel.setText("暂无未出库的销售单");
                } else {
                    for (SalesOrder order : orders) {
                        salesOrderCombo.addItem(order);
                    }
                    salesOrderCombo.setToolTipText("共 " + orders.size() + " 个未出库销售单");
                    salesOrderCombo.setSelectedIndex(0); // 默认选择第一个
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "加载销售单失败：" + e.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void performInStock() {
        try {
            PurchaseOrder order = (PurchaseOrder) purchaseOrderCombo.getSelectedItem();
            if (order == null) {
                JOptionPane.showMessageDialog(this, "请选择采购单！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String quantityText = quantityInField.getText().trim();
            if (quantityText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入入库数量！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(quantityText);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "数量必须为整数！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this, "数量必须大于0！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 入库数量不能超过采购数量
            if (quantity > order.getPurchaseNum()) {
                JOptionPane.showMessageDialog(this,
                        String.format("入库数量不能超过采购数量（采购数量：%d）", order.getPurchaseNum()),
                        "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = purchaseService.stockIn(order.getPurchaseOrderId(), quantity);
            if (success) {
                JOptionPane.showMessageDialog(this,
                        String.format("入库成功！\n商品：%s\n数量：%d",
                                order.getGoodsName(), quantity),
                        "成功", JOptionPane.INFORMATION_MESSAGE);
                quantityInField.setText("");
                loadPurchaseOrders();
                loadInOutRecords();
                checkStockWarning();
            } else {
                JOptionPane.showMessageDialog(this, "入库失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "入库操作失败：" + e.getMessage(),
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performOutStock() {
        try {
            SalesOrder order = (SalesOrder) salesOrderCombo.getSelectedItem();
            if (order == null) {
                JOptionPane.showMessageDialog(this, "请选择销售单！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String quantityText = quantityOutField.getText().trim();
            if (quantityText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入出库数量！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(quantityText);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "数量必须为整数！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this, "数量必须大于0！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 出库数量不能超过销售数量
            if (quantity > order.getSalesNum()) {
                JOptionPane.showMessageDialog(this,
                        String.format("出库数量不能超过销售数量（销售数量：%d）", order.getSalesNum()),
                        "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 检查库存
            Goods goods = goodsService.getGoodsById(order.getGoodsId());
            if (goods == null) {
                JOptionPane.showMessageDialog(this, "商品不存在！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (goods.getCurrentStock() < quantity) {
                JOptionPane.showMessageDialog(this,
                        String.format("库存不足！当前库存：%d，需要出库：%d",
                                goods.getCurrentStock(), quantity),
                        "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = salesService.associateStockOut(order.getSalesOrderId(), quantity);
            if (success) {
                JOptionPane.showMessageDialog(this,
                        String.format("出库成功！\n商品：%s\n数量：%d",
                                order.getGoodsName(), quantity),
                        "成功", JOptionPane.INFORMATION_MESSAGE);
                quantityOutField.setText("");
                loadSalesOrders();
                loadInOutRecords();
                checkStockWarning();
            } else {
                JOptionPane.showMessageDialog(this, "出库失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "出库操作失败：" + e.getMessage(),
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void checkStockWarning() {
        try {
            List<Goods> goodsList = goodsService.getAllGoods();
            StringBuilder warningMessage = new StringBuilder();
            int warningCount = 0;

            for (Goods goods : goodsList) {
                if (goods.getCurrentStock() < goods.getStockMin()) {
                    warningMessage.append(String.format("⚠️ 商品【%s】当前库存 %d 件，低于下限 %d 件，请及时采购！\n",
                            goods.getGoodsName(), goods.getCurrentStock(), goods.getStockMin()));
                    warningCount++;
                } else if (goods.getCurrentStock() > goods.getStockMax()) {
                    warningMessage.append(String.format("⚠️ 商品【%s】当前库存 %d 件，高于上限 %d 件，请控制采购量！\n",
                            goods.getGoodsName(), goods.getCurrentStock(), goods.getStockMax()));
                    warningCount++;
                }
            }

            if (warningCount > 0) {
                JOptionPane.showMessageDialog(this,
                        String.format("发现 %d 个库存预警：\n\n%s", warningCount, warningMessage.toString()),
                        "库存预警", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadInOutRecords() {
        queryRecords();
    }

    private void queryRecords() {
        String type = (String) queryTypeCombo.getSelectedItem();
        String goodsName = searchGoodsNameField.getText().trim();
        String orderNo = searchOrderNoField.getText().trim();
        String startDate = startDateField.getText().trim();
        String endDate = endDateField.getText().trim();

        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);

            try {
                List<Map<String, Object>> allRecords = new ArrayList<>();

                // 根据选择的类型查询不同的记录
                if ("全部".equals(type) || "入库".equals(type)) {
                    try {
                        List<Map<String, Object>> inRecords = purchaseService.getInStockRecords();
                        if (inRecords != null) {
                            allRecords.addAll(inRecords);
                        }
                    } catch (Exception e) {
                        System.err.println("获取入库记录失败：" + e.getMessage());
                    }
                }

                if ("全部".equals(type) || "出库".equals(type)) {
                    try {
                        List<Map<String, Object>> outRecords = salesService.getOutStockRecords();
                        if (outRecords != null) {
                            allRecords.addAll(outRecords);
                        }
                    } catch (Exception e) {
                        System.err.println("获取出库记录失败：" + e.getMessage());
                    }
                }

                // 过滤记录
                List<Map<String, Object>> filteredRecords = new ArrayList<>();
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

                for (Map<String, Object> record : allRecords) {
                    boolean match = true;

                    // 按商品名称过滤
                    if (!goodsName.isEmpty()) {
                        String recordGoodsName = (String) record.get("goodsName");
                        if (recordGoodsName == null || !recordGoodsName.toLowerCase().contains(goodsName.toLowerCase())) {
                            match = false;
                        }
                    }

                    // 按关联单号过滤
                    if (!orderNo.isEmpty()) {
                        String recordOrderNo = (String) record.get("orderNo");
                        if (recordOrderNo == null || !recordOrderNo.contains(orderNo)) {
                            match = false;
                        }
                    }

                    // 按日期过滤
                    if (match && (!startDate.isEmpty() || !endDate.isEmpty())) {
                        Object timeObj = record.get("time");
                        if (timeObj instanceof java.sql.Timestamp) {
                            java.sql.Timestamp timestamp = (java.sql.Timestamp) timeObj;
                            String recordDate = dateFormat.format(timestamp);

                            if (!startDate.isEmpty() && recordDate.compareTo(startDate) < 0) {
                                match = false;
                            }
                            if (!endDate.isEmpty() && recordDate.compareTo(endDate) > 0) {
                                match = false;
                            }
                        }
                    }

                    if (match) {
                        filteredRecords.add(record);
                    }
                }

                // 按时间排序（最新的在前面）
                filteredRecords.sort((a, b) -> {
                    Object timeA = a.get("time");
                    Object timeB = b.get("time");
                    if (timeA == null || timeB == null) return 0;

                    try {
                        if (timeA instanceof java.sql.Timestamp && timeB instanceof java.sql.Timestamp) {
                            return ((java.sql.Timestamp) timeB).compareTo((java.sql.Timestamp) timeA);
                        }
                    } catch (Exception e) {
                        System.err.println("时间排序失败：" + e.getMessage());
                    }
                    return 0;
                });

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                int recordId = 1;

                for (Map<String, Object> record : filteredRecords) {
                    try {
                        Object timeObj = record.get("time");
                        String timeStr = "";
                        if (timeObj != null) {
                            if (timeObj instanceof java.sql.Timestamp) {
                                timeStr = sdf.format(new Date(((java.sql.Timestamp) timeObj).getTime()));
                            }
                        }

                        // 生成记录编码
                        String recordType = (String) record.get("type");
                        String recordCode = recordType.equals("入库") ?
                                String.format("IN%05d", recordId) :
                                String.format("OUT%05d", recordId);

                        tableModel.addRow(new Object[]{
                                recordCode,
                                record.get("type"),
                                record.get("goodsName"),
                                record.get("quantity"),
                                record.get("orderNo"),
                                timeStr,
                                record.get("afterStock")
                        });
                        recordId++;
                    } catch (Exception e) {
                        System.err.println("添加表格行失败：" + e.getMessage());
                    }
                }

                updateStatusLabel(filteredRecords.size());

            } catch (Exception e) {
                System.err.println("查询记录失败：" + e.getMessage());
                JOptionPane.showMessageDialog(this,
                        "查询记录时发生错误：" + e.getMessage(),
                        "查询错误", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void updateStatusLabel(int count) {
        Container parent = this;
        while (parent != null && !(parent instanceof MainFrame)) {
            parent = parent.getParent();
        }

        if (parent instanceof MainFrame) {
            MainFrame mainFrame = (MainFrame) parent;
            mainFrame.updateStatus("共 " + count + " 条出入库记录");
        }
    }
}