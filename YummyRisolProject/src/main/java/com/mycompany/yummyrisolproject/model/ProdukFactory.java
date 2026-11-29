package com.mycompany.yummyrisolproject.model;

/** Membuat objek Produk turunan yang tepat dari jenis dan rasa (pola Factory). */
public final class ProdukFactory {

    private ProdukFactory() {
    }

    public static Produk buat(int id, String nama, String jenis, String rasa, String tipe,
            int isi, double harga, int stok, int stokMinimum) {
        String r = rasa.trim().toUpperCase();
        if ("MANIS".equalsIgnoreCase(jenis)) {
            switch (r) {
                case "COKLAT":
                    return new RisolCoklat(id, nama, rasa, tipe, isi, harga, stok, stokMinimum);
                case "MATCHA":
                    return new RisolMatcha(id, nama, rasa, tipe, isi, harga, stok, stokMinimum);
                default:
                    return new PaketManis(id, nama, rasa, tipe, isi, harga, stok, stokMinimum);
            }
        }
        switch (r) {
            case "MAYO":
                return new RisolMayo(id, nama, rasa, tipe, isi, harga, stok, stokMinimum);
            case "RAGOUT":
                return new RisolRagout(id, nama, rasa, tipe, isi, harga, stok, stokMinimum);
            default:
                return new PaketAsin(id, nama, rasa, tipe, isi, harga, stok, stokMinimum);
        }
    }
}
