package com.mycompany.yummyrisolproject.util;

import java.text.NumberFormat;
import java.util.Locale;

/** Format tampilan yang dipakai di banyak frame. */
public class Format {

    private static final NumberFormat ANGKA = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"));

    /** 13000 -> "Rp 13.000" */
    public static String rupiah(double nilai) {
        return "Rp " + ANGKA.format(Math.round(nilai));
    }

    /** "SELESAI" -> "Selesai" (untuk ditampilkan di tabel dan combo box) */
    public static String judul(String teks) {
        if (teks == null || teks.isEmpty()) {
            return "";
        }
        return teks.substring(0, 1).toUpperCase() + teks.substring(1).toLowerCase();
    }
}
