package com.mycompany.yummyrisolproject.model;

/** Induk semua orang di aplikasi. Atribut private, diakses lewat getter/setter (encapsulation). */
public abstract class Person {

    private String nama;
    private String noHp;

    protected Person(String nama, String noHp) {
        this.nama = nama;
        this.noHp = noHp;
    }

    public String getNama() { 
        return nama; 
    }
    
    public String getNoHp() { 
        return noHp; 
    }
    
    public void setNama(String nama) { 
        this.nama = nama; 
    }
    
    public void setNoHp(String noHp) { 
        this.noHp = noHp; 
    }
    
}
