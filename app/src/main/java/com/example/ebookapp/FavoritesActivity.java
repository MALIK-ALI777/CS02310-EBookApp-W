package com.example.ebookapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

// Shows only the books the reader marked as favorite.
public class FavoritesActivity extends AppCompatActivity implements BookAdapter.OnBookClickListener {

    private BookAdapter adapter;
    private ArrayList<Book> favoriteBooks;
    private TextView tvFavCount;
    private LinearLayout layoutEmpty;
    private RecyclerView rvFavorites;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favorites);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvFavCount = findViewById(R.id.tvFavCount);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        rvFavorites = findViewById(R.id.rvFavorites);
        LinearLayout navHome = findViewById(R.id.navHome);
        LinearLayout navFav = findViewById(R.id.navFav);

        favoriteBooks = new ArrayList<>();
        adapter = new BookAdapter(this, favoriteBooks, this);
        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        rvFavorites.setAdapter(adapter);

        navHome.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        favoriteBooks.clear();
        DBHelper db = new DBHelper(this);
        int userId = new SessionManager(this).getUserId();
        favoriteBooks.addAll(db.getFavoriteBooks(userId));
        adapter.notifyDataSetChanged();
        tvFavCount.setText(favoriteBooks.size() + (favoriteBooks.size() == 1 ? " book saved" : " books saved"));
        layoutEmpty.setVisibility(favoriteBooks.isEmpty() ? View.VISIBLE : View.GONE);
        rvFavorites.setVisibility(favoriteBooks.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onBookClick(Book book) {
        Intent intent = new Intent(FavoritesActivity.this, BookDetailActivity.class);
        intent.putExtra("bookId", book.getId());
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Book book) {
        DBHelper db = new DBHelper(this);
        db.toggleFavorite(new SessionManager(this).getUserId(), book.getId());
        loadFavorites();
    }
}
