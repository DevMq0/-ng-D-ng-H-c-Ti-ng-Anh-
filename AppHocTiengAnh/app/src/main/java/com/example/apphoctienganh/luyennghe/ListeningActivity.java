package com.example.apphoctienganh.luyennghe;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class ListeningActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Redirect to the existing LuyenNgheActivity since that's the actual implementation
        Intent intent = new Intent(this, LuyenNgheActivity.class);
        startActivity(intent);
        finish();
    }
}
