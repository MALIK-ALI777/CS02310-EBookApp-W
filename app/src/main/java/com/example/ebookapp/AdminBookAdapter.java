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

// Adapter for the admin book rows (item_book_admin.xml), used on Manage Books.
public class AdminBookAdapter extends RecyclerView.Adapter<AdminBookAdapter.AdminViewHolder> {

    public interface OnDeleteClickListener {
        void onDeleteClick(Book book);
        void onEditClick(Book book);
    }

    private final Context context;
    private final ArrayList<Book> books;
    private final OnDeleteClickListener listener;

    public AdminBookAdapter(Context context, ArrayList<Book> books, OnDeleteClickListener listener) {
        this.context = context;
        this.books = books;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AdminViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book_admin, parent, false);
        return new AdminViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminViewHolder holder, int position) {
        Book book = books.get(position);
        holder.tvAdminTitle.setText(book.getTitle());
        holder.tvAdminAuthorCat.setText(book.getAuthor() + " \u2022 " + book.getCategory());
        holder.coverBoxAdmin.setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(context, book.getCoverColorRes())));
        Glide.with(context)
                .load(book.getCoverUrl())
                .placeholder(R.drawable.ic_book)
                .error(R.drawable.ic_book)
                .into(holder.imgCoverAdmin);
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(book));
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(book));
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class AdminViewHolder extends RecyclerView.ViewHolder {
        FrameLayout coverBoxAdmin;
        ImageView imgCoverAdmin;
        TextView tvAdminTitle, tvAdminAuthorCat;
        ImageView btnDelete, btnEdit;

        AdminViewHolder(@NonNull View itemView) {
            super(itemView);
            coverBoxAdmin = itemView.findViewById(R.id.coverBoxAdmin);
            imgCoverAdmin = itemView.findViewById(R.id.imgCoverAdmin);
            tvAdminTitle = itemView.findViewById(R.id.tvAdminTitle);
            tvAdminAuthorCat = itemView.findViewById(R.id.tvAdminAuthorCat);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }
}
