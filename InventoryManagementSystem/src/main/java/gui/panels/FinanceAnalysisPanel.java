package main.java.gui.panels;

import main.java.gui.dialogs.MainFrame;
import main.java.service.FinanceService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Map;

public class FinanceAnalysisPanel extends JPanel {
    private FinanceService financeService;
    private JTable financeTable;
    private DefaultTableModel tableModel;

    public FinanceAnalysisPanel() {
        financeService = new FinanceService();
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton purchaseCostBtn = new JButton("采购成本统计");
        purchaseCostBtn.addActionListener(e -> showPurchaseCostStatistics());
        buttonPanel.add(purchaseCostBtn);

        JButton salesRevenueBtn = new JButton("销售收入统计");
        salesRevenueBtn.addActionListener(e -> showSalesRevenueStatistics());
        buttonPanel.add(salesRevenueBtn);

        JButton profitBtn = new JButton("利润计算");
        profitBtn.addActionListener(e -> showProfitStatistics());
        buttonPanel.add(profitBtn);

        add(buttonPanel, BorderLayout.NORTH);

        // 创建表格
        String[] columnNames = {"统计项目", "金额/数量", "说明"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        financeTable = new JTable(tableModel);
        financeTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(financeTable);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void showPurchaseCostStatistics() {
        tableModel.setRowCount(0);

        Map<String, Object> stats = financeService.getPurchaseCostStatistics();

        if (stats.isEmpty()) {
            tableModel.addRow(new Object[]{"暂无数据", "", ""});
            return;
        }

        DecimalFormat df = new DecimalFormat("#,###.00");

        // 显示总采购金额
        BigDecimal totalAmount = (BigDecimal) stats.get("totalAmount");
        tableModel.addRow(new Object[]{"总采购金额", "¥" + df.format(totalAmount), "所有采购单的总金额"});

        // 显示供应商采购占比
        Map<String, BigDecimal> supplierAmountMap = (Map<String, BigDecimal>) stats.get("supplierAmountMap");
        if (supplierAmountMap != null && !supplierAmountMap.isEmpty()) {
            tableModel.addRow(new Object[]{"供应商采购分布", "", "各供应商采购金额占比"});
            for (Map.Entry<String, BigDecimal> entry : supplierAmountMap.entrySet()) {
                BigDecimal amount = entry.getValue();
                double percentage = totalAmount.doubleValue() > 0 ?
                        (amount.doubleValue() / totalAmount.doubleValue() * 100) : 0;
                tableModel.addRow(new Object[]{
                        "  " + entry.getKey(),
                        "¥" + df.format(amount),
                        String.format("占比: %.2f%%", percentage)
                });
            }
        }

        // 显示商品采购统计
        Map<String, Integer> goodsQuantityMap = (Map<String, Integer>) stats.get("goodsQuantityMap");
        if (goodsQuantityMap != null && !goodsQuantityMap.isEmpty()) {
            tableModel.addRow(new Object[]{"商品采购统计", "", "各商品采购数量及平均单价"});
            for (Map.Entry<String, Integer> entry : goodsQuantityMap.entrySet()) {
                String goodsName = entry.getKey();
                int quantity = entry.getValue();
                Map<String, BigDecimal> goodsAvgPriceMap = (Map<String, BigDecimal>) stats.get("goodsAvgPriceMap");
                BigDecimal avgPrice = goodsAvgPriceMap != null ? goodsAvgPriceMap.get(goodsName) : BigDecimal.ZERO;
                tableModel.addRow(new Object[]{
                        "  " + goodsName,
                        quantity + " 件",
                        "平均单价: ¥" + (avgPrice != null ? df.format(avgPrice) : "0.00")
                });
            }
        }

        updateStatusLabel(tableModel.getRowCount());
    }

    private void showSalesRevenueStatistics() {
        tableModel.setRowCount(0);

        Map<String, Object> stats = financeService.getSalesRevenueStatistics();

        if (stats.isEmpty()) {
            tableModel.addRow(new Object[]{"暂无数据", "", ""});
            return;
        }

        DecimalFormat df = new DecimalFormat("#,###.00");

        // 显示总销售金额
        BigDecimal totalAmount = (BigDecimal) stats.get("totalAmount");
        tableModel.addRow(new Object[]{"总销售金额", "¥" + df.format(totalAmount), "所有销售单的总金额"});

        // 显示客户销售占比
        Map<String, BigDecimal> customerAmountMap = (Map<String, BigDecimal>) stats.get("customerAmountMap");
        if (customerAmountMap != null && !customerAmountMap.isEmpty()) {
            tableModel.addRow(new Object[]{"客户销售分布", "", "各客户销售金额占比"});
            for (Map.Entry<String, BigDecimal> entry : customerAmountMap.entrySet()) {
                BigDecimal amount = entry.getValue();
                double percentage = totalAmount.doubleValue() > 0 ?
                        (amount.doubleValue() / totalAmount.doubleValue() * 100) : 0;
                tableModel.addRow(new Object[]{
                        "  " + entry.getKey(),
                        "¥" + df.format(amount),
                        String.format("占比: %.2f%%", percentage)
                });
            }
        }

        // 显示商品销售统计
        Map<String, Integer> goodsQuantityMap = (Map<String, Integer>) stats.get("goodsQuantityMap");
        if (goodsQuantityMap != null && !goodsQuantityMap.isEmpty()) {
            tableModel.addRow(new Object[]{"商品销售统计", "", "各商品销售数量及平均单价"});
            for (Map.Entry<String, Integer> entry : goodsQuantityMap.entrySet()) {
                String goodsName = entry.getKey();
                int quantity = entry.getValue();
                Map<String, BigDecimal> goodsAvgPriceMap = (Map<String, BigDecimal>) stats.get("goodsAvgPriceMap");
                BigDecimal avgPrice = goodsAvgPriceMap != null ? goodsAvgPriceMap.get(goodsName) : BigDecimal.ZERO;
                tableModel.addRow(new Object[]{
                        "  " + goodsName,
                        quantity + " 件",
                        "平均单价: ¥" + (avgPrice != null ? df.format(avgPrice) : "0.00")
                });
            }
        }

        updateStatusLabel(tableModel.getRowCount());
    }

    private void showProfitStatistics() {
        tableModel.setRowCount(0);

        Map<String, Object> stats = financeService.getProfitStatistics();

        if (stats.isEmpty()) {
            tableModel.addRow(new Object[]{"暂无数据", "", ""});
            return;
        }

        DecimalFormat df = new DecimalFormat("#,###.00");

        // 显示总利润
        BigDecimal totalProfit = (BigDecimal) stats.get("totalProfit");
        tableModel.addRow(new Object[]{"总利润", "¥" + df.format(totalProfit), "所有商品的总利润"});

        // 显示各商品利润
        Map<String, BigDecimal> goodsProfitMap = (Map<String, BigDecimal>) stats.get("goodsProfitMap");
        if (goodsProfitMap != null && !goodsProfitMap.isEmpty()) {
            tableModel.addRow(new Object[]{"各商品利润", "", "各商品的利润金额及贡献占比"});
            for (Map.Entry<String, BigDecimal> entry : goodsProfitMap.entrySet()) {
                String goodsName = entry.getKey();
                BigDecimal profit = entry.getValue();
                double percentage = totalProfit.doubleValue() > 0 ?
                        (profit.doubleValue() / totalProfit.doubleValue() * 100) : 0;
                tableModel.addRow(new Object[]{
                        "  " + goodsName,
                        "¥" + df.format(profit),
                        String.format("贡献占比: %.2f%%", percentage)
                });
            }
        }

        updateStatusLabel(tableModel.getRowCount());
    }

    private void updateStatusLabel(int count) {
        Container parent = this;
        while (parent != null && !(parent instanceof MainFrame)) {
            parent = parent.getParent();
        }

        if (parent instanceof MainFrame) {
            MainFrame mainFrame = (MainFrame) parent;
            mainFrame.updateStatus("共显示 " + count + " 条统计记录");
        }
    }
}