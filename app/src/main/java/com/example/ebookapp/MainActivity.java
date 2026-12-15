package com.example.ebookapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

// Home screen for the reader: live search, category chips and the book list.
public class MainActivity extends AppCompatActivity implements BookAdapter.OnBookClickListener {

    private BookAdapter adapter;
    private DBHelper db;
    private SessionManager session;
    private ArrayList<Book> allBooks;
    private ArrayList<Book> displayedBooks;
    private String selectedCategory = "All";
    private String searchText = "";
    private TextView[] chips;
    private String[] chipNames = {"All", "Fiction", "Technology", "Self-Help", "Finance", "Islamic"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText etSearch = findViewById(R.id.etSearch);
        TextView tvLogout = findViewById(R.id.tvLogout);
        LinearLayout navHome = findViewById(R.id.navHome);
        LinearLayout navFav = findViewById(R.id.navFav);
        RecyclerView rvBooks = findViewById(R.id.rvBooks);

        chips = new TextView[]{
                findViewById(R.id.chipAll),
                findViewById(R.id.chipFiction),
                findViewById(R.id.chipTechnology),
                findViewById(R.id.chipSelfHelp),
                findViewById(R.id.chipFinance),
                findViewById(R.id.chipIslamic)
        };
        for (int i = 0; i < chips.length; i++) {
            final int index = i;
            chips[i].setOnClickListener(v -> {
                selectedCategory = chipNames[index];
                updateChipStyles();
                applyFilter();
            });
        }

        db = new DBHelper(this);
        session = new SessionManager(this);
        allBooks = new ArrayList<>();
        displayedBooks = new ArrayList<>();
        adapter = new BookAdapter(this, displayedBooks, this);
        rvBooks.setLayoutManager(new LinearLayoutManager(this));
        rvBooks.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchText = s.toString().trim().toLowerCase();
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        navFav.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, FavoritesActivity.class)));

        tvLogout.setOnClickListener(v -> {
            new SessionManager(this).clearSession();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyFilter();
    }

    // Reloads books from the database, then applies search + category.
    private void applyFilter() {
        if (adapter == null) return;
        allBooks = db.getAllBooks();
        int userId = session.getUserId();
        for (Book book : allBooks) {
            book.setFavorite(db.isFavorite(userId, book.getId()));
        }
        displayedBooks.clear();
        for (Book book : allBooks) {
            boolean categoryOk = selectedCategory.equals("All")
                    || book.getCategory().equalsIgnoreCase(selectedCategory);
            boolean searchOk = searchText.isEmpty()
                    || book.getTitle().toLowerCase().contains(searchText)
                    || book.getAuthor().toLowerCase().contains(searchText);
            if (categoryOk && searchOk) displayedBooks.add(book);
        }
        adapter.notifyDataSetChanged();
    }

    private void updateChipStyles() {
        for (int i = 0; i < chips.length; i++) {
            boolean selected = chipNames[i].equals(selectedCategory);
            chips[i].setBackgroundResource(selected
                    ? R.drawable.bg_chip_selected : R.drawable.bg_chip);
            chips[i].setTextColor(ContextCompat.getColor(this,
                    selected ? R.color.ebook_white : R.color.ebook_primary));
        }
    }

    @Override
    public void onBookClick(Book book) {
        Intent intent = new Intent(MainActivity.this, BookDetailActivity.class);
        intent.putExtra("bookId", book.getId());
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Book book) {
        boolean nowFavorite = db.toggleFavorite(session.getUserId(), book.getId());
        book.setFavorite(nowFavorite);
        adapter.notifyDataSetChanged();
    }
}
