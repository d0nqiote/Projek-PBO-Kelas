package com.mycompany.yummyrisolproject.ui;

import com.mycompany.yummyrisolproject.db.PelangganRepository;
import com.mycompany.yummyrisolproject.db.PesananRepository;
import com.mycompany.yummyrisolproject.db.ProdukRepository;
import com.mycompany.yummyrisolproject.model.DetailPesanan;
import com.mycompany.yummyrisolproject.model.Pelanggan;
import com.mycompany.yummyrisolproject.model.Pesanan;
import com.mycompany.yummyrisolproject.model.Produk;
import com.mycompany.yummyrisolproject.model.Sesi;
import com.mycompany.yummyrisolproject.util.Format;
import com.mycompany.yummyrisolproject.util.UiUtil;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Farah
 */
public class PesananFrame extends javax.swing.JFrame {

    /**
     * Creates new form PesananFrame
     */
    public PesananFrame() {
        initComponents();
        btnProduk.setEnabled(Sesi.isAdmin());
        btnLaporan.setEnabled(Sesi.isAdmin());
        lblDicatat.setText("Dicatat oleh: " + (Sesi.getPengguna() == null ? "-" : Sesi.getPengguna().getNama()));
        muatPilihan();
        pasangAksi();
        tampilkanItem();
    }

    // ===================== LOGIKA PESANAN =====================

    /** Pesanan yang sedang disusun di layar (belum masuk database sampai Simpan ditekan). */
    private Pesanan pesanan = new Pesanan();

    private void pasangAksi() {
        btnTambah.addActionListener(e -> tambahItem());
        btnHapusItem.addActionListener(e -> hapusItem());
        btnSimpan.addActionListener(e -> simpanPesanan());
        btnBatal.addActionListener(e -> {
            pesanan = new Pesanan();
            kosongkanForm();
        });
    }

