package main.java.gui.dialogs;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Function;

public class SearchResultDialog<T> extends JDialog {
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private T selectedItem;
    private boolean itemSelected = false;

    public SearchResultDialog(Frame owner, String title, String[] columnNames,
                              List<T> items, Function<T, Object[]> rowMapper) {
        super(owner, title, true);
        initComponents(title, columnNames, items, rowMapper);
        setupDialog();
    }

    public T getSelectedItem() {
        return selectedItem;
    }

    public boolean isItemSelected() {
        return itemSelected;
    }

    private void initComponents(String title, String[] columnNames,
                                List<T> items, Function<T, Object[]> rowMapper) {
        setLayout(new BorderLayout(10, 10));
        setSize(800, 600);
        setLocationRelativeTo(getOwner());

        // 标题面板
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        titlePanel.setBackground(new Color(240, 245, 255));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 102, 204));
        titlePanel.add(titleLabel, BorderLayout.NORTH);

        // 统计信息面板
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statsPanel.setBackground(new Color(240, 245, 255));

        JLabel countLabel = new JLabel("找到 " + items.size() + " 条记录");
        countLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        countLabel.setForeground(new Color(0, 102, 0));
        statsPanel.add(countLabel);

        if (items.size() > 0) {
            JLabel tipLabel = new JLabel("双击行选择，或单击选择后点击'选择'按钮");
            tipLabel.setFont(new Font("微软雅黑", Font.ITALIC, 11));
            tipLabel.setForeground(Color.GRAY);
            statsPanel.add(tipLabel);
        }

        titlePanel.add(statsPanel, BorderLayout.SOUTH);
        add(titlePanel, BorderLayout.NORTH);

        // 创建表格
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultTable = new JTable(tableModel);
        resultTable.setRowHeight(35);
        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        resultTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 填充数据
        for (T item : items) {
            Object[] rowData = rowMapper.apply(item);
            tableModel.addRow(rowData);
        }

        // 设置列宽
        int columnCount = columnNames.length;
        int[] columnWidths = {100, 200, 150, 100}; // 可以根据实际情况调整
        for (int i = 0; i < Math.min(columnCount, columnWidths.length); i++) {
            resultTable.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
        }

        // 设置渲染器（统一样式）
        resultTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // 设置背景色
                if (isSelected) {
                    c.setBackground(new Color(200, 220, 255));
                    c.setForeground(Color.black);
                } else if (row % 2 == 0) {
                    c.setBackground(new Color(245, 250, 255));
                    c.setForeground(Color.black);
                } else {
                    c.setBackground(Color.white);
                    c.setForeground(Color.black);
                }

                // 设置对齐方式
                if (value instanceof Number) {
                    setHorizontalAlignment(JLabel.RIGHT);
                } else if (column == 0) { // ID列居中
                    setHorizontalAlignment(JLabel.CENTER);
                } else {
                    setHorizontalAlignment(JLabel.LEFT);
                }

                // 设置字体
                if (value != null && value.toString().contains("未填写")) {
                    c.setForeground(Color.RED);
                    c.setFont(c.getFont().deriveFont(Font.BOLD | Font.ITALIC));
                }

                return c;
            }
        });

        // 添加滚动条
        JScrollPane scrollPane = new JScrollPane(resultTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "搜索结果列表"
        ));
        add(scrollPane, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(245, 245, 245));

        JButton selectButton = new JButton("✓ 选择");
        selectButton.setPreferredSize(new Dimension(120, 40));
        selectButton.setBackground(new Color(0, 153, 51));
        selectButton.setForeground(Color.black);
        selectButton.setFont(new Font("微软雅黑", Font.BOLD, 13));
        selectButton.setFocusPainted(false);

        JButton cancelButton = new JButton("✗ 取消");
        cancelButton.setPreferredSize(new Dimension(120, 40));
        cancelButton.setBackground(new Color(153, 153, 153));
        cancelButton.setForeground(Color.black);
        cancelButton.setFont(new Font("微软雅黑", Font.BOLD, 13));
        cancelButton.setFocusPainted(false);

        // 选择按钮事件
        selectButton.addActionListener(e -> {
            int selectedRow = resultTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                        "请先选择一条记录",
                        "提示",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            selectedItem = items.get(selectedRow);
            itemSelected = true;
            dispose();
        });

        // 取消按钮事件
        cancelButton.addActionListener(e -> {
            itemSelected = false;
            dispose();
        });

        // 双击选择事件
        resultTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = resultTable.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        selectedItem = items.get(row);
                        itemSelected = true;
                        dispose();
                    }
                }
            }
        });

        // 快捷键支持
        getRootPane().setDefaultButton(selectButton);

        buttonPanel.add(selectButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setupDialog() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(true);

        // 窗口关闭时处理
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                itemSelected = false;
            }
        });
    }
}