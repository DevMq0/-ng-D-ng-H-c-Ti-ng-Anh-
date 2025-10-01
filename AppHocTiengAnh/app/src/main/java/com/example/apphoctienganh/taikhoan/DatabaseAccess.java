package com.example.apphoctienganh.taikhoan;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseAccess {
    private SQLiteOpenHelper openHelper;
    private SQLiteDatabase database;
    private static DatabaseAccess instance;
    public String iduser;  // Added field for current user ID

    private DatabaseAccess(Context context) {
        this.openHelper = new DatabaseOpenHelper(context);
    }

    public static DatabaseAccess getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseAccess(context);
        }
        return instance;
    }

    public void open() {
        this.database = openHelper.getWritableDatabase();
    }

    public void close() {
        if (database != null) {
            this.database.close();
        }
    }

    public Boolean insertData(String userID, String hoTen, String email, String sdt, int diem) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("UserID", userID);
        contentValues.put("HoTen", hoTen);
        contentValues.put("Email", email);
        contentValues.put("SDT", sdt);
        contentValues.put("Diem", diem);
        long result = database.insert("User", null, contentValues);
        return result != -1;
    }

    public Boolean checktaikhoan(String email) {
        Cursor cursor = database.rawQuery("Select * from User where Email = ?", new String[]{email});
        return cursor.getCount() > 0;
    }

    public void setCurrentUser(String userId) {
        this.iduser = userId;
    }

    public String getCurrentUser() {
        return this.iduser;
    }

    public void capnhatdiem(String userId, int currentPoints, int additionalPoints) {
        open();
        ContentValues values = new ContentValues();
        values.put("Diem", currentPoints + additionalPoints);
        database.update("User", values, "ID_User = ?", new String[]{userId});
        close();
    }

    public Boolean capnhatthongtin(String userId, String hoTen, String sdt) {
        open();
        try {
            ContentValues values = new ContentValues();
            values.put("HoTen", hoTen);
            values.put("SDT", sdt);
            long result = database.update("User", values, "ID_User = ?", new String[]{userId});
            return result > 0;
        } catch (Exception e) {
            return false;
        } finally {
            close();
        }
    }

    public Boolean capnhatthongtin(int iduser, String hoTen, String email, String sdt) {
        open();
        try {
            ContentValues values = new ContentValues();
            values.put("HoTen", hoTen);
            values.put("Email", email);
            values.put("SDT", sdt);
            long result = database.update("User", values, "ID_User = ?", new String[]{String.valueOf(iduser)});
            return result > 0;
        } catch (Exception e) {
            return false;
        } finally {
            close();
        }
    }

    public void CapNhatUser(String userId) {
        this.iduser = userId;
    }
}
