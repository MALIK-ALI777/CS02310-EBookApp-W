package com.example.ebookapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

// Admin home: list of all books, add a new book, remove a book.
public class ManageBooksActivity extends AppCompatActivity
        implements AdminBookAdapter.OnDeleteClickListener {

    private AdminBookAdapter adapter;
    private DBHelper db;
    private java.util.ArrayList<Book> adminBooks;
    private TextView tvBookCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_manage_books);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btnBack);
        TextView tvLogout = findViewById(R.id.tvLogout);
        Button btnAddBook = findViewById(R.id.btnAddBook);
        tvBookCount = findViewById(R.id.tvBookCount);
        RecyclerView rvAdminBooks = findViewById(R.id.rvAdminBooks);

        db = new DBHelper(this);
        adminBooks = db.getAllBooks();
        adapter = new AdminBookAdapter(this, adminBooks, this);
        rvAdminBooks.setLayoutManager(new LinearLayoutManager(this));
        rvAdminBooks.setAdapter(adapter);
        updateCount();

        btnBack.setOnClickListener(v -> finish());
        btnAddBook.setOnClickListener(v ->
                startActivity(new Intent(ManageBooksActivity.this, AddBookActivity.class)));

        tvLogout.setOnClickListener(v -> {
            try { com.google.firebase.auth.FirebaseAuth.getInstance().signOut(); } catch (Exception ignored) {}
            new SessionManager(this).clearSession();
            Intent intent = new Intent(ManageBooksActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            adminBooks.clear();
            adminBooks.addAll(db.getAllBooks());
            adapter.notifyDataSetChanged();
            updateCount();
        }
    }

    private void updateCount() {
        tvBookCount.setText("All books (" + adminBooks.size() + ")");
    }

    @Override
    public void onEditClick(Book book) {
        Intent intent = new Intent(ManageBooksActivity.this, EditBookActivity.class);
        intent.putExtra("bookId", book.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Book book) {
        new AlertDialog.Builder(this)
                .setTitle("Remove book")
                .setMessage("Are you sure you want to remove \"" + book.getTitle() + "\"?")
                .setPositiveButton("Remove", (dialog, which) -> {
                    db.deleteBook(book.getId());
                    adminBooks.remove(book);
                    adapter.notifyDataSetChanged();
                    updateCount();
                    Toast.makeText(this, "Book removed", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
