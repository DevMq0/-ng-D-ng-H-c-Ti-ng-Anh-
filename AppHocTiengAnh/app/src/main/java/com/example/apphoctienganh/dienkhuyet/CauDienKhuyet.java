package com.example.apphoctienganh.dienkhuyet;

import java.io.Serializable;

public class CauDienKhuyet implements Serializable {
    private int idCau;
    private int idBo;
    private String cauHoi;
    private String dapAn;
    private String giaiThich;
    private String dichNghia;

    public CauDienKhuyet(int idCau, int idBo, String cauHoi, String dapAn, String giaiThich, String dichNghia) {
        this.idCau = idCau;
        this.idBo = idBo;
        this.cauHoi = cauHoi;
        this.dapAn = dapAn;
        this.giaiThich = giaiThich;
        this.dichNghia = dichNghia;
    }

    // Getters
    public int getIdCau() {
        return idCau;
    }

    public int getIdBo() {
        return idBo;
    }

    public String getCauHoi() {
        return cauHoi;
    }

    public String getDapAn() {
        return dapAn;
    }

    public String getGiaiThich() {
        return giaiThich;
    }

    public String getDichNghia() {
        return dichNghia;
    }

    // Setters
    public void setIdCau(int idCau) {
        this.idCau = idCau;
    }

    public void setIdBo(int idBo) {
        this.idBo = idBo;
    }

    public void setCauHoi(String cauHoi) {
        this.cauHoi = cauHoi;
    }

    public void setDapAn(String dapAn) {
        this.dapAn = dapAn;
    }

    public void setGiaiThich(String giaiThich) {
        this.giaiThich = giaiThich;
    }

    public void setDichNghia(String dichNghia) {
        this.dichNghia = dichNghia;
    }
}
