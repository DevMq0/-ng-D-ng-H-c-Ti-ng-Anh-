package com.example.apphoctienganh.taikhoan;

public class User {
    String userID;
    String hoTen;
    int diem;
    String email;
    String sdt;
    int iduser; // Thêm trường iduser

    public User() {
    }

    public User(String userID, String hoTen, int diem, String email, String sdt) {
        this.userID = userID;
        this.hoTen = hoTen;
        this.diem = diem;
        this.email = email;
        this.sdt = sdt;
    }

    public User(int iduser, String userID, String hoTen, int diem, String email, String sdt) {
        this.iduser = iduser;
        this.userID = userID;
        this.hoTen = hoTen;
        this.diem = diem;
        this.email = email;
        this.sdt = sdt;
    }

    // Getters và Setters
    public int getIduser() {
        return iduser;
    }

    public void setIduser(int iduser) {
        this.iduser = iduser;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public int getPoint() {
        return getDiem();  // Alias for getDiem to maintain compatibility
    }

    public int getDiem() {
        return diem;
    }

    public void setDiem(int diem) {
        this.diem = diem;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSDT() {
        return sdt;
    }

    public void setSDT(String sdt) {
        this.sdt = sdt;
    }

    // Thêm method getUsername để tương thích với code hiện tại
    public String getUsername() {
        return userID != null ? userID : email;
    }
}
