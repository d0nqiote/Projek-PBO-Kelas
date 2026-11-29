package com.mycompany.yummyrisolproject.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Satu pesanan. COMPOSITION: Pesanan memiliki daftar DetailPesanan. */
public class Pesanan {

    private final List<DetailPesanan> daftarItem = new ArrayList<>();
    private Pelanggan pelanggan;
    private String metodeOrder = "LANGSUNG";
    private String status = "BARU";

    /** Kalau produknya sudah ada di daftar, jumlahnya ditambah. */
    public void tambahItem(Produk produk, int jumlah) {
        for (DetailPesanan d : daftarItem) {
            if (d.getProduk().getIdProduk() == produk.getIdProduk()) {
                d.tambahJumlah(jumlah);
                return;
            }
        }
        daftarItem.add(new DetailPesanan(produk, jumlah));
    }

    public void hapusItem(int indeks) {
        daftarItem.remove(indeks);
    }

    /** Jumlah produk ini yang sudah ada di pesanan (untuk cek stok). */
    public int hitungJumlah(Produk produk) {
        for (DetailPesanan d : daftarItem) {
            if (d.getProduk().getIdProduk() == produk.getIdProduk()) {
                return d.getJumlah();
            }
        }
        return 0;
    }

    public double hitungTotal() {
        double total = 0;
        for (DetailPesanan d : daftarItem) {
            total += d.getSubtotal();
        }
        return total;
    }

    public boolean kosong() {
        return daftarItem.isEmpty();
    }

    public List<DetailPesanan> getDaftarItem() { 
        return Collections.unmodifiableList(daftarItem); 
    }
    
    public Pelanggan getPelanggan() { 
        return pelanggan; 
    }
    
    public String getMetodeOrder() { 
        return metodeOrder; 
    }
    
    public String getStatus() { 
        return status; 
    }
    
    public void setPelanggan(Pelanggan pelanggan) { 
        this.pelanggan = pelanggan; 
    }
    
    public void setMetodeOrder(String metodeOrder) { 
        this.metodeOrder = metodeOrder; 
    }
    
    public void setStatus(String status) { 
        this.status = status; 
    }
    
}
