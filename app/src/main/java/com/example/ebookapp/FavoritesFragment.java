package com.example.ebookapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

// Favorites tab (Lab 6 fragment): only the books marked as favorite.
public class FavoritesFragment extends Fragment implements BookAdapter.OnBookClickListener {

    private BookAdapter adapter;
    private ArrayList<Book> favoriteBooks;
    private TextView tvFavCount;
    private LinearLayout layoutEmpty;
    private RecyclerView rvFavorites;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvFavCount = view.findViewById(R.id.tvFavCount);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
        rvFavorites = view.findViewById(R.id.rvFavorites);

        favoriteBooks = new ArrayList<>();
        adapter = new BookAdapter(requireContext(), favoriteBooks, this);
        rvFavorites.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvFavorites.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        if (adapter == null) return;
        favoriteBooks.clear();
        DBHelper db = new DBHelper(requireContext());
        int userId = new SessionManager(requireContext()).getUserId();
        favoriteBooks.addAll(db.getFavoriteBooks(userId));
        adapter.notifyDataSetChanged();
        tvFavCount.setText(favoriteBooks.size()
                + (favoriteBooks.size() == 1 ? " book saved" : " books saved"));
        layoutEmpty.setVisibility(favoriteBooks.isEmpty() ? View.VISIBLE : View.GONE);
        rvFavorites.setVisibility(favoriteBooks.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onBookClick(Book book) {
        Intent intent = new Intent(requireContext(), BookDetailActivity.class);
        intent.putExtra("bookId", book.getId());
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Book book) {
        DBHelper db = new DBHelper(requireContext());
        db.toggleFavorite(new SessionManager(requireContext()).getUserId(), book.getId());
        Toast.makeText(requireContext(), "Removed from favorites", Toast.LENGTH_SHORT).show();
        loadFavorites();
    }
}