    private void muatPilihan() {
        try {
            Object pelangganDipilih = cmbPelanggan.getSelectedItem();
            cmbPelanggan.removeAllItems();
            for (Pelanggan p : PelangganRepository.ambilSemua("")) {
                cmbPelanggan.addItem(p);
            }
            if (pelangganDipilih != null) {
                cmbPelanggan.setSelectedItem(pelangganDipilih);
            }
            cmbProduk.removeAllItems();
            for (Produk p : ProdukRepository.ambilSemua("")) {
                cmbProduk.addItem(p);
            }
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }

    private void tampilkanItem() {
        DefaultTableModel m = (DefaultTableModel) tblItem.getModel();
        m.setRowCount(0);
        for (DetailPesanan d : pesanan.getDaftarItem()) {
            m.addRow(new Object[]{d.getProduk().getNama(), Format.rupiah(d.getProduk().getHarga()),
                d.getJumlah(), Format.rupiah(d.getSubtotal())});
        }
        lblTotal.setText(Format.rupiah(pesanan.hitungTotal()));
    }

    private void tambahItem() {
        Produk produk = (Produk) cmbProduk.getSelectedItem();
        if (produk == null) {
            UiUtil.peringatan(this, "Belum ada produk yang bisa dipilih.");
            return;
        }
        int jumlah = (Integer) spnJumlah.getValue();
        if (pesanan.hitungJumlah(produk) + jumlah > produk.getStok()) {
            UiUtil.peringatan(this, "Stok " + produk.getNama() + " tinggal " + produk.getStok()
                    + " (sudah di pesanan: " + pesanan.hitungJumlah(produk) + ").");
            return;
        }
        pesanan.tambahItem(produk, jumlah);
        spnJumlah.setValue(1);
        tampilkanItem();
    }

    private void hapusItem() {
        int baris = tblItem.getSelectedRow();
        if (baris < 0) {
            UiUtil.peringatan(this, "Pilih item di daftar dulu.");
            return;
        }
        pesanan.hapusItem(tblItem.convertRowIndexToModel(baris));
        tampilkanItem();
    }

    private void simpanPesanan() {
        Pelanggan pelanggan = (Pelanggan) cmbPelanggan.getSelectedItem();
        if (pelanggan == null) {
            UiUtil.peringatan(this, "Pilih pelanggan dulu (tambahkan lewat menu Pelanggan kalau belum ada).");
            return;
        }
        if (pesanan.kosong()) {
            UiUtil.peringatan(this, "Tambahkan minimal satu item.");
            return;
        }
        if (Sesi.getPengguna() == null) {
            UiUtil.peringatan(this, "Sesi login tidak ditemukan. Silakan login ulang.");
            return;
        }
        pesanan.setPelanggan(pelanggan);
        pesanan.setMetodeOrder(cmbMetode.getSelectedItem().toString());
        pesanan.setStatus(cmbStatus.getSelectedItem().toString());
        try {
            int id = PesananRepository.simpan(pesanan, Sesi.getPengguna());
            UiUtil.info(this, "Pesanan #" + id + " tersimpan. Total " + Format.rupiah(pesanan.hitungTotal()) + ".");
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
            return;
        }
        pesanan = new Pesanan();
        kosongkanForm();
        muatPilihan();   // stok produk sudah berkurang
    }

    private void kosongkanForm() {
        spnJumlah.setValue(1);
        cmbMetode.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        tampilkanItem();
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlSidebar = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        btnDashboard = new javax.swing.JButton();
        btnProduk = new javax.swing.JButton();
        btnPelanggan = new javax.swing.JButton();
        btnPesanan = new javax.swing.JButton();
        btnLaporan = new javax.swing.JButton();
        btnKeluar = new javax.swing.JButton();
        pnlKonten = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        pnlJudul = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        pnlBody = new javax.swing.JPanel();
        pnlKiri = new javax.swing.JPanel();
        crdInput = new javax.swing.JPanel();
        crdInputIsi = new javax.swing.JPanel();
        pnlPilih = new javax.swing.JPanel();
        pnlPelanggan = new javax.swing.JPanel();
        lblPelanggan = new javax.swing.JLabel();
        cmbPelanggan = new javax.swing.JComboBox<>();
        pnlProduk = new javax.swing.JPanel();
        lblProduk = new javax.swing.JLabel();
        cmbProduk = new javax.swing.JComboBox<>();
        pnlSisi = new javax.swing.JPanel();
        pnlJumlahWrap = new javax.swing.JPanel();
        pnlJumlah = new javax.swing.JPanel();
        lblJumlah = new javax.swing.JLabel();
        spnJumlah = new javax.swing.JSpinner();
        pnlTambahWrap = new javax.swing.JPanel();
        btnTambah = new javax.swing.JButton();
        pnlItemWrap = new javax.swing.JPanel();
        crdItem = new javax.swing.JPanel();
        crdItemIsi = new javax.swing.JPanel();
        pnlHeadItem = new javax.swing.JPanel();
        lblDaftarItem = new javax.swing.JLabel();
        btnHapusItem = new javax.swing.JButton();
        scrItem = new javax.swing.JScrollPane();
        tblItem = new javax.swing.JTable();
        pnlRingkasanWrap = new javax.swing.JPanel();
        crdRingkasan = new javax.swing.JPanel();
        crdRingkasanIsi = new javax.swing.JPanel();
        pnlRingkasan = new javax.swing.JPanel();
        lblRingkasan = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        lblMetode = new javax.swing.JLabel();
        cmbMetode = new javax.swing.JComboBox<>();
        lblTotalCap = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        btnSimpan = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        lblDicatat = new javax.swing.JLabel();


        lblLogo.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblLogo.setForeground(new java.awt.Color(255, 255, 255));
        lblLogo.setText("<html>Yummy<br><font color=\"#F2B33D\">Risol</font> Manager</html>");

        btnDashboard.setBackground(new java.awt.Color(43, 26, 16));
        btnDashboard.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        btnDashboard.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnDashboard.setFocusPainted(false);
        btnDashboard.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnDashboard.setForeground(new java.awt.Color(251, 243, 234));
        btnDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnDashboard.setText("Dashboard");
        btnDashboard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDashboardActionPerformed(evt);
            }
        });

        btnProduk.setBackground(new java.awt.Color(43, 26, 16));
        btnProduk.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        btnProduk.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnProduk.setFocusPainted(false);
        btnProduk.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnProduk.setForeground(new java.awt.Color(251, 243, 234));
        btnProduk.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnProduk.setText("Produk");
        btnProduk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProdukActionPerformed(evt);
            }
        });

        btnPelanggan.setBackground(new java.awt.Color(43, 26, 16));
        btnPelanggan.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        btnPelanggan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPelanggan.setFocusPainted(false);
        btnPelanggan.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnPelanggan.setForeground(new java.awt.Color(251, 243, 234));
        btnPelanggan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnPelanggan.setText("Pelanggan");
        btnPelanggan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPelangganActionPerformed(evt);
            }
        });

        btnPesanan.setBackground(new java.awt.Color(185, 74, 16));
        btnPesanan.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        btnPesanan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPesanan.setFocusPainted(false);
        btnPesanan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnPesanan.setForeground(new java.awt.Color(255, 255, 255));
        btnPesanan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnPesanan.setText("Pesanan");

        btnLaporan.setBackground(new java.awt.Color(43, 26, 16));
        btnLaporan.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        btnLaporan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLaporan.setFocusPainted(false);
        btnLaporan.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnLaporan.setForeground(new java.awt.Color(251, 243, 234));
        btnLaporan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnLaporan.setText("Laporan");
        btnLaporan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLaporanActionPerformed(evt);
            }
        });

        btnKeluar.setBackground(new java.awt.Color(61, 42, 29));
        btnKeluar.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        btnKeluar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnKeluar.setFocusPainted(false);
        btnKeluar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnKeluar.setForeground(new java.awt.Color(251, 243, 234));
        btnKeluar.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnKeluar.setText("Keluar");
        btnKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKeluarActionPerformed(evt);
            }
        });

        pnlSidebar.setBackground(new java.awt.Color(43, 26, 16));
        pnlSidebar.setPreferredSize(new java.awt.Dimension(240, 680));
        javax.swing.GroupLayout pnlSidebarLayout = new javax.swing.GroupLayout(pnlSidebar);
        pnlSidebar.setLayout(pnlSidebarLayout);
        pnlSidebarLayout.setHorizontalGroup(
            pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlSidebarLayout.createSequentialGroup()
                                    .addGap(20, 20, 20)
                                    .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlSidebarLayout.createSequentialGroup()
                                    .addGap(20, 20, 20)
                                    .addComponent(btnDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlSidebarLayout.createSequentialGroup()
                                    .addGap(20, 20, 20)
                                    .addComponent(btnProduk, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlSidebarLayout.createSequentialGroup()
                                    .addGap(20, 20, 20)
                                    .addComponent(btnPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlSidebarLayout.createSequentialGroup()
                                    .addGap(20, 20, 20)
                                    .addComponent(btnPesanan, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlSidebarLayout.createSequentialGroup()
                                    .addGap(20, 20, 20)
                                    .addComponent(btnLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlSidebarLayout.createSequentialGroup()
                                    .addGap(20, 20, 20)
                                    .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(0, 240, Short.MAX_VALUE));
        pnlSidebarLayout.setVerticalGroup(
            pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlSidebarLayout.createSequentialGroup()
                                    .addGap(24, 24, 24)
                                    .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(26, 26, 26)
                                    .addComponent(btnDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(6, 6, 6)
                                    .addComponent(btnProduk, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(6, 6, 6)
                                    .addComponent(btnPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(6, 6, 6)
                                    .addComponent(btnPesanan, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(6, 6, 6)
                                    .addComponent(btnLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(0, 308, Short.MAX_VALUE)
                                    .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(24, 24, 24)));

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        lblJudul.setForeground(new java.awt.Color(43, 26, 16));
        lblJudul.setText("Pesanan");

        lblSub.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSub.setForeground(new java.awt.Color(107, 91, 78));
        lblSub.setText("Catat pesanan baru dan hitung total otomatis");

        pnlJudul.setBackground(new java.awt.Color(251, 243, 234));
        pnlJudul.setPreferredSize(new java.awt.Dimension(440, 58));
        javax.swing.GroupLayout pnlJudulLayout = new javax.swing.GroupLayout(pnlJudul);
        pnlJudul.setLayout(pnlJudulLayout);
        pnlJudulLayout.setHorizontalGroup(
            pnlJudulLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJudul)
                    .addComponent(lblSub)
                    .addGap(0, 440, Short.MAX_VALUE));
        pnlJudulLayout.setVerticalGroup(
            pnlJudulLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlJudulLayout.createSequentialGroup()
                                    .addComponent(lblJudul, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(3, 3, 3)
                                    .addComponent(lblSub, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(0, 0, Short.MAX_VALUE)));

        pnlHeader.setBackground(new java.awt.Color(251, 243, 234));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setLayout(new java.awt.BorderLayout());
        pnlHeader.add(pnlJudul, java.awt.BorderLayout.WEST);

        lblPelanggan.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        lblPelanggan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPelanggan.setForeground(new java.awt.Color(43, 26, 16));
        lblPelanggan.setText("Pelanggan");

        cmbPelanggan.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        pnlPelanggan.setBackground(new java.awt.Color(255, 255, 255));
        pnlPelanggan.setLayout(new java.awt.BorderLayout());
        pnlPelanggan.add(lblPelanggan, java.awt.BorderLayout.NORTH);
        pnlPelanggan.add(cmbPelanggan, java.awt.BorderLayout.CENTER);

        lblProduk.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        lblProduk.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblProduk.setForeground(new java.awt.Color(43, 26, 16));
        lblProduk.setText("Produk");

        cmbProduk.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        pnlProduk.setBackground(new java.awt.Color(255, 255, 255));
        pnlProduk.setLayout(new java.awt.BorderLayout());
        pnlProduk.add(lblProduk, java.awt.BorderLayout.NORTH);
        pnlProduk.add(cmbProduk, java.awt.BorderLayout.CENTER);

        pnlPilih.setBackground(new java.awt.Color(255, 255, 255));
        pnlPilih.setLayout(new java.awt.GridLayout(1, 2, 12, 0));
        pnlPilih.add(pnlPelanggan);
        pnlPilih.add(pnlProduk);

        lblJumlah.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        lblJumlah.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblJumlah.setForeground(new java.awt.Color(43, 26, 16));
        lblJumlah.setText("Jumlah");

        spnJumlah.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spnJumlah.setModel(new javax.swing.SpinnerNumberModel(1, 1, 999, 1));

        pnlJumlah.setBackground(new java.awt.Color(255, 255, 255));
        pnlJumlah.setLayout(new java.awt.BorderLayout());
        pnlJumlah.add(lblJumlah, java.awt.BorderLayout.NORTH);
        pnlJumlah.add(spnJumlah, java.awt.BorderLayout.CENTER);

        pnlJumlahWrap.setBackground(new java.awt.Color(255, 255, 255));
        pnlJumlahWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 0));
        pnlJumlahWrap.setPreferredSize(new java.awt.Dimension(88, 60));
        pnlJumlahWrap.setLayout(new java.awt.BorderLayout());
        pnlJumlahWrap.add(pnlJumlah, java.awt.BorderLayout.CENTER);

        btnTambah.setBackground(new java.awt.Color(185, 74, 16));
        btnTambah.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnTambah.setFocusPainted(false);
        btnTambah.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setPreferredSize(new java.awt.Dimension(100, 38));
        btnTambah.setText("Tambah");

        pnlTambahWrap.setBackground(new java.awt.Color(255, 255, 255));
        pnlTambahWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 0));
        pnlTambahWrap.setPreferredSize(new java.awt.Dimension(112, 60));
        pnlTambahWrap.setLayout(new java.awt.BorderLayout());
        pnlTambahWrap.add(btnTambah, java.awt.BorderLayout.SOUTH);

        pnlSisi.setBackground(new java.awt.Color(255, 255, 255));
        pnlSisi.setLayout(new java.awt.BorderLayout());
        pnlSisi.add(pnlJumlahWrap, java.awt.BorderLayout.CENTER);
        pnlSisi.add(pnlTambahWrap, java.awt.BorderLayout.EAST);

        crdInputIsi.setBackground(new java.awt.Color(255, 255, 255));
        crdInputIsi.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        crdInputIsi.setLayout(new java.awt.BorderLayout());
        crdInputIsi.add(pnlPilih, java.awt.BorderLayout.CENTER);
        crdInputIsi.add(pnlSisi, java.awt.BorderLayout.EAST);

        crdInput.setBackground(new java.awt.Color(229, 217, 204));
        crdInput.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        crdInput.setPreferredSize(new java.awt.Dimension(100, 94));
        crdInput.setLayout(new java.awt.BorderLayout());
        crdInput.add(crdInputIsi, java.awt.BorderLayout.CENTER);

        lblDaftarItem.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblDaftarItem.setForeground(new java.awt.Color(43, 26, 16));
        lblDaftarItem.setText("Daftar item");

        btnHapusItem.setBackground(new java.awt.Color(255, 255, 255));
        btnHapusItem.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(185, 74, 16), 1));
        btnHapusItem.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnHapusItem.setFocusPainted(false);
        btnHapusItem.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnHapusItem.setForeground(new java.awt.Color(185, 74, 16));
        btnHapusItem.setPreferredSize(new java.awt.Dimension(120, 34));
        btnHapusItem.setText("Hapus item");

        pnlHeadItem.setBackground(new java.awt.Color(255, 255, 255));
        pnlHeadItem.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 12, 0));
        pnlHeadItem.setLayout(new java.awt.BorderLayout());
        pnlHeadItem.add(lblDaftarItem, java.awt.BorderLayout.WEST);
        pnlHeadItem.add(btnHapusItem, java.awt.BorderLayout.EAST);

        tblItem.setFillsViewportHeight(true);
        tblItem.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tblItem.setForeground(new java.awt.Color(43, 26, 16));
        tblItem.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "PRODUK", "HARGA", "JML", "SUBTOTAL"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblItem.setRowHeight(40);
        tblItem.setSelectionBackground(new java.awt.Color(246, 231, 216));
        tblItem.setSelectionForeground(new java.awt.Color(43, 26, 16));
        tblItem.setShowGrid(false);
        tblItem.getTableHeader().setReorderingAllowed(false);

        scrItem.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrItem.setViewportView(tblItem);

        crdItemIsi.setBackground(new java.awt.Color(255, 255, 255));
        crdItemIsi.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        crdItemIsi.setLayout(new java.awt.BorderLayout());
        crdItemIsi.add(pnlHeadItem, java.awt.BorderLayout.NORTH);
        crdItemIsi.add(scrItem, java.awt.BorderLayout.CENTER);

        crdItem.setBackground(new java.awt.Color(229, 217, 204));
        crdItem.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        crdItem.setLayout(new java.awt.BorderLayout());
        crdItem.add(crdItemIsi, java.awt.BorderLayout.CENTER);

        pnlItemWrap.setBackground(new java.awt.Color(251, 243, 234));
        pnlItemWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        pnlItemWrap.setLayout(new java.awt.BorderLayout());
        pnlItemWrap.add(crdItem, java.awt.BorderLayout.CENTER);

        pnlKiri.setBackground(new java.awt.Color(251, 243, 234));
        pnlKiri.setLayout(new java.awt.BorderLayout());
        pnlKiri.add(crdInput, java.awt.BorderLayout.NORTH);
        pnlKiri.add(pnlItemWrap, java.awt.BorderLayout.CENTER);

        lblRingkasan.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblRingkasan.setForeground(new java.awt.Color(43, 26, 16));
        lblRingkasan.setText("Ringkasan");

        lblStatus.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblStatus.setForeground(new java.awt.Color(43, 26, 16));
        lblStatus.setText("Status");

        cmbStatus.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Baru", "Diproses", "Selesai" }));
        cmbStatus.setPreferredSize(new java.awt.Dimension(200, 38));

        lblMetode.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMetode.setForeground(new java.awt.Color(43, 26, 16));
        lblMetode.setText("Metode order");

        cmbMetode.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbMetode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Langsung", "WhatsApp", "Titip" }));
        cmbMetode.setPreferredSize(new java.awt.Dimension(200, 38));

        lblTotalCap.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTotalCap.setForeground(new java.awt.Color(107, 91, 78));
        lblTotalCap.setText("Total bayar");

        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblTotal.setForeground(new java.awt.Color(185, 74, 16));
        lblTotal.setText("Rp 0");

        btnSimpan.setBackground(new java.awt.Color(185, 74, 16));
        btnSimpan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSimpan.setFocusPainted(false);
        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setPreferredSize(new java.awt.Dimension(256, 44));
        btnSimpan.setText("Simpan Pesanan");

        btnBatal.setBackground(new java.awt.Color(255, 255, 255));
        btnBatal.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(185, 74, 16), 1));
        btnBatal.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBatal.setFocusPainted(false);
        btnBatal.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnBatal.setForeground(new java.awt.Color(185, 74, 16));
        btnBatal.setPreferredSize(new java.awt.Dimension(256, 44));
        btnBatal.setText("Batal");

        lblDicatat.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblDicatat.setForeground(new java.awt.Color(107, 91, 78));
        lblDicatat.setText("Dicatat oleh: -");

        pnlRingkasan.setBackground(new java.awt.Color(255, 255, 255));
        pnlRingkasan.setPreferredSize(new java.awt.Dimension(256, 400));
        javax.swing.GroupLayout pnlRingkasanLayout = new javax.swing.GroupLayout(pnlRingkasan);
        pnlRingkasan.setLayout(pnlRingkasanLayout);
        pnlRingkasanLayout.setHorizontalGroup(
            pnlRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblRingkasan)
                    .addComponent(lblStatus)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                    .addComponent(lblMetode)
                    .addComponent(cmbMetode, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                    .addComponent(lblTotalCap)
                    .addComponent(lblTotal)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.DEFAULT_SIZE, 256, Short.MAX_VALUE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.DEFAULT_SIZE, 256, Short.MAX_VALUE)
                    .addComponent(lblDicatat)
                    .addGap(0, 256, Short.MAX_VALUE));
        pnlRingkasanLayout.setVerticalGroup(
            pnlRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlRingkasanLayout.createSequentialGroup()
                                    .addComponent(lblRingkasan, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(16, 16, 16)
                                    .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(3, 3, 3)
                                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(12, 12, 12)
                                    .addComponent(lblMetode, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(3, 3, 3)
                                    .addComponent(cmbMetode, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(24, 24, 24)
                                    .addComponent(lblTotalCap, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(1, 1, 1)
                                    .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(14, 14, 14)
                                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(10, 10, 10)
                                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(12, 12, 12)
                                    .addComponent(lblDicatat, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(0, 0, Short.MAX_VALUE)));

        crdRingkasanIsi.setBackground(new java.awt.Color(255, 255, 255));
        crdRingkasanIsi.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 16, 20, 16));
        crdRingkasanIsi.setLayout(new java.awt.BorderLayout());
        crdRingkasanIsi.add(pnlRingkasan, java.awt.BorderLayout.CENTER);

        crdRingkasan.setBackground(new java.awt.Color(229, 217, 204));
        crdRingkasan.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        crdRingkasan.setPreferredSize(new java.awt.Dimension(290, 442));
        crdRingkasan.setLayout(new java.awt.BorderLayout());
        crdRingkasan.add(crdRingkasanIsi, java.awt.BorderLayout.CENTER);

        pnlRingkasanWrap.setBackground(new java.awt.Color(251, 243, 234));
        pnlRingkasanWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));
        pnlRingkasanWrap.setPreferredSize(new java.awt.Dimension(306, 100));
        pnlRingkasanWrap.setLayout(new java.awt.BorderLayout());
        pnlRingkasanWrap.add(crdRingkasan, java.awt.BorderLayout.NORTH);

        pnlBody.setBackground(new java.awt.Color(251, 243, 234));
        pnlBody.setLayout(new java.awt.BorderLayout());
        pnlBody.add(pnlKiri, java.awt.BorderLayout.CENTER);
        pnlBody.add(pnlRingkasanWrap, java.awt.BorderLayout.EAST);

        pnlKonten.setBackground(new java.awt.Color(251, 243, 234));
        pnlKonten.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 28, 28, 28));
        pnlKonten.setPreferredSize(new java.awt.Dimension(860, 680));
        pnlKonten.setLayout(new java.awt.BorderLayout());
        pnlKonten.add(pnlHeader, java.awt.BorderLayout.NORTH);
        pnlKonten.add(pnlBody, java.awt.BorderLayout.CENTER);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Yummy Risol Manager - Pesanan");
        getContentPane().add(pnlSidebar, java.awt.BorderLayout.WEST);
        getContentPane().add(pnlKonten, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDashboardActionPerformed
        new DashboardFrame().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnDashboardActionPerformed

    private void btnProdukActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProdukActionPerformed
        new ProdukFrame().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnProdukActionPerformed

    private void btnPelangganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPelangganActionPerformed
        new PelangganFrame().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnPelangganActionPerformed

    private void btnLaporanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLaporanActionPerformed
        new LaporanFrame().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnLaporanActionPerformed

    private void btnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKeluarActionPerformed
        Sesi.keluar();
        new LoginFrame().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnKeluarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnDashboard;
    private javax.swing.JButton btnHapusItem;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnLaporan;
    private javax.swing.JButton btnPelanggan;
    private javax.swing.JButton btnPesanan;
    private javax.swing.JButton btnProduk;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnTambah;
    private javax.swing.JComboBox<String> cmbMetode;
    private javax.swing.JComboBox<com.mycompany.yummyrisolproject.model.Pelanggan> cmbPelanggan;
    private javax.swing.JComboBox<com.mycompany.yummyrisolproject.model.Produk> cmbProduk;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JPanel crdInput;
    private javax.swing.JPanel crdInputIsi;
    private javax.swing.JPanel crdItem;
    private javax.swing.JPanel crdItemIsi;
    private javax.swing.JPanel crdRingkasan;
    private javax.swing.JPanel crdRingkasanIsi;
    private javax.swing.JLabel lblDaftarItem;
    private javax.swing.JLabel lblDicatat;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblJumlah;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblMetode;
    private javax.swing.JLabel lblPelanggan;
    private javax.swing.JLabel lblProduk;
    private javax.swing.JLabel lblRingkasan;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalCap;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlHeadItem;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlItemWrap;
    private javax.swing.JPanel pnlJudul;
    private javax.swing.JPanel pnlJumlah;
    private javax.swing.JPanel pnlJumlahWrap;
    private javax.swing.JPanel pnlKiri;
    private javax.swing.JPanel pnlKonten;
    private javax.swing.JPanel pnlPelanggan;
    private javax.swing.JPanel pnlPilih;
    private javax.swing.JPanel pnlProduk;
    private javax.swing.JPanel pnlRingkasan;
    private javax.swing.JPanel pnlRingkasanWrap;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlSisi;
    private javax.swing.JPanel pnlTambahWrap;
    private javax.swing.JScrollPane scrItem;
    private javax.swing.JSpinner spnJumlah;
    private javax.swing.JTable tblItem;
    // End of variables declaration//GEN-END:variables
}
