package main.java.util;

import main.java.gui.dialogs.LoginDialog;
import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        // 使用SwingUtilities.invokeLater确保在事件分发线程中运行
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // 设置系统外观
                try {
                    // 使用系统默认外观
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

                    // 设置字体 - 确保中文显示正常
                    Font font = new Font("微软雅黑", Font.PLAIN, 12);
                    UIManager.put("Button.font", font);
                    UIManager.put("Label.font", font);
                    UIManager.put("TextField.font", font);
                    UIManager.put("PasswordField.font", font);
                    UIManager.put("ComboBox.font", font);
                    UIManager.put("List.font", font);
                    UIManager.put("Menu.font", font);
                    UIManager.put("MenuItem.font", font);
                    UIManager.put("Table.font", font);
                    UIManager.put("TableHeader.font", font);

                } catch (Exception e) {
                    e.printStackTrace();
                }

                // 按照需求规格：操作员打开系统，进入登录界面
                System.out.println("=== 进销存管理系统启动 ===");
                System.out.println("显示登录界面...");

                // 创建登录对话框
                LoginDialog loginDialog = new LoginDialog(null);
                loginDialog.setVisible(true);

                // 检查登录结果
                if (loginDialog.isLoginSuccess()) {
                    // 需求规格：校验通过后，自动跳转至系统首页
                    // 已经在LoginDialog中处理，这里只需记录日志
                    System.out.println("登录成功，系统首页已显示");
                } else {
                    // 用户取消或关闭登录窗口
                    System.out.println("登录取消或失败，程序退出");
                    System.exit(0);
                }
            }
        });
    }
}
