package com.mycompany.yummyrisolproject.model;

/** Akun yang login (Admin atau Kasir). */
public class Pengguna {

    private final int idPengguna;
    private final String nama;
    private final String jabatan;   // "ADMIN" atau "KASIR"

    public Pengguna(int idPengguna, String nama, String jabatan) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.jabatan = jabatan;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(jabatan);
    }

    public int getIdPengguna() { 
        return idPengguna; 
    }
    
    public String getNama() { 
        return nama; 
    }
    
    public String getJabatan() { 
        return jabatan; 
    }
    
}
