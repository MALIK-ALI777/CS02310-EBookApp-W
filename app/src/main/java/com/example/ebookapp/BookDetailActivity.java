package com.example.ebookapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

// Shows one book in detail, with Read Now and Add to Favorites.
public class BookDetailActivity extends AppCompatActivity {

    private Book book;
    private Button btnFavorite;
    private DBHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_book_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new DBHelper(this);
        session = new SessionManager(this);
        int bookId = getIntent().getIntExtra("bookId", -1);
        book = db.getBookById(bookId);
        if (book != null) {
            book.setFavorite(db.isFavorite(session.getUserId(), book.getId()));
        }
        if (book == null) {
            finish();
            return;
        }

        ImageView btnBack = findViewById(R.id.btnBack);
        FrameLayout coverBoxDetail = findViewById(R.id.coverBoxDetail);
        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvAuthor = findViewById(R.id.tvAuthor);
        TextView tvRating = findViewById(R.id.tvRating);
        TextView tvPages = findViewById(R.id.tvPages);
        TextView tvCategory = findViewById(R.id.tvCategory);
        TextView tvDescription = findViewById(R.id.tvDescription);
        Button btnRead = findViewById(R.id.btnRead);
        btnFavorite = findViewById(R.id.btnFavorite);

        coverBoxDetail.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, book.getCoverColorRes())));
        ImageView imgCover = findViewById(R.id.imgCover);
        Glide.with(this)
                .load(book.getCoverUrl())
                .placeholder(R.drawable.ic_book)
                .error(R.drawable.ic_book)
                .into(imgCover);
        tvTitle.setText(book.getTitle());
        tvAuthor.setText(book.getAuthor());
        tvRating.setText(String.valueOf(book.getRating()));
        tvPages.setText(String.valueOf(book.getPages()));
        tvCategory.setText(book.getCategory());
        tvDescription.setText(book.getDescription());
        updateFavoriteButton();

        btnBack.setOnClickListener(v -> finish());

        btnRead.setOnClickListener(v -> {
            Intent intent = new Intent(BookDetailActivity.this, ReaderActivity.class);
            intent.putExtra("bookId", book.getId());
            startActivity(intent);
        });

        btnFavorite.setOnClickListener(v -> {
            boolean nowFavorite = db.toggleFavorite(session.getUserId(), book.getId());
            book.setFavorite(nowFavorite);
            updateFavoriteButton();
            Toast.makeText(this,
                    nowFavorite ? "Added to favorites" : "Removed from favorites",
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void updateFavoriteButton() {
        btnFavorite.setText(book.isFavorite() ? "Remove from Favorites" : "Add to Favorites");
    }
}
