package com.mycompany.yummyrisolproject.model;

/** Risol ragout: diskon 10% untuk 20 pcs ke atas (aturan contoh, sesuaikan dengan pemilik). */
public class RisolRagout extends RisolAsin {

    public RisolRagout(int idProduk, String nama, String rasa, String tipe,
            int isi, double harga, int stok, int stokMinimum) {
        super(idProduk, nama, rasa, tipe, isi, harga, stok, stokMinimum);
    }

    @Override
    public double hitungHarga(int jumlah) {
        double total = hargaDasar(jumlah);
        if (jumlah >= 20) {
            total -= total * 0.10;
        }
        return Math.round(total);
    }
}
