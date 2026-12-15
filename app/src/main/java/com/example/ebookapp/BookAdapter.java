package com.example.ebookapp;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

// Adapter for the book cards (item_book.xml), used on Home and Favorites.
public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    public interface OnBookClickListener {
        void onBookClick(Book book);
        void onFavoriteClick(Book book);
    }

    private final Context context;
    private final ArrayList<Book> books;
    private final OnBookClickListener listener;

    public BookAdapter(Context context, ArrayList<Book> books, OnBookClickListener listener) {
        this.context = context;
        this.books = books;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);
        holder.tvBookTitle.setText(book.getTitle());
        holder.tvBookAuthor.setText(book.getAuthor());
        holder.tvBookCategory.setText(book.getCategory());
        holder.coverBox.setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(context, book.getCoverColorRes())));
        // Online cover image with Glide (Lab 4); colored box shows while loading.
        Glide.with(context)
                .load(book.getCoverUrl())
                .placeholder(R.drawable.ic_book)
                .error(R.drawable.ic_book)
                .into(holder.imgCover);
        holder.btnFav.setImageResource(book.isFavorite()
                ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);

        holder.itemView.setOnClickListener(v -> listener.onBookClick(book));
        holder.btnFav.setOnClickListener(v -> listener.onFavoriteClick(book));
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        FrameLayout coverBox;
        ImageView imgCover;
        TextView tvBookTitle, tvBookAuthor, tvBookCategory;
        ImageView btnFav;

        BookViewHolder(@NonNull View itemView) {
            super(itemView);
            coverBox = itemView.findViewById(R.id.coverBox);
            imgCover = itemView.findViewById(R.id.imgCover);
            tvBookTitle = itemView.findViewById(R.id.tvBookTitle);
            tvBookAuthor = itemView.findViewById(R.id.tvBookAuthor);
            tvBookCategory = itemView.findViewById(R.id.tvBookCategory);
            btnFav = itemView.findViewById(R.id.btnFav);
        }
    }
}
