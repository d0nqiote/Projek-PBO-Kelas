package com.mycompany.yummyrisolproject.model;

/** Risol berjenis ASIN. Abstrak: aturan harga ditentukan oleh turunannya. */
public abstract class RisolAsin extends Produk {

    protected RisolAsin(int idProduk, String nama, String rasa, String tipe,
            int isi, double harga, int stok, int stokMinimum) {
        super(idProduk, nama, rasa, tipe, isi, harga, stok, stokMinimum);
    }

    @Override
    public String getJenis() {
        return "ASIN";
    }
}
