package com.example.ebookapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

// Animated splash screen (Lab 5). Shows the app logo and name for two
// seconds, then opens Home if a session exists, otherwise Login.
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView imgLogo = findViewById(R.id.imgLogo);
        TextView tvAppName = findViewById(R.id.tvAppName);
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        imgLogo.startAnimation(fadeIn);
        tvAppName.startAnimation(fadeIn);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager session = new SessionManager(this);
            Intent intent;
            if (session.isLoggedIn() && "admin".equals(session.getRole())) {
                intent = new Intent(this, ManageBooksActivity.class);
            } else if (session.isLoggedIn()) {
                intent = new Intent(this, MainActivity.class);
            } else if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                // Firebase auth-state check (Lab 11): still signed in.
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                String email = user.getEmail() == null ? "" : user.getEmail();
                DBHelper db = new DBHelper(this);
                db.registerUser(email, email, "");
                session.saveSession(db.getUserId(email), email, "user");
                intent = new Intent(this, MainActivity.class);
            } else {
                intent = new Intent(this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        }, 2000);
    }
}
