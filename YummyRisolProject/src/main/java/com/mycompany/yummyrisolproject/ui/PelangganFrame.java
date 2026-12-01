package com.mycompany.yummyrisolproject.ui;

import com.mycompany.yummyrisolproject.db.PelangganRepository;
import com.mycompany.yummyrisolproject.model.Pelanggan;
import com.mycompany.yummyrisolproject.model.Sesi;
import com.mycompany.yummyrisolproject.util.UiUtil;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Farah
 */
public class PelangganFrame extends javax.swing.JFrame {

    /**
     * Creates new form PelangganFrame
     */
    public PelangganFrame() {
        initComponents();
        btnProduk.setEnabled(Sesi.isAdmin());
        btnLaporan.setEnabled(Sesi.isAdmin());
        pasangAksi();
        muatTabel();
    }

    // ===================== LOGIKA PELANGGAN (CRUD ke database) =====================

    private final List<Pelanggan> daftar = new ArrayList<>();

    private void pasangAksi() {
        btnTambah.addActionListener(e -> kosongkanForm());
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        UiUtil.saatBerubah(txtCari, this::muatTabel);
        tblPelanggan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBaris();
            }
        });
    }

    private void muatTabel() {
        try {
            List<Pelanggan> hasil = PelangganRepository.ambilSemua(txtCari.getText().trim());
            daftar.clear();
            daftar.addAll(hasil);
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
            return;
        }
        DefaultTableModel m = (DefaultTableModel) tblPelanggan.getModel();
        m.setRowCount(0);
        for (Pelanggan p : daftar) {
            m.addRow(new Object[]{p.getIdPelanggan(), p.getNama(), p.getNoHp(), p.getAlamat()});
        }
    }

    private Pelanggan pelangganTerpilih() {
        int baris = tblPelanggan.getSelectedRow();
        return baris < 0 ? null : daftar.get(tblPelanggan.convertRowIndexToModel(baris));
    }

    private void isiFormDariBaris() {
        Pelanggan p = pelangganTerpilih();
        if (p == null) {
            return;
        }
        txtNama.setText(p.getNama());
        txtNoHp.setText(p.getNoHp() == null ? "" : p.getNoHp());
        txtAlamat.setText(p.getAlamat() == null ? "" : p.getAlamat());
    }

    private void kosongkanForm() {
        tblPelanggan.clearSelection();
        txtNama.setText("");
        txtNoHp.setText("");
        txtAlamat.setText("");
        txtNama.requestFocusInWindow();
    }

    /** Membaca form menjadi Pelanggan (id 0 = baru). Mengembalikan null kalau nama masih kosong. */
    private Pelanggan bacaForm(int id) {
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            UiUtil.peringatan(this, "Nama pelanggan wajib diisi.");
            return null;
        }
        return new Pelanggan(id, nama, txtNoHp.getText().trim(), txtAlamat.getText().trim());
    }

    /** Simpan = tambah pelanggan baru dari isi form. */
    private void simpan() {
        Pelanggan p = bacaForm(0);
        if (p == null) {
            return;
        }
        try {
            PelangganRepository.tambah(p);
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
            return;
        }
        muatTabel();
        kosongkanForm();
        UiUtil.info(this, "Pelanggan \"" + p.getNama() + "\" berhasil disimpan.");
    }

    /** Ubah = perbarui pelanggan yang sedang dipilih di tabel. */
    private void ubah() {
        Pelanggan lama = pelangganTerpilih();
        if (lama == null) {
            UiUtil.peringatan(this, "Pilih pelanggan di tabel dulu.");
            return;
        }
        Pelanggan baru = bacaForm(lama.getIdPelanggan());
        if (baru == null) {
            return;
        }
        try {
            PelangganRepository.ubah(baru);
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
            return;
        }
        muatTabel();
        UiUtil.info(this, "Data pelanggan berhasil diubah.");
    }

    private void hapus() {
        Pelanggan p = pelangganTerpilih();
        if (p == null) {
            UiUtil.peringatan(this, "Pilih pelanggan di tabel dulu.");
            return;
        }
        if (!UiUtil.konfirmasi(this, "Hapus pelanggan \"" + p.getNama() + "\"?")) {
            return;
        }
        try {
            PelangganRepository.hapus(p.getIdPelanggan());
        } catch (SQLIntegrityConstraintViolationException e) {
            UiUtil.peringatan(this, "Pelanggan ini sudah pernah punya pesanan, jadi tidak bisa dihapus.");
            return;
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
            return;
        }
        muatTabel();
        kosongkanForm();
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
        pnlAksi = new javax.swing.JPanel();
        txtCari = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        pnlBody = new javax.swing.JPanel();
        pnlTabelWrap = new javax.swing.JPanel();
        crdTabel = new javax.swing.JPanel();
        crdTabelIsi = new javax.swing.JPanel();
        scrPelanggan = new javax.swing.JScrollPane();
        tblPelanggan = new javax.swing.JTable();
        pnlFormWrap = new javax.swing.JPanel();
        crdForm = new javax.swing.JPanel();
        crdFormIsi = new javax.swing.JPanel();
        pnlFormIsi = new javax.swing.JPanel();
        lblFormPelanggan = new javax.swing.JLabel();
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        lblNoHp = new javax.swing.JLabel();
        txtNoHp = new javax.swing.JTextField();
        lblAlamat = new javax.swing.JLabel();
        txtAlamat = new javax.swing.JTextField();
        pnlTombol = new javax.swing.JPanel();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();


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

        btnPelanggan.setBackground(new java.awt.Color(185, 74, 16));
        btnPelanggan.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        btnPelanggan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPelanggan.setFocusPainted(false);
        btnPelanggan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnPelanggan.setForeground(new java.awt.Color(255, 255, 255));
        btnPelanggan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnPelanggan.setText("Pelanggan");

        btnPesanan.setBackground(new java.awt.Color(43, 26, 16));
        btnPesanan.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        btnPesanan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPesanan.setFocusPainted(false);
        btnPesanan.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnPesanan.setForeground(new java.awt.Color(251, 243, 234));
        btnPesanan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnPesanan.setText("Pesanan");
        btnPesanan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPesananActionPerformed(evt);
            }
        });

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
        lblJudul.setText("Pelanggan");

        lblSub.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSub.setForeground(new java.awt.Color(107, 91, 78));
        lblSub.setText("Data pelanggan Yummy Risol");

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

        txtCari.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtCari.setPreferredSize(new java.awt.Dimension(200, 38));

        btnTambah.setBackground(new java.awt.Color(185, 74, 16));
        btnTambah.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnTambah.setFocusPainted(false);
        btnTambah.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("+ Tambah");

        pnlAksi.setBackground(new java.awt.Color(251, 243, 234));
        pnlAksi.setPreferredSize(new java.awt.Dimension(320, 38));
        javax.swing.GroupLayout pnlAksiLayout = new javax.swing.GroupLayout(pnlAksi);
        pnlAksi.setLayout(pnlAksiLayout);
        pnlAksiLayout.setHorizontalGroup(
            pnlAksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlAksiLayout.createSequentialGroup()
                                    .addGap(210, 210, 210)
                                    .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(0, 320, Short.MAX_VALUE));
        pnlAksiLayout.setVerticalGroup(
            pnlAksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlAksiLayout.createSequentialGroup()
                                    .addGroup(pnlAksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                            .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                            .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(0, 0, Short.MAX_VALUE)));

        pnlHeader.setBackground(new java.awt.Color(251, 243, 234));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setLayout(new java.awt.BorderLayout());
        pnlHeader.add(pnlJudul, java.awt.BorderLayout.WEST);
        pnlHeader.add(pnlAksi, java.awt.BorderLayout.EAST);

        tblPelanggan.setFillsViewportHeight(true);
        tblPelanggan.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tblPelanggan.setForeground(new java.awt.Color(43, 26, 16));
        tblPelanggan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "NAMA", "NO. HP", "ALAMAT"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPelanggan.setRowHeight(40);
        tblPelanggan.setSelectionBackground(new java.awt.Color(246, 231, 216));
        tblPelanggan.setSelectionForeground(new java.awt.Color(43, 26, 16));
        tblPelanggan.setShowGrid(false);
        tblPelanggan.getTableHeader().setReorderingAllowed(false);

        scrPelanggan.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrPelanggan.setViewportView(tblPelanggan);

        crdTabelIsi.setBackground(new java.awt.Color(255, 255, 255));
        crdTabelIsi.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        crdTabelIsi.setLayout(new java.awt.BorderLayout());
        crdTabelIsi.add(scrPelanggan, java.awt.BorderLayout.CENTER);

        crdTabel.setBackground(new java.awt.Color(229, 217, 204));
        crdTabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        crdTabel.setLayout(new java.awt.BorderLayout());
        crdTabel.add(crdTabelIsi, java.awt.BorderLayout.CENTER);

        pnlTabelWrap.setBackground(new java.awt.Color(251, 243, 234));
        pnlTabelWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 16));
        pnlTabelWrap.setLayout(new java.awt.BorderLayout());
        pnlTabelWrap.add(crdTabel, java.awt.BorderLayout.CENTER);

        lblFormPelanggan.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblFormPelanggan.setForeground(new java.awt.Color(43, 26, 16));
        lblFormPelanggan.setText("Form Pelanggan");

        lblNama.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNama.setForeground(new java.awt.Color(43, 26, 16));
        lblNama.setText("Nama");

        txtNama.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNama.setPreferredSize(new java.awt.Dimension(200, 38));

        lblNoHp.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNoHp.setForeground(new java.awt.Color(43, 26, 16));
        lblNoHp.setText("No. HP");

        txtNoHp.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNoHp.setPreferredSize(new java.awt.Dimension(200, 38));

        lblAlamat.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblAlamat.setForeground(new java.awt.Color(43, 26, 16));
        lblAlamat.setText("Alamat");

        txtAlamat.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtAlamat.setPreferredSize(new java.awt.Dimension(200, 38));

        btnSimpan.setBackground(new java.awt.Color(185, 74, 16));
        btnSimpan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSimpan.setFocusPainted(false);
        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan");

        btnUbah.setBackground(new java.awt.Color(255, 255, 255));
        btnUbah.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(185, 74, 16), 1));
        btnUbah.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnUbah.setFocusPainted(false);
        btnUbah.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnUbah.setForeground(new java.awt.Color(185, 74, 16));
        btnUbah.setText("Ubah");

        btnHapus.setBackground(new java.awt.Color(255, 255, 255));
        btnHapus.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(185, 74, 16), 1));
        btnHapus.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnHapus.setFocusPainted(false);
        btnHapus.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnHapus.setForeground(new java.awt.Color(185, 74, 16));
        btnHapus.setText("Hapus");

        pnlTombol.setBackground(new java.awt.Color(255, 255, 255));
        pnlTombol.setPreferredSize(new java.awt.Dimension(286, 38));
        pnlTombol.setLayout(new java.awt.GridLayout(1, 3, 8, 0));
        pnlTombol.add(btnSimpan);
        pnlTombol.add(btnUbah);
        pnlTombol.add(btnHapus);

        pnlFormIsi.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormIsi.setPreferredSize(new java.awt.Dimension(286, 300));
        javax.swing.GroupLayout pnlFormIsiLayout = new javax.swing.GroupLayout(pnlFormIsi);
        pnlFormIsi.setLayout(pnlFormIsiLayout);
        pnlFormIsiLayout.setHorizontalGroup(
            pnlFormIsiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblFormPelanggan)
                    .addComponent(lblNama)
                    .addComponent(txtNama, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                    .addComponent(lblNoHp)
                    .addComponent(txtNoHp, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                    .addComponent(lblAlamat)
                    .addComponent(txtAlamat, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                    .addComponent(pnlTombol, javax.swing.GroupLayout.DEFAULT_SIZE, 286, Short.MAX_VALUE)
                    .addGap(0, 286, Short.MAX_VALUE));
        pnlFormIsiLayout.setVerticalGroup(
            pnlFormIsiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormIsiLayout.createSequentialGroup()
                                    .addComponent(lblFormPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(16, 16, 16)
                                    .addComponent(lblNama, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(3, 3, 3)
                                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(12, 12, 12)
                                    .addComponent(lblNoHp, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(3, 3, 3)
                                    .addComponent(txtNoHp, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(12, 12, 12)
                                    .addComponent(lblAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(3, 3, 3)
                                    .addComponent(txtAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(pnlTombol, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(0, 0, Short.MAX_VALUE)));

        crdFormIsi.setBackground(new java.awt.Color(255, 255, 255));
        crdFormIsi.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 16, 20, 16));
        crdFormIsi.setLayout(new java.awt.BorderLayout());
        crdFormIsi.add(pnlFormIsi, java.awt.BorderLayout.CENTER);

        crdForm.setBackground(new java.awt.Color(229, 217, 204));
        crdForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        crdForm.setPreferredSize(new java.awt.Dimension(320, 342));
        crdForm.setLayout(new java.awt.BorderLayout());
        crdForm.add(crdFormIsi, java.awt.BorderLayout.CENTER);

        pnlFormWrap.setBackground(new java.awt.Color(251, 243, 234));
        pnlFormWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));
        pnlFormWrap.setPreferredSize(new java.awt.Dimension(336, 100));
        pnlFormWrap.setLayout(new java.awt.BorderLayout());
        pnlFormWrap.add(crdForm, java.awt.BorderLayout.NORTH);

        pnlBody.setBackground(new java.awt.Color(251, 243, 234));
        pnlBody.setLayout(new java.awt.BorderLayout());
        pnlBody.add(pnlTabelWrap, java.awt.BorderLayout.CENTER);
        pnlBody.add(pnlFormWrap, java.awt.BorderLayout.EAST);

        pnlKonten.setBackground(new java.awt.Color(251, 243, 234));
        pnlKonten.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 28, 28, 28));
        pnlKonten.setPreferredSize(new java.awt.Dimension(860, 680));
        pnlKonten.setLayout(new java.awt.BorderLayout());
        pnlKonten.add(pnlHeader, java.awt.BorderLayout.NORTH);
        pnlKonten.add(pnlBody, java.awt.BorderLayout.CENTER);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Yummy Risol Manager - Pelanggan");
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

    private void btnPesananActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPesananActionPerformed
        new PesananFrame().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnPesananActionPerformed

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
    private javax.swing.JButton btnDashboard;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnLaporan;
    private javax.swing.JButton btnPelanggan;
    private javax.swing.JButton btnPesanan;
    private javax.swing.JButton btnProduk;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnUbah;
    private javax.swing.JPanel crdForm;
    private javax.swing.JPanel crdFormIsi;
    private javax.swing.JPanel crdTabel;
    private javax.swing.JPanel crdTabelIsi;
    private javax.swing.JLabel lblAlamat;
    private javax.swing.JLabel lblFormPelanggan;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblNoHp;
    private javax.swing.JLabel lblSub;
    private javax.swing.JPanel pnlAksi;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlFormIsi;
    private javax.swing.JPanel pnlFormWrap;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlJudul;
    private javax.swing.JPanel pnlKonten;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlTabelWrap;
    private javax.swing.JPanel pnlTombol;
    private javax.swing.JScrollPane scrPelanggan;
    private javax.swing.JTable tblPelanggan;
    private javax.swing.JTextField txtAlamat;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtNoHp;
    // End of variables declaration//GEN-END:variables
}
