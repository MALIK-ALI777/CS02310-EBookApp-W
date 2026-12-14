package com.example.ebookapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// First screen of the app. The user picks a role (User or Admin) and logs in.
public class LoginActivity extends AppCompatActivity {

    private TextView tvRoleUser, tvRoleAdmin;
    private boolean isAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvRoleUser = findViewById(R.id.tvRoleUser);
        tvRoleAdmin = findViewById(R.id.tvRoleAdmin);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvRegister = findViewById(R.id.tvRegister);

        tvRoleUser.setOnClickListener(v -> selectRole(false));
        tvRoleAdmin.setOnClickListener(v -> selectRole(true));

        btnLogin.setOnClickListener(v -> {
            // Lab 2: go straight to the right home screen for the selected role.
            // Real checking of email and password is added in Lab 3.
            if (isAdmin) {
                startActivity(new Intent(LoginActivity.this, ManageBooksActivity.class));
            } else {
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
            }
            finish();
        });

        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    // Highlights the selected role chip and un-highlights the other one.
    private void selectRole(boolean admin) {
        isAdmin = admin;
        if (admin) {
            tvRoleAdmin.setBackgroundResource(R.drawable.bg_chip_selected);
            tvRoleAdmin.setTextColor(ContextCompat.getColor(this, R.color.ebook_white));
            tvRoleUser.setBackgroundResource(R.drawable.bg_chip);
            tvRoleUser.setTextColor(ContextCompat.getColor(this, R.color.ebook_primary));
        } else {
            tvRoleUser.setBackgroundResource(R.drawable.bg_chip_selected);
            tvRoleUser.setTextColor(ContextCompat.getColor(this, R.color.ebook_white));
            tvRoleAdmin.setBackgroundResource(R.drawable.bg_chip);
            tvRoleAdmin.setTextColor(ContextCompat.getColor(this, R.color.ebook_primary));
        }
    }
}
