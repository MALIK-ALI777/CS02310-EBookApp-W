package com.example.ebookapp;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

// Reading screen with font size controls, night mode and simple paging.
public class ReaderActivity extends AppCompatActivity {

    private TextView tvReaderText, tvPage;
    private ScrollView scrollReader;
    private ArrayList<String> pages;
    private int currentPage = 0;
    private float fontSize = 18f;
    private boolean nightMode = false;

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
        Book book = new DBHelper(this).getBookById(bookId);

        ImageView btnBack = findViewById(R.id.btnBack);
        TextView tvReaderTitle = findViewById(R.id.tvReaderTitle);
        TextView btnFontMinus = findViewById(R.id.btnFontMinus);
        TextView btnFontPlus = findViewById(R.id.btnFontPlus);
        ImageView btnNight = findViewById(R.id.btnNight);
        tvReaderText = findViewById(R.id.tvReaderText);
        scrollReader = findViewById(R.id.scrollReader);
        tvPage = findViewById(R.id.tvPage);
        Button btnPrev = findViewById(R.id.btnPrev);
        Button btnNext = findViewById(R.id.btnNext);

        // Apply the reader settings saved on the Profile screen.
        SessionManager session = new SessionManager(this);
        fontSize = session.getReaderFontSize();
        tvReaderText.setTextSize(fontSize);
        if (session.isNightModeDefault()) {
            toggleNightMode();
        }

        pages = new ArrayList<>();
        if (book != null) {
            tvReaderTitle.setText(book.getTitle());
            pages = splitIntoPages(book.getContent());
        }
        if (pages.isEmpty()) pages.add("No content available for this book.");
        showPage();

        btnBack.setOnClickListener(v -> finish());

        btnFontPlus.setOnClickListener(v -> {
            if (fontSize < 26f) fontSize += 2f;
            tvReaderText.setTextSize(fontSize);
        });

        btnFontMinus.setOnClickListener(v -> {
            if (fontSize > 14f) fontSize -= 2f;
            tvReaderText.setTextSize(fontSize);
        });

        btnNight.setOnClickListener(v -> toggleNightMode());

        btnPrev.setOnClickListener(v -> {
            if (currentPage > 0) {
                currentPage--;
                showPage();
            }
        });

        btnNext.setOnClickListener(v -> {
            if (currentPage < pages.size() - 1) {
                currentPage++;
                showPage();
            }
        });
    }

    // Simple paging: two paragraphs per page.
    private ArrayList<String> splitIntoPages(String content) {
        ArrayList<String> result = new ArrayList<>();
        if (content == null || content.trim().isEmpty()) return result;
        String[] paragraphs = content.split("\n\n");
        StringBuilder page = new StringBuilder();
        int count = 0;
        for (String paragraph : paragraphs) {
            if (page.length() > 0) page.append("\n\n");
            page.append(paragraph.trim());
            count++;
            if (count == 2) {
                result.add(page.toString());
                page = new StringBuilder();
                count = 0;
            }
        }
        if (page.length() > 0) result.add(page.toString());
        return result;
    }

    private void showPage() {
        tvReaderText.setText(pages.get(currentPage));
        tvPage.setText("Page " + (currentPage + 1) + " of " + pages.size());
        scrollReader.scrollTo(0, 0);
    }

    private void toggleNightMode() {
        nightMode = !nightMode;
        if (nightMode) {
            scrollReader.setBackgroundColor(Color.parseColor("#121212"));
            tvReaderText.setTextColor(Color.parseColor("#E5E7EB"));
        } else {
            scrollReader.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.ebook_bg));
            tvReaderText.setTextColor(
                    ContextCompat.getColor(this, R.color.ebook_text));
        }
    }
}
