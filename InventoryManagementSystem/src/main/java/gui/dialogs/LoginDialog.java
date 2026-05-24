package main.java.gui.dialogs;

import main.java.service.UserService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginDialog extends JDialog {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton resetButton;
    private boolean loginSuccess = false;
    private String loggedInUsername;

    public LoginDialog(Frame owner) {
        super(owner, "进销存管理系统登录", true);
        initComponents();
        setupDialog();
    }

    private void initComponents() {
        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 创建标题标签
        JLabel titleLabel = new JLabel("进销存管理系统", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 102, 204));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 创建表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("用户登录"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 用户名
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("用户名:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        usernameField = new JTextField(15);
        usernameField.setText("admin"); // 测试用默认值
        formPanel.add(usernameField, gbc);

        // 密码
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("密码:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        passwordField = new JPasswordField(15);
        passwordField.setText("admin123"); // 测试用默认值
        formPanel.add(passwordField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));

        loginButton = new JButton("登录");
        loginButton.setPreferredSize(new Dimension(80, 30));
        loginButton.setBackground(new Color(0, 102, 204));
        loginButton.setForeground(Color.black);
        loginButton.setFocusPainted(false);

        resetButton = new JButton("重置");
        resetButton.setPreferredSize(new Dimension(80, 30));
        resetButton.setBackground(new Color(102, 102, 102));
        resetButton.setForeground(Color.black);
        resetButton.setFocusPainted(false);

        // 登录按钮事件
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });

        // 重置按钮事件
        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetForm();
            }
        });

        // 按Enter键触发登录
        getRootPane().setDefaultButton(loginButton);

        buttonPanel.add(loginButton);
        buttonPanel.add(resetButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void setupDialog() {
        setSize(400, 300);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        // 窗口关闭时视为取消登录
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                loginSuccess = false;
            }
        });
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // 验证输入
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "用户名和密码不能为空！",
                    "输入错误",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // 调用UserService进行验证
            UserService userService = new UserService();
            boolean success = userService.login(username, password);

            if (success) {
                loginSuccess = true;
                loggedInUsername = username;

                // 需求规格：校验通过后，自动跳转至系统首页
                dispose(); // 关闭登录窗口

                // 在主线程中创建并显示主窗口
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        MainFrame mainFrame = new MainFrame(loggedInUsername);
                        mainFrame.setVisible(true);
                        System.out.println("用户 " + username + " 登录成功，已跳转至系统首页");
                    }
                });

            } else {
                // 需求规格：校验失败则弹出"账号或密码错误，请重新输入"提示
                JOptionPane.showMessageDialog(this,
                        "账号或密码错误，请重新输入",
                        "登录失败",
                        JOptionPane.ERROR_MESSAGE);

                // 清空密码框，让用户重新输入
                passwordField.setText("");
                passwordField.requestFocus();
            }
        } catch (Exception ex) {
            // 处理异常情况
            JOptionPane.showMessageDialog(this,
                    "系统错误：" + ex.getMessage(),
                    "系统异常",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void resetForm() {
        // 需求规格：点击"重置"按钮可清空输入内容
        usernameField.setText("");
        passwordField.setText("");
        usernameField.requestFocus();
    }

    public boolean isLoginSuccess() {
        return loginSuccess;
    }

    public String getUsername() {
        return loggedInUsername;
    }
}
