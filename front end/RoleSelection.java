package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class RoleSelection extends AppCompatActivity {

    private Button btnParent, btnAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        btnParent = findViewById(R.id.btnParent);
        btnAdmin = findViewById(R.id.btnAdmin);

        btnParent.setOnClickListener(v -> {
            Intent intent = new Intent(RoleSelection.this, ParentLogin.class);
            startActivity(intent);
        });

        btnAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(RoleSelection.this, AdminLogin.class);
            startActivity(intent);
        });
    }
}
