package com.mycompany.yummyrisolproject.db;

import com.mycompany.yummyrisolproject.model.Pengguna;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PenggunaRepository {

    /** Mengembalikan Pengguna kalau username, password, dan peran cocok; kalau tidak cocok mengembalikan null. */
    public static Pengguna login(String username, String password, String peran) throws SQLException {
        String sql = "SELECT id_pengguna, nama, jabatan FROM pengguna "
                + "WHERE username = ? AND password = ? AND jabatan = ?";
        try (Connection k = Koneksi.getKoneksi(); PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, peran.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pengguna(rs.getInt("id_pengguna"), rs.getString("nama"), rs.getString("jabatan"));
                }
            }
        }
        return null;
    }
}
