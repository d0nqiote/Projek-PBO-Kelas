package com.mycompany.yummyrisolproject.model;

public class PaketManis extends RisolManis {

    public PaketManis(int idProduk, String nama, String rasa, String tipe,int isi, double harga, int stok, int stokMinimum) {
        super(idProduk, nama, rasa, tipe, isi, harga, stok, stokMinimum);
    }

    @Override
    public double hitungHarga(int jumlah) {
        return hargaDasar(jumlah);
    }
}
