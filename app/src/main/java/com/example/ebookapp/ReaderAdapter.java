package com.example.ebookapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

// Adapter for the Readers list: each row is a user profile from Firestore
// (name, email, phone).
public class ReaderAdapter extends RecyclerView.Adapter<ReaderAdapter.ReaderViewHolder> {

    private final List<String[]> readers = new ArrayList<>();

    public void setReaders(List<String[]> newReaders) {
        readers.clear();
        readers.addAll(newReaders);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReaderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reader, parent, false);
        return new ReaderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReaderViewHolder holder, int position) {
        String[] reader = readers.get(position);
        holder.tvName.setText(reader[0] == null ? "Reader" : reader[0]);
        holder.tvEmail.setText(reader[1] == null ? "" : reader[1]);
        holder.tvPhone.setText(reader[2] == null || reader[2].isEmpty()
                ? "Phone not added" : reader[2]);
    }

    @Override
    public int getItemCount() {
        return readers.size();
    }

    static class ReaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvPhone;

        ReaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvReaderName);
            tvEmail = itemView.findViewById(R.id.tvReaderEmail);
            tvPhone = itemView.findViewById(R.id.tvReaderPhone);
        }
    }
}
