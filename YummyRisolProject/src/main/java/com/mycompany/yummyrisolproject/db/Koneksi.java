package com.mycompany.yummyrisolproject.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Membuka koneksi ke MySQL. Sesuaikan USER dan PASSWORD dengan Laragon/XAMPP kamu. */
public class Koneksi {

    private static final String URL = "jdbc:mysql://localhost:3306/yummy_risol";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getKoneksi() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
