package com.example.ebookapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// First screen of the app. The user picks a role (User or Admin) and logs in.
public class LoginActivity extends AppCompatActivity {

    private TextView tvRoleUser, tvRoleAdmin, tvLoginError;
    private EditText etEmail, etPassword;
    private boolean isAdmin = false;
    private SessionManager session;
    private DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        db = new DBHelper(this);

        // If a session already exists, skip the login screen.
        if (session.isLoggedIn()) {
            openHome(session.getRole());
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvRoleUser = findViewById(R.id.tvRoleUser);
        tvRoleAdmin = findViewById(R.id.tvRoleAdmin);
        tvLoginError = findViewById(R.id.tvLoginError);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvRegister = findViewById(R.id.tvRegister);

        tvRoleUser.setOnClickListener(v -> selectRole(false));
        tvRoleAdmin.setOnClickListener(v -> selectRole(true));
        btnLogin.setOnClickListener(v -> login());
        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty()) {
            showError("Please enter your email");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Please enter a valid email address");
            return;
        }
        if (password.isEmpty()) {
            showError("Please enter your password");
            return;
        }

        if (isAdmin) {
            // Admin is a local seeded account (SQLite), checked on the device.
            String role = db.loginUser(email, password);
            if (role == null || !"admin".equals(role)) {
                showError("Invalid admin email or password");
                return;
            }
            tvLoginError.setVisibility(View.GONE);
            session.saveSession(db.getUserId(email), email, role);
            openHome(role);
            return;
        }

        if ("hassanmalikali777@gmail.com".equals(email)) {
            showError("This is an admin account. Please select Admin above.");
            return;
        }

        // Readers log in with Firebase Authentication (Lab 11).
        try {
            FirebaseAuth.getInstance()
                    .signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            // Keep a local row too, favorites are stored per local user.
                            db.registerUser(email, email, password);
                            tvLoginError.setVisibility(View.GONE);
                            session.saveSession(db.getUserId(email), email, "user");
                            openHome("user");
                        } else {
                            showError("Login failed: " + task.getException().getMessage());
                        }
                    });
        } catch (Exception e) {
            showError("Login failed: " + e.getMessage());
        }
    }

    private void openHome(String role) {
        if ("admin".equals(role)) {
            startActivity(new Intent(LoginActivity.this, ManageBooksActivity.class));
        } else {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
        }
        finish();
    }

    private void showError(String message) {
        tvLoginError.setText(message);
        tvLoginError.setVisibility(View.VISIBLE);
    }

    // Highlights the selected role chip and un-highlights the other one.
    private void selectRole(boolean admin) {
        isAdmin = admin;
        tvLoginError.setVisibility(View.GONE);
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
