package com.mycompany.yummyrisolproject.model;

/** Menyimpan siapa yang sedang login, supaya semua frame bisa mengetahuinya. */
public class Sesi {

    private static Pengguna pengguna;

    public static void masuk(Pengguna p) { 
        pengguna = p; 
    }
    
    public static void keluar() { 
        pengguna = null; 
    }
    
    public static Pengguna getPengguna() { 
        return pengguna; 
    }
    

    public static boolean isAdmin() {
        return pengguna != null && pengguna.isAdmin();
    }
}
