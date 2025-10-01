package com.example.apphoctienganh.tuvung;

public class TuVung {
    private int id;
    private String tu;
    private String nghia;
    private String phienAm;

    public TuVung(int id, String tu, String nghia, String phienAm) {
        this.id = id;
        this.tu = tu;
        this.nghia = nghia;
        this.phienAm = phienAm;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTu() {
        return tu;
    }

    public void setTu(String tu) {
        this.tu = tu;
    }

    public String getNghia() {
        return nghia;
    }

    public void setNghia(String nghia) {
        this.nghia = nghia;
    }

    public String getPhienAm() {
        return phienAm;
    }

    public void setPhienAm(String phienAm) {
        this.phienAm = phienAm;
    }
}
