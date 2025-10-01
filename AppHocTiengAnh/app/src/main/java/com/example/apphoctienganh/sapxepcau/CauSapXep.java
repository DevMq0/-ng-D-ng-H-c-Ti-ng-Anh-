package com.example.apphoctienganh.sapxepcau;

public class CauSapXep {
    private int id;
    private int idBo;
    private String cauHoi;
    private String dapAn;

    public CauSapXep(int id, int idBo, String cauHoi, String dapAn) {
        this.id = id;
        this.idBo = idBo;
        this.cauHoi = cauHoi;
        this.dapAn = dapAn;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdBo() { return idBo; }
    public void setIdBo(int idBo) { this.idBo = idBo; }

    public String getCauHoi() { return cauHoi; }
    public void setCauHoi(String cauHoi) { this.cauHoi = cauHoi; }

    public String getDapAn() { return dapAn; }
    public void setDapAn(String dapAn) { this.dapAn = dapAn; }
}
