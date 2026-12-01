package com.mycompany.yummyrisolproject.db;

import com.mycompany.yummyrisolproject.model.Produk;
import com.mycompany.yummyrisolproject.model.ProdukFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProdukRepository {

    /** Semua produk, atau yang namanya/rasanya mengandung kataKunci (kosongkan untuk semua). */
    public static List<Produk> ambilSemua(String kataKunci) throws SQLException {
        String sql = "SELECT * FROM produk WHERE nama_produk LIKE ? OR rasa LIKE ? ORDER BY id_produk";
        List<Produk> hasil = new ArrayList<>();
        try (Connection k = Koneksi.getKoneksi(); PreparedStatement ps = k.prepareStatement(sql)) {
            String pola = "%" + kataKunci + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(dariBaris(rs));
                }
            }
        }
        return hasil;
    }
    
    /** True kalau sudah ada produk dengan nama dan tipe yang sama (selain produk dengan id tertentu). */
    public static boolean sudahAda(String nama, String tipe, int idDiabaikan) throws SQLException {
        String sql = "SELECT COUNT(*) FROM produk WHERE LOWER(nama_produk) = LOWER(?) AND tipe = ? AND id_produk <> ?";
        try (Connection k = Koneksi.getKoneksi(); PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setString(1, nama.trim());
            ps.setString(2, tipe.toUpperCase());
            ps.setInt(3, idDiabaikan);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** Nama produk yang stoknya sudah sama dengan atau di bawah stok minimum. */
    public static List<String> ambilStokMenipis() throws SQLException {
        String sql = "SELECT nama_produk FROM produk WHERE stok <= stok_minimum ORDER BY nama_produk";
        List<String> hasil = new ArrayList<>();
        try (Connection k = Koneksi.getKoneksi(); Statement st = k.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                hasil.add(rs.getString("nama_produk"));
            }
        }
        return hasil;
    }

    public static void tambah(Produk p) throws SQLException {
        String sql = "INSERT INTO produk (nama_produk, jenis, rasa, tipe, isi, harga, stok, stok_minimum) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection k = Koneksi.getKoneksi(); PreparedStatement ps = k.prepareStatement(sql)) {
            isiParameter(ps, p);
            ps.executeUpdate();
        }
    }

    public static void ubah(Produk p) throws SQLException {
        String sql = "UPDATE produk SET nama_produk = ?, jenis = ?, rasa = ?, tipe = ?, isi = ?, "
                + "harga = ?, stok = ?, stok_minimum = ? WHERE id_produk = ?";
        try (Connection k = Koneksi.getKoneksi(); PreparedStatement ps = k.prepareStatement(sql)) {
            isiParameter(ps, p);
            ps.setInt(9, p.getIdProduk());
            ps.executeUpdate();
        }
    }

    /** Gagal (SQLException) kalau produk sudah pernah dipakai di pesanan. */
    public static void hapus(int idProduk) throws SQLException {
        try (Connection k = Koneksi.getKoneksi();
                PreparedStatement ps = k.prepareStatement("DELETE FROM produk WHERE id_produk = ?")) {
            ps.setInt(1, idProduk);
            ps.executeUpdate();
        }
    }

    private static void isiParameter(PreparedStatement ps, Produk p) throws SQLException {
        ps.setString(1, p.getNama());
        ps.setString(2, p.getJenis());
        ps.setString(3, p.getRasa());
        ps.setString(4, p.getTipe());
        ps.setInt(5, p.getIsi());
        ps.setDouble(6, p.getHarga());
        ps.setInt(7, p.getStok());
        ps.setInt(8, p.getStokMinimum());
    }

    static Produk dariBaris(ResultSet rs) throws SQLException {
        return ProdukFactory.buat(rs.getInt("id_produk"), rs.getString("nama_produk"),
                rs.getString("jenis"), rs.getString("rasa"), rs.getString("tipe"),
                rs.getInt("isi"), rs.getDouble("harga"), rs.getInt("stok"), rs.getInt("stok_minimum"));
    }
}
