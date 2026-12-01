package com.mycompany.yummyrisolproject.ui;

import com.mycompany.yummyrisolproject.db.ProdukRepository;
import com.mycompany.yummyrisolproject.model.Produk;
import com.mycompany.yummyrisolproject.model.ProdukFactory;
import com.mycompany.yummyrisolproject.model.Sesi;
import com.mycompany.yummyrisolproject.util.Format;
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
public class ProdukFrame extends javax.swing.JFrame {

    /**
     * Creates new form ProdukFrame
     */
    public ProdukFrame() {
        initComponents();
        btnProduk.setEnabled(Sesi.isAdmin());
        btnLaporan.setEnabled(Sesi.isAdmin());
        pasangAksi();
        muatTabel();
    }

    // ===================== LOGIKA PRODUK (CRUD ke database) =====================

    private final List<Produk> daftar = new ArrayList<>();

    private void pasangAksi() {
        btnTambah.addActionListener(e -> kosongkanForm());
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        UiUtil.saatBerubah(txtCari, this::muatTabel);
        tblProduk.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBaris();
            }
        });
    }

    private void muatTabel() {
        try {
            List<Produk> hasil = ProdukRepository.ambilSemua(txtCari.getText().trim());
            daftar.clear();
            daftar.addAll(hasil);
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
            return;
        }
        DefaultTableModel m = (DefaultTableModel) tblProduk.getModel();
        m.setRowCount(0);
        for (Produk p : daftar) {
            m.addRow(new Object[]{p.getIdProduk(), p.getNama(), Format.judul(p.getJenis()), p.getRasa(),
                Format.judul(p.getTipe()), p.getIsi(), Format.rupiah(p.getHarga()), p.getStok()});
        }
    }

    private Produk produkTerpilih() {
        int baris = tblProduk.getSelectedRow();
        return baris < 0 ? null : daftar.get(tblProduk.convertRowIndexToModel(baris));
    }

    private void isiFormDariBaris() {
        Produk p = produkTerpilih();
        if (p == null) {
            return;
        }
        txtNama.setText(p.getNama());
        cmbJenis.setSelectedItem(Format.judul(p.getJenis()));
        txtRasa.setText(p.getRasa());
        cmbTipe.setSelectedItem(Format.judul(p.getTipe()));
        spnIsi.setValue(p.getIsi());
        txtHarga.setText(String.valueOf(Math.round(p.getHarga())));
        spnStok.setValue(p.getStok());
        spnStokMin.setValue(p.getStokMinimum());
    }

    private void kosongkanForm() {
        tblProduk.clearSelection();
        txtNama.setText("");
        cmbJenis.setSelectedIndex(0);
        txtRasa.setText("");
        cmbTipe.setSelectedIndex(0);
        spnIsi.setValue(1);
        txtHarga.setText("");
        spnStok.setValue(0);
        spnStokMin.setValue(5);
        txtNama.requestFocusInWindow();
    }

    /** Membaca isi form menjadi objek Produk (id 0 = produk baru). Mengembalikan null kalau isian belum valid. */
    private Produk bacaForm(int id) {
        String nama = txtNama.getText().trim();
        String rasa = txtRasa.getText().trim();
        if (nama.isEmpty() || rasa.isEmpty()) {
            UiUtil.peringatan(this, "Nama dan rasa wajib diisi.");
            return null;
        }
        double harga;
        try {
            harga = UiUtil.bacaUang(txtHarga.getText());
        } catch (NumberFormatException e) {
            UiUtil.peringatan(this, "Harga harus berupa angka, misalnya 3500.");
            return null;
        }
        try {
            return ProdukFactory.buat(id, nama, cmbJenis.getSelectedItem().toString().toUpperCase(), rasa,
                    cmbTipe.getSelectedItem().toString().toUpperCase(), (Integer) spnIsi.getValue(), harga,
                    (Integer) spnStok.getValue(), (Integer) spnStokMin.getValue());
        } catch (IllegalArgumentException e) {
            UiUtil.peringatan(this, e.getMessage());
            return null;
        }
    }

    /** Simpan = tambah produk baru dari isi form. */
    private void simpan() {
        Produk p = bacaForm(0);
        if (p == null) {
            return;
        }
        try {
            if (ProdukRepository.sudahAda(p.getNama(), p.getTipe(), 0)) {
                UiUtil.peringatan(this, "Produk \"" + p.getNama() + "\" sudah ada.");
                return;
            }
            ProdukRepository.tambah(p);
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
            return;
        }
        muatTabel();
        kosongkanForm();
        UiUtil.info(this, "Produk \"" + p.getNama() + "\" berhasil disimpan.");
    }

    /** Ubah = perbarui produk yang sedang dipilih di tabel. */
    private void ubah() {
        Produk lama = produkTerpilih();
        if (lama == null) {
            UiUtil.peringatan(this, "Pilih produk di tabel dulu.");
            return;
        }
        Produk baru = bacaForm(lama.getIdProduk());
        if (baru == null) {
            return;
        }
        try {
            if (ProdukRepository.sudahAda(baru.getNama(), baru.getTipe(), lama.getIdProduk())) {
                UiUtil.peringatan(this, "Produk \"" + baru.getNama() + "\" sudah ada.");
                return;
            }
            ProdukRepository.ubah(baru);
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
            return;
        }
        muatTabel();
        UiUtil.info(this, "Produk berhasil diubah.");
    }

    private void hapus() {
        Produk p = produkTerpilih();
        if (p == null) {
            UiUtil.peringatan(this, "Pilih produk di tabel dulu.");
            return;
        }
        if (!UiUtil.konfirmasi(this, "Hapus produk \"" + p.getNama() + "\"?")) {
            return;
        }
        try {
            ProdukRepository.hapus(p.getIdProduk());
        } catch (SQLIntegrityConstraintViolationException e) {
            UiUtil.peringatan(this, "Produk ini sudah pernah dipakai di pesanan, jadi tidak bisa dihapus.");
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
        scrProduk = new javax.swing.JScrollPane();
        tblProduk = new javax.swing.JTable();
        crdForm = new javax.swing.JPanel();
        crdFormIsi = new javax.swing.JPanel();
        pnlFormHead = new javax.swing.JPanel();
        lblFormProduk = new javax.swing.JLabel();
        pnlTombolForm = new javax.swing.JPanel();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        pnlIsian = new javax.swing.JPanel();
        pnlNama = new javax.swing.JPanel();
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        pnlJenis = new javax.swing.JPanel();
        lblJenis = new javax.swing.JLabel();
        cmbJenis = new javax.swing.JComboBox<>();
        pnlRasa = new javax.swing.JPanel();
        lblRasa = new javax.swing.JLabel();
        txtRasa = new javax.swing.JTextField();
        pnlTipe = new javax.swing.JPanel();
        lblTipe = new javax.swing.JLabel();
        cmbTipe = new javax.swing.JComboBox<>();
        pnlIsi = new javax.swing.JPanel();
        lblIsi = new javax.swing.JLabel();
        spnIsi = new javax.swing.JSpinner();
        pnlHarga = new javax.swing.JPanel();
        lblHarga = new javax.swing.JLabel();
        txtHarga = new javax.swing.JTextField();
        pnlStok = new javax.swing.JPanel();
        lblStok = new javax.swing.JLabel();
        spnStok = new javax.swing.JSpinner();
        pnlStokMin = new javax.swing.JPanel();
        lblStokMin = new javax.swing.JLabel();
        spnStokMin = new javax.swing.JSpinner();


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

        btnProduk.setBackground(new java.awt.Color(185, 74, 16));
        btnProduk.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        btnProduk.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnProduk.setFocusPainted(false);
        btnProduk.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnProduk.setForeground(new java.awt.Color(255, 255, 255));
        btnProduk.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnProduk.setText("Produk");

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
        lblJudul.setText("Produk");

        lblSub.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSub.setForeground(new java.awt.Color(107, 91, 78));
        lblSub.setText("Tambah, ubah, hapus, dan cari produk");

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

        tblProduk.setFillsViewportHeight(true);
        tblProduk.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tblProduk.setForeground(new java.awt.Color(43, 26, 16));
        tblProduk.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "NAMA", "JENIS", "RASA", "TIPE", "ISI", "HARGA", "STOK"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblProduk.setRowHeight(40);
        tblProduk.setSelectionBackground(new java.awt.Color(246, 231, 216));
        tblProduk.setSelectionForeground(new java.awt.Color(43, 26, 16));
        tblProduk.setShowGrid(false);
        tblProduk.getTableHeader().setReorderingAllowed(false);

        scrProduk.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrProduk.setViewportView(tblProduk);

        crdTabelIsi.setBackground(new java.awt.Color(255, 255, 255));
        crdTabelIsi.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        crdTabelIsi.setLayout(new java.awt.BorderLayout());
        crdTabelIsi.add(scrProduk, java.awt.BorderLayout.CENTER);

        crdTabel.setBackground(new java.awt.Color(229, 217, 204));
        crdTabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        crdTabel.setLayout(new java.awt.BorderLayout());
        crdTabel.add(crdTabelIsi, java.awt.BorderLayout.CENTER);

        pnlTabelWrap.setBackground(new java.awt.Color(251, 243, 234));
        pnlTabelWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlTabelWrap.setLayout(new java.awt.BorderLayout());
        pnlTabelWrap.add(crdTabel, java.awt.BorderLayout.CENTER);

        lblFormProduk.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblFormProduk.setForeground(new java.awt.Color(43, 26, 16));
        lblFormProduk.setText("Form Produk");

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

        pnlTombolForm.setBackground(new java.awt.Color(255, 255, 255));
        pnlTombolForm.setPreferredSize(new java.awt.Dimension(274, 36));
        pnlTombolForm.setLayout(new java.awt.GridLayout(1, 3, 8, 0));
        pnlTombolForm.add(btnSimpan);
        pnlTombolForm.add(btnUbah);
        pnlTombolForm.add(btnHapus);

        pnlFormHead.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormHead.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 12, 0));
        pnlFormHead.setLayout(new java.awt.BorderLayout());
        pnlFormHead.add(lblFormProduk, java.awt.BorderLayout.WEST);
        pnlFormHead.add(pnlTombolForm, java.awt.BorderLayout.EAST);

        lblNama.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        lblNama.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNama.setForeground(new java.awt.Color(43, 26, 16));
        lblNama.setText("Nama produk");

        txtNama.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        pnlNama.setBackground(new java.awt.Color(255, 255, 255));
        pnlNama.setLayout(new java.awt.BorderLayout());
        pnlNama.add(lblNama, java.awt.BorderLayout.NORTH);
        pnlNama.add(txtNama, java.awt.BorderLayout.CENTER);

        lblJenis.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        lblJenis.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblJenis.setForeground(new java.awt.Color(43, 26, 16));
        lblJenis.setText("Jenis");

        cmbJenis.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbJenis.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Manis", "Asin" }));

        pnlJenis.setBackground(new java.awt.Color(255, 255, 255));
        pnlJenis.setLayout(new java.awt.BorderLayout());
        pnlJenis.add(lblJenis, java.awt.BorderLayout.NORTH);
        pnlJenis.add(cmbJenis, java.awt.BorderLayout.CENTER);

        lblRasa.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        lblRasa.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblRasa.setForeground(new java.awt.Color(43, 26, 16));
        lblRasa.setText("Rasa");

        txtRasa.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        pnlRasa.setBackground(new java.awt.Color(255, 255, 255));
        pnlRasa.setLayout(new java.awt.BorderLayout());
        pnlRasa.add(lblRasa, java.awt.BorderLayout.NORTH);
        pnlRasa.add(txtRasa, java.awt.BorderLayout.CENTER);

        lblTipe.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        lblTipe.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTipe.setForeground(new java.awt.Color(43, 26, 16));
        lblTipe.setText("Tipe");

        cmbTipe.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbTipe.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Satuan", "Paket" }));

        pnlTipe.setBackground(new java.awt.Color(255, 255, 255));
        pnlTipe.setLayout(new java.awt.BorderLayout());
        pnlTipe.add(lblTipe, java.awt.BorderLayout.NORTH);
        pnlTipe.add(cmbTipe, java.awt.BorderLayout.CENTER);

        lblIsi.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        lblIsi.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblIsi.setForeground(new java.awt.Color(43, 26, 16));
        lblIsi.setText("Isi (pcs)");

        spnIsi.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spnIsi.setModel(new javax.swing.SpinnerNumberModel(1, 1, 999, 1));

        pnlIsi.setBackground(new java.awt.Color(255, 255, 255));
        pnlIsi.setLayout(new java.awt.BorderLayout());
        pnlIsi.add(lblIsi, java.awt.BorderLayout.NORTH);
        pnlIsi.add(spnIsi, java.awt.BorderLayout.CENTER);

        lblHarga.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        lblHarga.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblHarga.setForeground(new java.awt.Color(43, 26, 16));
        lblHarga.setText("Harga (Rp)");

        txtHarga.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        pnlHarga.setBackground(new java.awt.Color(255, 255, 255));
        pnlHarga.setLayout(new java.awt.BorderLayout());
        pnlHarga.add(lblHarga, java.awt.BorderLayout.NORTH);
        pnlHarga.add(txtHarga, java.awt.BorderLayout.CENTER);

        lblStok.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        lblStok.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblStok.setForeground(new java.awt.Color(43, 26, 16));
        lblStok.setText("Stok");

        spnStok.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spnStok.setModel(new javax.swing.SpinnerNumberModel(0, 0, 9999, 1));

        pnlStok.setBackground(new java.awt.Color(255, 255, 255));
        pnlStok.setLayout(new java.awt.BorderLayout());
        pnlStok.add(lblStok, java.awt.BorderLayout.NORTH);
        pnlStok.add(spnStok, java.awt.BorderLayout.CENTER);

        lblStokMin.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        lblStokMin.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblStokMin.setForeground(new java.awt.Color(43, 26, 16));
        lblStokMin.setText("Stok minimum");

        spnStokMin.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spnStokMin.setModel(new javax.swing.SpinnerNumberModel(5, 0, 9999, 1));

        pnlStokMin.setBackground(new java.awt.Color(255, 255, 255));
        pnlStokMin.setLayout(new java.awt.BorderLayout());
        pnlStokMin.add(lblStokMin, java.awt.BorderLayout.NORTH);
        pnlStokMin.add(spnStokMin, java.awt.BorderLayout.CENTER);

        pnlIsian.setBackground(new java.awt.Color(255, 255, 255));
        pnlIsian.setLayout(new java.awt.GridLayout(2, 4, 16, 12));
        pnlIsian.add(pnlNama);
        pnlIsian.add(pnlJenis);
        pnlIsian.add(pnlRasa);
        pnlIsian.add(pnlTipe);
        pnlIsian.add(pnlIsi);
        pnlIsian.add(pnlHarga);
        pnlIsian.add(pnlStok);
        pnlIsian.add(pnlStokMin);

        crdFormIsi.setBackground(new java.awt.Color(255, 255, 255));
        crdFormIsi.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        crdFormIsi.setLayout(new java.awt.BorderLayout());
        crdFormIsi.add(pnlFormHead, java.awt.BorderLayout.NORTH);
        crdFormIsi.add(pnlIsian, java.awt.BorderLayout.CENTER);

        crdForm.setBackground(new java.awt.Color(229, 217, 204));
        crdForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        crdForm.setPreferredSize(new java.awt.Dimension(100, 214));
        crdForm.setLayout(new java.awt.BorderLayout());
        crdForm.add(crdFormIsi, java.awt.BorderLayout.CENTER);

        pnlBody.setBackground(new java.awt.Color(251, 243, 234));
        pnlBody.setLayout(new java.awt.BorderLayout());
        pnlBody.add(pnlTabelWrap, java.awt.BorderLayout.CENTER);
        pnlBody.add(crdForm, java.awt.BorderLayout.SOUTH);

        pnlKonten.setBackground(new java.awt.Color(251, 243, 234));
        pnlKonten.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 28, 28, 28));
        pnlKonten.setPreferredSize(new java.awt.Dimension(860, 680));
        pnlKonten.setLayout(new java.awt.BorderLayout());
        pnlKonten.add(pnlHeader, java.awt.BorderLayout.NORTH);
        pnlKonten.add(pnlBody, java.awt.BorderLayout.CENTER);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Yummy Risol Manager - Produk");
        getContentPane().add(pnlSidebar, java.awt.BorderLayout.WEST);
        getContentPane().add(pnlKonten, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDashboardActionPerformed
        new DashboardFrame().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnDashboardActionPerformed

    private void btnPelangganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPelangganActionPerformed
        new PelangganFrame().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnPelangganActionPerformed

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
    private javax.swing.JComboBox<String> cmbJenis;
    private javax.swing.JComboBox<String> cmbTipe;
    private javax.swing.JPanel crdForm;
    private javax.swing.JPanel crdFormIsi;
    private javax.swing.JPanel crdTabel;
    private javax.swing.JPanel crdTabelIsi;
    private javax.swing.JLabel lblFormProduk;
    private javax.swing.JLabel lblHarga;
    private javax.swing.JLabel lblIsi;
    private javax.swing.JLabel lblJenis;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblRasa;
    private javax.swing.JLabel lblStok;
    private javax.swing.JLabel lblStokMin;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTipe;
    private javax.swing.JPanel pnlAksi;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlFormHead;
    private javax.swing.JPanel pnlHarga;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlIsi;
    private javax.swing.JPanel pnlIsian;
    private javax.swing.JPanel pnlJenis;
    private javax.swing.JPanel pnlJudul;
    private javax.swing.JPanel pnlKonten;
    private javax.swing.JPanel pnlNama;
    private javax.swing.JPanel pnlRasa;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlStok;
    private javax.swing.JPanel pnlStokMin;
    private javax.swing.JPanel pnlTabelWrap;
    private javax.swing.JPanel pnlTipe;
    private javax.swing.JPanel pnlTombolForm;
    private javax.swing.JScrollPane scrProduk;
    private javax.swing.JSpinner spnIsi;
    private javax.swing.JSpinner spnStok;
    private javax.swing.JSpinner spnStokMin;
    private javax.swing.JTable tblProduk;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtHarga;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtRasa;
    // End of variables declaration//GEN-END:variables
}
