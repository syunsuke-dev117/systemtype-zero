package com.service;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Connection;

public class ConnectionManager {
    // 定数：URLデータベース接続先
    private static final String URL  = "jdbc:mysql://localhost:3306/learning_management_system?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Tokyo";
    // ユーザ名：
    private static final String USER = "syunsuke";
    // パスワード:
    private static final String PW   = "hoge123";

    // データベース接続
    public static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(URL, USER, PW);
    }
}
