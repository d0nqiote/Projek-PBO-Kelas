package com.mycompany.yummyrisolproject.db;

import com.mycompany.yummyrisolproject.model.DetailPesanan;
import com.mycompany.yummyrisolproject.model.Pengguna;
import com.mycompany.yummyrisolproject.model.Pesanan;
import com.mycompany.yummyrisolproject.util.Format;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PesananRepository {

    // ===================== SIMPAN PESANAN =====================

    /**
     * Menyimpan pesanan, detailnya, dan mengurangi stok dalam SATU transaksi.
     * Kalau salah satu gagal (misalnya stok kurang), semuanya dibatalkan (rollback).
     * Mengembalikan id pesanan yang baru dibuat.
     */
    public static int simpan(Pesanan pesanan, Pengguna kasir) throws SQLException {
        try (Connection k = Koneksi.getKoneksi()) {
            k.setAutoCommit(false);
            try {
                int idPesanan = simpanInduk(k, pesanan, kasir);
                for (DetailPesanan d : pesanan.getDaftarItem()) {
                    simpanDetail(k, idPesanan, d);
                    kurangiStok(k, d);
                }
                k.commit();
                return idPesanan;
            } catch (SQLException e) {
                k.rollback();
                throw e;
            }
        }
    }

    private static int simpanInduk(Connection k, Pesanan p, Pengguna kasir) throws SQLException {
        String sql = "INSERT INTO pesanan (id_pelanggan, id_pengguna, metode_order, status, total_bayar) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = k.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getPelanggan().getIdPelanggan());
            ps.setInt(2, kasir.getIdPengguna());
            ps.setString(3, p.getMetodeOrder().toUpperCase());
            ps.setString(4, p.getStatus().toUpperCase());
            ps.setDouble(5, p.hitungTotal());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                kunci.next();
                return kunci.getInt(1);
            }
        }
    }

    private static void simpanDetail(Connection k, int idPesanan, DetailPesanan d) throws SQLException {
        String sql = "INSERT INTO detail_pesanan (id_pesanan, id_produk, jumlah, subtotal) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setInt(1, idPesanan);
            ps.setInt(2, d.getProduk().getIdProduk());
            ps.setInt(3, d.getJumlah());
            ps.setDouble(4, d.getSubtotal());
            ps.executeUpdate();
        }
    }

    private static void kurangiStok(Connection k, DetailPesanan d) throws SQLException {
        String sql = "UPDATE produk SET stok = stok - ? WHERE id_produk = ? AND stok >= ?";
        try (PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setInt(1, d.getJumlah());
            ps.setInt(2, d.getProduk().getIdProduk());
            ps.setInt(3, d.getJumlah());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Stok " + d.getProduk().getNama() + " tidak cukup.");
            }
        }
    }

    // ===================== DASHBOARD =====================

    public static int hitungPesananHariIni() throws SQLException {
        return hitungPesanan(LocalDate.now());
    }

    public static double hitungPenjualanHariIni() throws SQLException {
        return hitungPenjualan(LocalDate.now());
    }

    /** Pesanan terbaru: tiap baris berisi {nama pelanggan, status}. */
    public static List<String[]> ambilPesananTerbaru(int batas) throws SQLException {
        String sql = "SELECT pl.nama, ps.status FROM pesanan ps "
                + "JOIN pelanggan pl ON pl.id_pelanggan = ps.id_pelanggan "
                + "ORDER BY ps.tanggal DESC, ps.id_pesanan DESC LIMIT ?";
        List<String[]> hasil = new ArrayList<>();
        try (Connection k = Koneksi.getKoneksi(); PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new String[]{rs.getString("nama"), Format.judul(rs.getString("status"))});
                }
            }
        }
        return hasil;
    }

    // ===================== LAPORAN =====================

    /** Tanggal-tanggal yang punya pesanan, terbaru dulu (untuk isi combo box filter). */
    public static List<LocalDate> ambilTanggal() throws SQLException {
        String sql = "SELECT DISTINCT DATE(tanggal) AS tgl FROM pesanan ORDER BY tgl DESC";
        List<LocalDate> hasil = new ArrayList<>();
        try (Connection k = Koneksi.getKoneksi(); Statement st = k.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                hasil.add(rs.getDate("tgl").toLocalDate());
            }
        }
        return hasil;
    }

    /**
     * Riwayat pesanan pada satu tanggal (null = semua tanggal).
     * Tiap baris: {id, tanggal, pelanggan, metode, total, status}, siap dimasukkan ke DefaultTableModel.
     */
    public static List<Object[]> ambilRiwayat(LocalDate tanggal) throws SQLException {
        String sql = "SELECT ps.id_pesanan, ps.tanggal, pl.nama, ps.metode_order, ps.total_bayar, ps.status "
                + "FROM pesanan ps JOIN pelanggan pl ON pl.id_pelanggan = ps.id_pelanggan "
                + (tanggal == null ? "" : "WHERE DATE(ps.tanggal) = ? ")
                + "ORDER BY ps.tanggal DESC, ps.id_pesanan DESC";
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        List<Object[]> hasil = new ArrayList<>();
        try (Connection k = Koneksi.getKoneksi(); PreparedStatement ps = k.prepareStatement(sql)) {
            if (tanggal != null) {
                ps.setDate(1, Date.valueOf(tanggal));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Object[]{
                        rs.getInt("id_pesanan"),
                        rs.getTimestamp("tanggal").toLocalDateTime().format(fmt),
                        rs.getString("nama"),
                        Format.judul(rs.getString("metode_order")),
                        Format.rupiah(rs.getDouble("total_bayar")),
                        Format.judul(rs.getString("status"))
                    });
                }
            }
        }
        return hasil;
    }

    public static void ubahStatus(int idPesanan, String status) throws SQLException {
        try (Connection k = Koneksi.getKoneksi();
                PreparedStatement ps = k.prepareStatement("UPDATE pesanan SET status = ? WHERE id_pesanan = ?")) {
            ps.setString(1, status.toUpperCase());
            ps.setInt(2, idPesanan);
            ps.executeUpdate();
        }
    }

    /** Jumlah semua pesanan pada tanggal itu (null = semua tanggal). */
    public static int hitungPesanan(LocalDate tanggal) throws SQLException {
        return (int) hitung("COUNT(*)", tanggal, false);
    }

    /** Total penjualan = jumlah total_bayar pesanan berstatus SELESAI saja (null = semua tanggal). */
    public static double hitungPenjualan(LocalDate tanggal) throws SQLException {
        return hitung("COALESCE(SUM(total_bayar), 0)", tanggal, true);
    }

    private static double hitung(String ekspresi, LocalDate tanggal, boolean hanyaSelesai) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT " + ekspresi + " FROM pesanan WHERE 1 = 1");
        if (tanggal != null) {
            sql.append(" AND DATE(tanggal) = ?");
        }
        if (hanyaSelesai) {
            sql.append(" AND status = 'SELESAI'");
        }
        try (Connection k = Koneksi.getKoneksi(); PreparedStatement ps = k.prepareStatement(sql.toString())) {
            if (tanggal != null) {
                ps.setDate(1, Date.valueOf(tanggal));
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getDouble(1);
            }
        }
    }
}
