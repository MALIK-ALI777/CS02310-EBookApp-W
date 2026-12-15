package com.example.ebookapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

// Home tab (Lab 6 fragment): live search, category chips and the book list.
public class HomeFragment extends Fragment implements BookAdapter.OnBookClickListener {

    private BookAdapter adapter;
    private DBHelper db;
    private SessionManager session;
    private ArrayList<Book> allBooks;
    private ArrayList<Book> displayedBooks;
    private String selectedCategory = "All";
    private String searchText = "";
    private TextView[] chips;
    private final String[] chipNames = {"All", "Fiction", "Technology", "Self-Help", "Finance", "Islamic"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EditText etSearch = view.findViewById(R.id.etSearch);
        RecyclerView rvBooks = view.findViewById(R.id.rvBooks);

        chips = new TextView[]{
                view.findViewById(R.id.chipAll),
                view.findViewById(R.id.chipFiction),
                view.findViewById(R.id.chipTechnology),
                view.findViewById(R.id.chipSelfHelp),
                view.findViewById(R.id.chipFinance),
                view.findViewById(R.id.chipIslamic)
        };
        for (int i = 0; i < chips.length; i++) {
            final int index = i;
            chips[i].setOnClickListener(v -> {
                selectedCategory = chipNames[index];
                updateChipStyles();
                applyFilter();
            });
        }

        db = new DBHelper(requireContext());
        session = new SessionManager(requireContext());
        allBooks = new ArrayList<>();
        displayedBooks = new ArrayList<>();
        adapter = new BookAdapter(requireContext(), displayedBooks, this);
        rvBooks.setLayoutManager(new LinearLayoutManager(requireContext()));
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
    }

    @Override
    public void onResume() {
        super.onResume();
        applyFilter(); // refresh the list when coming back (Lab 4 lifecycle)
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
            chips[i].setTextColor(ContextCompat.getColor(requireContext(),
                    selected ? R.color.ebook_white : R.color.ebook_primary));
        }
    }

    @Override
    public void onBookClick(Book book) {
        Intent intent = new Intent(requireContext(), BookDetailActivity.class);
        intent.putExtra("bookId", book.getId()); // Intent data passing (Lab 5/8)
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Book book) {
        boolean nowFavorite = db.toggleFavorite(session.getUserId(), book.getId());
        book.setFavorite(nowFavorite);
        adapter.notifyDataSetChanged();
        Toast.makeText(requireContext(),
                nowFavorite ? "Added to favorites" : "Removed from favorites",
                Toast.LENGTH_SHORT).show();
    }
}
