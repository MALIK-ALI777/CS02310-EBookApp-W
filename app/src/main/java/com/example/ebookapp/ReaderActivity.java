package com.example.ebookapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// Reading screen. Lab 2 loads the book text; font size, night mode and
// paging controls are wired in Lab 3.
public class ReaderActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reader);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int bookId = getIntent().getIntExtra("bookId", -1);
        Book book = BookData.getBookById(bookId);

        ImageView btnBack = findViewById(R.id.btnBack);
        TextView tvReaderTitle = findViewById(R.id.tvReaderTitle);
        TextView tvReaderText = findViewById(R.id.tvReaderText);
        TextView tvPage = findViewById(R.id.tvPage);
        Button btnPrev = findViewById(R.id.btnPrev);
        Button btnNext = findViewById(R.id.btnNext);

        if (book != null) {
            tvReaderTitle.setText(book.getTitle());
            tvReaderText.setText(book.getContent());
        }
        tvPage.setText("Page 1 of 1");

        btnBack.setOnClickListener(v -> finish());
    }
}
