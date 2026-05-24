package main.java.gui.panels;

import main.java.entity.Goods;
import main.java.gui.dialogs.MainFrame;
import main.java.service.GoodsService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.List;

public class GoodsManagementPanel extends JPanel {
    private GoodsService goodsService;
    private JTable goodsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> searchTypeCombo;

    public GoodsManagementPanel() {
        goodsService = new GoodsService();
        initComponents();
        loadGoodsData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建顶部工具栏
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        // 搜索框
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("搜索类型:"));

        searchTypeCombo = new JComboBox<>(new String[]{"商品名称", "商品编码", "商品类别"});
        searchTypeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchPanel.add(searchTypeCombo);

        searchPanel.add(new JLabel("关键字:"));
        searchField = new JTextField(20);
        searchPanel.add(searchField);

        JButton searchButton = new JButton("搜索");
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchGoods();
            }
        });
        searchPanel.add(searchButton);

        JButton refreshButton = new JButton("刷新");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadGoodsData();
            }
        });
        searchPanel.add(refreshButton);

        topPanel.add(searchPanel, BorderLayout.WEST);

        // 添加商品按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("添加商品");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAddGoodsDialog();
            }
        });

        JButton editButton = new JButton("编辑商品");
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editSelectedGoods();
            }
        });

        JButton deleteButton = new JButton("删除商品");
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSelectedGoods();
            }
        });

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        topPanel.add(buttonPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // 创建商品表格
        String[] columnNames = {"序号", "商品编码", "商品名称", "类别", "采购价", "销售价", "库存", "下限", "上限", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        goodsTable = new JTable(tableModel);
        goodsTable.setRowHeight(25);
        goodsTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // 序号
        goodsTable.getColumnModel().getColumn(1).setPreferredWidth(80);   // 商品编码
        goodsTable.getColumnModel().getColumn(2).setPreferredWidth(150);  // 名称
        goodsTable.getColumnModel().getColumn(3).setPreferredWidth(80);   // 类别
        goodsTable.getColumnModel().getColumn(4).setPreferredWidth(80);   // 采购价
        goodsTable.getColumnModel().getColumn(5).setPreferredWidth(80);   // 销售价
        goodsTable.getColumnModel().getColumn(6).setPreferredWidth(60);   // 库存
        goodsTable.getColumnModel().getColumn(7).setPreferredWidth(60);   // 下限
        goodsTable.getColumnModel().getColumn(8).setPreferredWidth(60);   // 上限
        goodsTable.getColumnModel().getColumn(9).setPreferredWidth(80);   // 状态

        // 添加状态列颜色渲染器
        goodsTable.getColumnModel().getColumn(9).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    String status = value.toString();
                    if ("低于下限".equals(status)) {
                        c.setForeground(Color.RED);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else if ("高于上限".equals(status)) {
                        c.setForeground(Color.ORANGE);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else {
                        c.setForeground(Color.black);
                    }
                }
                setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        });

        // 添加滚动条
        JScrollPane scrollPane = new JScrollPane(goodsTable);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadGoodsData() {
        tableModel.setRowCount(0);
        List<Goods> goodsList = goodsService.getAllGoods();

        int index = 1;
        for (Goods goods : goodsList) {
            String status = "正常";

            if (goods.getCurrentStock() < goods.getStockMin()) {
                status = "低于下限";
            } else if (goods.getCurrentStock() > goods.getStockMax()) {
                status = "高于上限";
            }

            Object[] row = {
                    index++, // 序号
                    String.format("G%05d", goods.getGoodsId()), // 商品编码格式
                    goods.getGoodsName(),
                    goods.getGoodsType(),
                    String.format("%.2f", goods.getPurchaseUnitPrice()),
                    String.format("%.2f", goods.getSalesUnitPrice()),
                    goods.getCurrentStock(),
                    goods.getStockMin(),
                    goods.getStockMax(),
                    status
            };
            tableModel.addRow(row);
        }
        updateStatusLabel(goodsList.size());
    }

    private void updateStatusLabel(int count) {
        // 找到MainFrame并更新状态
        Container parent = this;
        while (parent != null && !(parent instanceof MainFrame)) {
            parent = parent.getParent();
        }

        if (parent instanceof MainFrame) {
            MainFrame mainFrame = (MainFrame) parent;
            mainFrame.updateStatus("共 " + count + " 条记录");
        }
    }

    private void searchGoods() {
        String keyword = searchField.getText().trim();
        String searchType = (String) searchTypeCombo.getSelectedItem();

        if (keyword.isEmpty()) {
            loadGoodsData();
            return;
        }

        // 清空表格
        tableModel.setRowCount(0);

        // 搜索商品
        List<Goods> goodsList;
        if ("商品编码".equals(searchType)) {
            // 处理商品编码搜索
            goodsList = goodsService.searchGoodsByCode(keyword);
        } else if ("商品类别".equals(searchType)) {
            // 按类别搜索
            goodsList = goodsService.searchGoodsByType(keyword);
        } else {
            // 默认按名称搜索
            goodsList = goodsService.searchGoods(keyword);
        }

        int index = 1;
        for (Goods goods : goodsList) {
            String status = "正常";
            if (goods.getCurrentStock() < goods.getStockMin()) {
                status = "低于下限";
            } else if (goods.getCurrentStock() > goods.getStockMax()) {
                status = "高于上限";
            }

            Object[] row = {
                    index++,
                    String.format("G%05d", goods.getGoodsId()), // 保持一致的编码格式
                    goods.getGoodsName(),
                    goods.getGoodsType(),
                    String.format("%.2f", goods.getPurchaseUnitPrice()),
                    String.format("%.2f", goods.getSalesUnitPrice()),
                    goods.getCurrentStock(),
                    goods.getStockMin(),
                    goods.getStockMax(),
                    status
            };
            tableModel.addRow(row);
        }

        updateStatusLabel(goodsList.size());
    }

    private void editSelectedGoods() {
        int selectedRow = goodsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要编辑的商品！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 从表格第二列获取商品编码，并解析出ID
        String goodsCode = (String) tableModel.getValueAt(selectedRow, 1);
        int goodsId = Integer.parseInt(goodsCode.substring(1)); // 去掉"G"前缀并转换为int

        Goods goods = goodsService.getGoodsById(goodsId);

        if (goods == null) {
            JOptionPane.showMessageDialog(this, "商品不存在！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 创建编辑商品对话框
        showEditGoodsDialog(goods);
    }

    private void showAddGoodsDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "添加商品", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel nameLabel = new JLabel("商品名称:");
        JTextField nameField = new JTextField();
        formPanel.add(nameLabel);
        formPanel.add(nameField);

        JLabel typeLabel = new JLabel("商品类别:");
        JTextField typeField = new JTextField();
        formPanel.add(typeLabel);
        formPanel.add(typeField);

        JLabel purchaseLabel = new JLabel("采购单价:");
        JTextField purchaseField = new JTextField();
        formPanel.add(purchaseLabel);
        formPanel.add(purchaseField);

        JLabel salesLabel = new JLabel("销售单价:");
        JTextField salesField = new JTextField();
        formPanel.add(salesLabel);
        formPanel.add(salesField);

        JLabel minLabel = new JLabel("库存下限:");
        JTextField minField = new JTextField();
        formPanel.add(minLabel);
        formPanel.add(minField);

        JLabel maxLabel = new JLabel("库存上限:");
        JTextField maxField = new JTextField();
        formPanel.add(maxLabel);
        formPanel.add(maxField);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String name = nameField.getText().trim();
                    String type = typeField.getText().trim();
                    BigDecimal purchasePrice = new BigDecimal(purchaseField.getText().trim());
                    BigDecimal salesPrice = new BigDecimal(salesField.getText().trim());
                    int stockMin = Integer.parseInt(minField.getText().trim());
                    int stockMax = Integer.parseInt(maxField.getText().trim());

                    if (name.isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "商品名称不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    boolean success = goodsService.addGoods(name, type, purchasePrice, salesPrice, stockMin, stockMax);
                    if (success) {
                        JOptionPane.showMessageDialog(dialog, "商品添加成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        loadGoodsData();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "商品添加失败！", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "输入数据格式错误！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void showEditGoodsDialog(Goods goods) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "编辑商品", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel idLabel = new JLabel("商品ID:");
        JTextField idField = new JTextField(String.valueOf(goods.getGoodsId()));
        idField.setEditable(false);
        formPanel.add(idLabel);
        formPanel.add(idField);

        JLabel nameLabel = new JLabel("商品名称:");
        JTextField nameField = new JTextField(goods.getGoodsName());
        formPanel.add(nameLabel);
        formPanel.add(nameField);

        JLabel typeLabel = new JLabel("商品类别:");
        JTextField typeField = new JTextField(goods.getGoodsType());
        formPanel.add(typeLabel);
        formPanel.add(typeField);

        JLabel purchaseLabel = new JLabel("采购单价:");
        JTextField purchaseField = new JTextField(goods.getPurchaseUnitPrice().toString());
        formPanel.add(purchaseLabel);
        formPanel.add(purchaseField);

        JLabel salesLabel = new JLabel("销售单价:");
        JTextField salesField = new JTextField(goods.getSalesUnitPrice().toString());
        formPanel.add(salesLabel);
        formPanel.add(salesField);

        JLabel minLabel = new JLabel("库存下限:");
        JTextField minField = new JTextField(String.valueOf(goods.getStockMin()));
        formPanel.add(minLabel);
        formPanel.add(minField);

        JLabel maxLabel = new JLabel("库存上限:");
        JTextField maxField = new JTextField(String.valueOf(goods.getStockMax()));
        formPanel.add(maxLabel);
        formPanel.add(maxField);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String name = nameField.getText().trim();
                    String type = typeField.getText().trim();
                    BigDecimal purchasePrice = new BigDecimal(purchaseField.getText().trim());
                    BigDecimal salesPrice = new BigDecimal(salesField.getText().trim());
                    int stockMin = Integer.parseInt(minField.getText().trim());
                    int stockMax = Integer.parseInt(maxField.getText().trim());

                    if (name.isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "商品名称不能为空！", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    boolean success = goodsService.updateGoods(goods.getGoodsId(), name, type, purchasePrice, salesPrice, stockMin, stockMax);
                    if (success) {
                        JOptionPane.showMessageDialog(dialog, "商品更新成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        loadGoodsData();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "商品更新失败！", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "输入数据格式错误！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void deleteSelectedGoods() {
        int selectedRow = goodsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的商品！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 从表格第二列获取商品编码，并解析出ID
        String goodsCode = (String) tableModel.getValueAt(selectedRow, 1);
        int goodsId = Integer.parseInt(goodsCode.substring(1)); // 去掉"G"前缀并转换为int
        String goodsName = (String) tableModel.getValueAt(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除商品 '" + goodsName + "' 吗？",
                "确认删除",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = goodsService.deleteGoods(goodsId);
                if (success) {
                    JOptionPane.showMessageDialog(this, "商品删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    loadGoodsData(); // 刷新表格
                } else {
                    JOptionPane.showMessageDialog(this, "商品删除失败！该商品可能还有库存或已关联业务单据。", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "删除商品时发生错误：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}