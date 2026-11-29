package com.mycompany.yummyrisolproject.model;

/** Pembeli. Turunan Person, ditambah id dan alamat. */
public class Pelanggan extends Person {

    private int idPelanggan;
    private String alamat;

    /** Untuk pelanggan baru yang belum punya id (id diberi database). */
    public Pelanggan(String nama, String noHp, String alamat) {
        this(0, nama, noHp, alamat);
    }

    public Pelanggan(int idPelanggan, String nama, String noHp, String alamat) {
        super(nama, noHp);
        this.idPelanggan = idPelanggan;
        this.alamat = alamat;
    }

    public int getIdPelanggan() { 
        return idPelanggan; 
    }

    public String getAlamat() { 
        return alamat; 
    }

    public void setAlamat(String alamat) { 
        this.alamat = alamat; 
    }

    /** Dipakai JComboBox untuk menampilkan teks item. */
    @Override
    public String toString() {
        return getNama();
    }
}
