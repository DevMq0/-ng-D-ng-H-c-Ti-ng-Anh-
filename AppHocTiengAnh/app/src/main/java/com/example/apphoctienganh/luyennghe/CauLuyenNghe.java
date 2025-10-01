package com.example.apphoctienganh.luyennghe;

public class CauLuyenNghe {
    private int id;
    private int idBo;
    private String audioFile;
    private String dapAn1;
    private String dapAn2;
    private String dapAn3;
    private String dapAn4;
    private int dapAnDung;

    public CauLuyenNghe(int id, int idBo, String audioFile, String dapAn1, String dapAn2, String dapAn3, String dapAn4, int dapAnDung) {
        this.id = id;
        this.idBo = idBo;
        this.audioFile = audioFile;
        this.dapAn1 = dapAn1;
        this.dapAn2 = dapAn2;
        this.dapAn3 = dapAn3;
        this.dapAn4 = dapAn4;
        this.dapAnDung = dapAnDung;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdBo() { return idBo; }
    public void setIdBo(int idBo) { this.idBo = idBo; }

    public String getAudioFile() { return audioFile; }
    public void setAudioFile(String audioFile) { this.audioFile = audioFile; }

    public String getDapAn1() { return dapAn1; }
    public void setDapAn1(String dapAn1) { this.dapAn1 = dapAn1; }

    public String getDapAn2() { return dapAn2; }
    public void setDapAn2(String dapAn2) { this.dapAn2 = dapAn2; }

    public String getDapAn3() { return dapAn3; }
    public void setDapAn3(String dapAn3) { this.dapAn3 = dapAn3; }

    public String getDapAn4() { return dapAn4; }
    public void setDapAn4(String dapAn4) { this.dapAn4 = dapAn4; }

    public int getDapAnDung() { return dapAnDung; }
    public void setDapAnDung(int dapAnDung) { this.dapAnDung = dapAnDung; }
}
