package com.example.ebookapp;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;


import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// Create a new reader account.
public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etRegEmail, etRegPassword, etConfirmPassword;
    private TextView tvRegError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etName = findViewById(R.id.etName);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        tvRegError = findViewById(R.id.tvRegError);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> register());
        tvLogin.setOnClickListener(v -> finish());
    }

    private void register() {
        String name = etName.getText().toString().trim();
        String email = etRegEmail.getText().toString().trim();
        String password = etRegPassword.getText().toString().trim();
        String confirm = etConfirmPassword.getText().toString().trim();

        if (name.isEmpty()) {
            showError("Please enter your full name");
            return;
        }
        if (email.isEmpty()) {
            showError("Please enter your email");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Please enter a valid email address");
            return;
        }
        if (password.isEmpty()) {
            showError("Please enter a password");
            return;
        }
        if (password.length() < 6) {
            showError("Password must be at least 6 characters");
            return;
        }
        if (!password.equals(confirm)) {
            showError("Passwords do not match");
            return;
        }

        // Save the new reader in the local SQLite users table.
        // The password is stored as a SHA-256 hash (see DBHelper).
        boolean created = new DBHelper(this).registerUser(name, email, password);
        if (!created) {
            showError("An account with this email already exists");
            return;
        }
        tvRegError.setVisibility(View.GONE);
        Toast.makeText(this, "Account created, please login",
                Toast.LENGTH_SHORT).show();
        finish();
    }

    private void showError(String message) {
        tvRegError.setText(message);
        tvRegError.setVisibility(View.VISIBLE);
    }
}
