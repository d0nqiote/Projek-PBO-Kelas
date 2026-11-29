package com.mycompany.yummyrisolproject.db;

import com.mycompany.yummyrisolproject.model.Pelanggan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PelangganRepository {

    /** Semua pelanggan, atau yang nama/no HP-nya mengandung kataKunci (kosongkan untuk semua). */
    public static List<Pelanggan> ambilSemua(String kataKunci) throws SQLException {
        String sql = "SELECT * FROM pelanggan WHERE nama LIKE ? OR no_hp LIKE ? ORDER BY id_pelanggan";
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection k = Koneksi.getKoneksi(); PreparedStatement ps = k.prepareStatement(sql)) {
            String pola = "%" + kataKunci + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Pelanggan(rs.getInt("id_pelanggan"), rs.getString("nama"),
                            rs.getString("no_hp"), rs.getString("alamat")));
                }
            }
        }
        return hasil;
    }

    public static void tambah(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama, no_hp, alamat) VALUES (?, ?, ?)";
        try (Connection k = Koneksi.getKoneksi(); PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getAlamat());
            ps.executeUpdate();
        }
    }

    public static void ubah(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama = ?, no_hp = ?, alamat = ? WHERE id_pelanggan = ?";
        try (Connection k = Koneksi.getKoneksi(); PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getAlamat());
            ps.setInt(4, p.getIdPelanggan());
            ps.executeUpdate();
        }
    }

    /** Gagal (SQLException) kalau pelanggan sudah pernah punya pesanan. */
    public static void hapus(int idPelanggan) throws SQLException {
        try (Connection k = Koneksi.getKoneksi();
                PreparedStatement ps = k.prepareStatement("DELETE FROM pelanggan WHERE id_pelanggan = ?")) {
            ps.setInt(1, idPelanggan);
            ps.executeUpdate();
        }
    }
}
