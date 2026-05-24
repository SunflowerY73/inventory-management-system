package main.java.gui.dialogs;

import main.java.gui.panels.*;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private GoodsManagementPanel goodsManagementPanel;
    private StockInOutPanel stockInOutPanel;
    private PurchaseManagementPanel purchaseManagementPanel;
    private SalesManagementPanel salesManagementPanel;
    private FinanceAnalysisPanel financeAnalysisPanel;
    private JLabel userLabel;
    private JLabel statusLabel;

    public MainFrame() {
        initComponents();
        setupFrame();
    }

    public MainFrame(String username) {
        initComponents();
        setCurrentUser(username);
        setupFrame();
    }

    private void initComponents() {
        // 设置窗口标题
        setTitle("进销存管理系统");

        // 设置窗口大小
        setSize(900, 600);

        // 设置关闭操作
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 居中显示
        setLocationRelativeTo(null);

        // 使用CardLayout管理不同界面
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // 创建菜单栏
        createMenuBar();

        // 创建工具栏
        createToolBar();

        // 创建状态栏
        createStatusBar();

        // 添加主面板
        add(mainPanel, BorderLayout.CENTER);

        // 创建各个功能面板（延迟加载）
        // 不在构造函数中立即创建，而是在需要时创建

        // 默认显示商品管理面板
        showGoodsManagement();
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // 文件菜单
        JMenu fileMenu = new JMenu("文件");
        JMenuItem exitItem = new JMenuItem("退出");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        // 商品管理菜单
        JMenu goodsMenu = new JMenu("商品管理");
        JMenuItem goodsManageItem = new JMenuItem("商品信息管理");
        goodsManageItem.addActionListener(e -> showGoodsManagement());
        goodsMenu.add(goodsManageItem);
        menuBar.add(goodsMenu);

        // 库存管理菜单
        JMenu inventoryMenu = new JMenu("库存管理");
        JMenuItem inOutItem = new JMenuItem("出入库管理");
        inOutItem.addActionListener(e -> showStockInOut());
        inventoryMenu.add(inOutItem);
        menuBar.add(inventoryMenu);

        // 采购管理菜单
        JMenu purchaseMenu = new JMenu("采购管理");
        JMenuItem purchaseManageItem = new JMenuItem("采购管理");
        purchaseManageItem.addActionListener(e -> showPurchaseManagement());
        purchaseMenu.add(purchaseManageItem);
        menuBar.add(purchaseMenu);

        // 销售管理菜单
        JMenu salesMenu = new JMenu("销售管理");
        JMenuItem salesManageItem = new JMenuItem("销售管理");
        salesManageItem.addActionListener(e -> showSalesManagement());
        salesMenu.add(salesManageItem);
        menuBar.add(salesMenu);

        // 财务分析菜单
        JMenu financeMenu = new JMenu("财务分析");
        JMenuItem financeManageItem = new JMenuItem("财务分析");
        financeManageItem.addActionListener(e -> showFinanceAnalysis());
        financeMenu.add(financeManageItem);
        menuBar.add(financeMenu);

        // 帮助菜单
        JMenu helpMenu = new JMenu("帮助");
        JMenuItem aboutItem = new JMenuItem("关于");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void createToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);

        // 商品管理按钮
        JButton goodsBtn = new JButton("商品管理");
        goodsBtn.addActionListener(e -> showGoodsManagement());
        toolBar.add(goodsBtn);

        // 出入库管理按钮
        JButton stockBtn = new JButton("出入库管理");
        stockBtn.addActionListener(e -> showStockInOut());
        toolBar.add(stockBtn);

        // 采购管理按钮
        JButton purchaseBtn = new JButton("采购管理");
        purchaseBtn.addActionListener(e -> showPurchaseManagement());
        toolBar.add(purchaseBtn);

        // 销售管理按钮
        JButton salesBtn = new JButton("销售管理");
        salesBtn.addActionListener(e -> showSalesManagement());
        toolBar.add(salesBtn);

        // 财务分析按钮
        JButton financeBtn = new JButton("财务分析");
        financeBtn.addActionListener(e -> showFinanceAnalysis());
        toolBar.add(financeBtn);

        add(toolBar, BorderLayout.NORTH);
    }

    private void createStatusBar() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEtchedBorder());

        statusLabel = new JLabel("就绪");
        statusPanel.add(statusLabel, BorderLayout.WEST);

        userLabel = new JLabel("用户: 未登录");
        statusPanel.add(userLabel, BorderLayout.EAST);

        add(statusPanel, BorderLayout.SOUTH);
    }

    private void setupFrame() {
        // 设置窗口图标（可选）
        try {
            // 可以设置自己的图标
            // ImageIcon icon = new ImageIcon("icon.png");
            // setIconImage(icon.getImage());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 设置窗口可见
        setVisible(true);
    }

    // 显示商品管理面板
    private void showGoodsManagement() {
        if (goodsManagementPanel == null) {
            goodsManagementPanel = new GoodsManagementPanel();
            mainPanel.add(goodsManagementPanel, "GoodsManagement");
        }
        cardLayout.show(mainPanel, "GoodsManagement");
        setTitle("进销存管理系统 - 商品管理");
        updateStatus("就绪");
    }

    // 显示出入库管理面板
    private void showStockInOut() {
        if (stockInOutPanel == null) {
            stockInOutPanel = new StockInOutPanel();
            mainPanel.add(stockInOutPanel, "StockInOut");
        }
        cardLayout.show(mainPanel, "StockInOut");
        setTitle("进销存管理系统 - 出入库管理");
        updateStatus("就绪");
    }

    // 显示采购管理面板
    private void showPurchaseManagement() {
        if (purchaseManagementPanel == null) {
            purchaseManagementPanel = new PurchaseManagementPanel();
            mainPanel.add(purchaseManagementPanel, "PurchaseManagement");
        }
        cardLayout.show(mainPanel, "PurchaseManagement");
        setTitle("进销存管理系统 - 采购管理");
        updateStatus("就绪");
    }

    // 显示销售管理面板
    private void showSalesManagement() {
        if (salesManagementPanel == null) {
            salesManagementPanel = new SalesManagementPanel();
            mainPanel.add(salesManagementPanel, "SalesManagement");
        }
        cardLayout.show(mainPanel, "SalesManagement");
        setTitle("进销存管理系统 - 销售管理");
        updateStatus("就绪");
    }

    // 显示财务分析面板
    private void showFinanceAnalysis() {
        if (financeAnalysisPanel == null) {
            financeAnalysisPanel = new FinanceAnalysisPanel();
            mainPanel.add(financeAnalysisPanel, "FinanceAnalysis");
        }
        cardLayout.show(mainPanel, "FinanceAnalysis");
        setTitle("进销存管理系统 - 财务分析");
        updateStatus("就绪");
    }

    private void showAboutDialog() {
        String aboutText = "进销存管理系统\n" +
                "版本: 1.0\n" +
                "作者: 向园\n" +
                "日期: 2025-12-30\n\n" +
                "Java课程设计项目";
        JOptionPane.showMessageDialog(this, aboutText, "关于", JOptionPane.INFORMATION_MESSAGE);
    }

    // 设置当前用户
    public void setCurrentUser(String username) {
        if (userLabel != null) {
            userLabel.setText("用户: " + username);
        }
    }

    // 更新状态栏
    public void updateStatus(String status) {
        if (statusLabel != null) {
            statusLabel.setText(status);
        }
    }
}