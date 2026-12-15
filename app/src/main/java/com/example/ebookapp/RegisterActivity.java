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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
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

        // Create the account with Firebase Authentication (Lab 11).
        try {
            FirebaseAuth.getInstance()
                    .createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (!task.isSuccessful()) {
                            showError("Registration failed: "
                                    + task.getException().getMessage());
                            return;
                        }
                        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                        // Save the user profile in Firestore (Lab 10/12 Create).
                        Map<String, Object> profile = new HashMap<>();
                        profile.put("name", name);
                        profile.put("email", email);
                        profile.put("phone", "");
                        profile.put("role", "user");
                        profile.put("created",
                                new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                                        .format(new Date()));
                        if (user != null) {
                            FirebaseFirestore.getInstance()
                                    .collection("users").document(user.getUid())
                                    .set(profile);
                        }
                        // Local row as well, favorites are stored per local user.
                        new DBHelper(this).registerUser(name, email, password);
                        tvRegError.setVisibility(View.GONE);
                        Toast.makeText(this, "Account created, please login",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    });
        } catch (Exception e) {
            showError("Registration failed: " + e.getMessage());
        }
    }

    private void showError(String message) {
        tvRegError.setText(message);
        tvRegError.setVisibility(View.VISIBLE);
    }
}
