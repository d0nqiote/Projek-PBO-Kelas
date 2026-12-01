package com.mycompany.yummyrisolproject.util;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

/** Dialog dan helper kecil yang dipakai semua frame. */
public class UiUtil {

    private static final String JUDUL = "Yummy Risol Manager";

    private UiUtil() {
    }

    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, JUDUL, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void peringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, JUDUL, JOptionPane.WARNING_MESSAGE);
    }

    public static void errorDb(Component induk, SQLException e) {
        JOptionPane.showMessageDialog(induk, "Terjadi masalah pada database:\n" + e.getMessage(),
                JUDUL, JOptionPane.ERROR_MESSAGE);
    }

    public static boolean konfirmasi(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, JUDUL, JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Menjalankan aksi setiap kali isi kolom teks berubah (dipakai untuk pencarian langsung). */
    public static void saatBerubah(JTextComponent kolom, Runnable aksi) {
        kolom.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aksi.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aksi.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aksi.run();
            }
        });
    }

    /** "Rp 3.500" / "3500" / "3500,5" -> angka. Melempar NumberFormatException kalau bukan angka. */
    public static double bacaUang(String teks) {
        String bersih = teks.trim().replace("Rp", "").replace(" ", "");
        if (bersih.matches("\\d{1,3}(\\.\\d{3})+")) {
            bersih = bersih.replace(".", "");
        }
        return Double.parseDouble(bersih.replace(',', '.'));
    }
}
