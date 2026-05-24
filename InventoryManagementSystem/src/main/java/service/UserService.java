package main.java.service;


import main.java.dao.UserDao;
import main.java.entity.User;

import java.security.MessageDigest;

public class UserService {
    private UserDao userDao = new UserDao();

    // 用户登录验证
    public boolean login(String userName, String password) {
        User user = userDao.findByUserName(userName);
        if (user == null) {
            System.out.println("用户不存在");
            return false;
        }

        // 对输入的密码进行MD5加密
        String encryptedPassword = encryptPassword(password);
        System.out.println("输入密码加密后: " + encryptedPassword);
        System.out.println("数据库密码: " + user.getPassword());

        return user.getPassword().equals(encryptedPassword);
    }


    // MD5加密方法
    private String encryptPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}