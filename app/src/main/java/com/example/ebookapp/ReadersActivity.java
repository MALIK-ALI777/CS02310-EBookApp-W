package com.example.ebookapp;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

// Readers list (Lab 10/12): user profiles read live from the Firestore
// "users" collection with a query ordered by name, plus search filtering.
public class ReadersActivity extends AppCompatActivity {

    private final List<String[]> allReaders = new ArrayList<>();
    private ReaderAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_readers);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        tvEmpty = findViewById(R.id.tvReadersEmpty);

        RecyclerView rvReaders = findViewById(R.id.rvReaders);
        rvReaders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReaderAdapter();
        rvReaders.setAdapter(adapter);

        EditText etSearch = findViewById(R.id.etSearchReader);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                filter(s.toString().trim().toLowerCase());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadReaders();
    }

    private void loadReaders() {
        try {
            // Firestore query: all user profiles ordered by name, live updates.
            FirebaseFirestore.getInstance().collection("users")
                    .orderBy("name")
                    .addSnapshotListener((snapshots, error) -> {
                        if (error != null) {
                            Toast.makeText(this, "Could not load readers: "
                                    + error.getMessage(), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        allReaders.clear();
                        if (snapshots != null) {
                            for (QueryDocumentSnapshot doc : snapshots) {
                                allReaders.add(new String[]{
                                        doc.getString("name"),
                                        doc.getString("email"),
                                        doc.getString("phone")});
                            }
                        }
                        filter("");
                    });
        } catch (Exception e) {
            Toast.makeText(this, "Could not load readers: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void filter(String query) {
        List<String[]> shown = new ArrayList<>();
        for (String[] reader : allReaders) {
            String name = reader[0] == null ? "" : reader[0].toLowerCase();
            if (query.isEmpty() || name.contains(query)) {
                shown.add(reader);
            }
        }
        adapter.setReaders(shown);
        tvEmpty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
