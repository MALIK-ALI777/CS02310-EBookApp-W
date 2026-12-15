package com.example.ebookapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Feedback screen (Lab 9): feedback is saved to the Firebase Realtime
// Database under "feedback" and the list updates live for every user.
public class FeedbackActivity extends AppCompatActivity {

    private DatabaseReference feedbackRef;
    private ArrayAdapter<String> adapter;
    private final List<String> feedbackList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_feedback);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        EditText etFeedback = findViewById(R.id.etFeedback);
        Button btnSendFeedback = findViewById(R.id.btnSendFeedback);
        ListView lvFeedback = findViewById(R.id.lvFeedback);
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, feedbackList);
        lvFeedback.setAdapter(adapter);

        String email = new SessionManager(this).getEmail();
        feedbackRef = FirebaseDatabase.getInstance().getReference("feedback");

        btnSendFeedback.setOnClickListener(v -> {
            String message = etFeedback.getText().toString().trim();
            if (message.isEmpty()) {
                Toast.makeText(this, "Please write your feedback first",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            Map<String, Object> feedback = new HashMap<>();
            feedback.put("email", email);
            feedback.put("message", message);
            feedback.put("date", new SimpleDateFormat("dd MMM yyyy, hh:mm a",
                    Locale.getDefault()).format(new Date()));
            try {
                feedbackRef.push().setValue(feedback)
                        .addOnSuccessListener(unused -> {
                            etFeedback.setText("");
                            Toast.makeText(this, "Feedback sent, thank you",
                                    Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> Toast.makeText(this,
                                "Could not send feedback: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                Toast.makeText(this, "Could not send feedback: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });

        loadFeedback();
    }

    private void loadFeedback() {
        try {
            feedbackRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    feedbackList.clear();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        String message = child.child("message").getValue(String.class);
                        String email = child.child("email").getValue(String.class);
                        String date = child.child("date").getValue(String.class);
                        feedbackList.add(0, message + "\n" + email + " - " + date);
                    }
                    adapter.notifyDataSetChanged();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(FeedbackActivity.this,
                            "Could not load feedback: " + error.getMessage(),
                            Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "Could not load feedback: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }
}
