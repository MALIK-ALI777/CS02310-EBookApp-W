package com.example.ebookapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// Admin form to edit an existing book. The form opens pre-filled with the
// book's data (passed by Intent) and saves the changes to SQLite.
// This is the Update operation of CRUD.
public class EditBookActivity extends AppCompatActivity {

    private EditText etBookTitle, etBookAuthor, etBookCategory,
            etBookPages, etBookDescription, etBookContent;
    private Book book;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_book);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btnBack);
        etBookTitle = findViewById(R.id.etBookTitle);
        etBookAuthor = findViewById(R.id.etBookAuthor);
        etBookCategory = findViewById(R.id.etBookCategory);
        etBookPages = findViewById(R.id.etBookPages);
        etBookDescription = findViewById(R.id.etBookDescription);
        etBookContent = findViewById(R.id.etBookContent);
        Button btnUpdateBook = findViewById(R.id.btnUpdateBook);

        // Load the book that was passed from Manage Books.
        int bookId = getIntent().getIntExtra("bookId", -1);
        book = new DBHelper(this).getBookById(bookId);
        if (book == null) {
            Toast.makeText(this, "Book not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        etBookTitle.setText(book.getTitle());
        etBookAuthor.setText(book.getAuthor());
        etBookCategory.setText(book.getCategory());
        etBookPages.setText(String.valueOf(book.getPages()));
        etBookDescription.setText(book.getDescription());
        etBookContent.setText(book.getContent());

        btnBack.setOnClickListener(v -> finish());
        btnUpdateBook.setOnClickListener(v -> updateBook());
    }

    private void updateBook() {
        String title = etBookTitle.getText().toString().trim();
        String author = etBookAuthor.getText().toString().trim();
        String category = etBookCategory.getText().toString().trim();
        String pagesText = etBookPages.getText().toString().trim();
        String description = etBookDescription.getText().toString().trim();
        String content = etBookContent.getText().toString().trim();

        if (title.isEmpty()) { etBookTitle.setError("Title is required"); return; }
        if (author.isEmpty()) { etBookAuthor.setError("Author is required"); return; }
        if (category.isEmpty()) { etBookCategory.setError("Category is required"); return; }
        if (pagesText.isEmpty()) { etBookPages.setError("Pages are required"); return; }

        int pages;
        try {
            pages = Integer.parseInt(pagesText);
            if (pages <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            etBookPages.setError("Enter a valid number of pages");
            return;
        }

        if (description.isEmpty()) { etBookDescription.setError("Description is required"); return; }
        if (content.isEmpty()) { etBookContent.setError("Book text is required"); return; }

        book.setTitle(title);
        book.setAuthor(author);
        book.setCategory(category);
        book.setPages(pages);
        book.setDescription(description);
        book.setContent(content);

        try {
            new DBHelper(this).updateBook(book);
            Toast.makeText(this, "Book updated", Toast.LENGTH_SHORT).show();
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Could not update book", Toast.LENGTH_SHORT).show();
        }
    }
}
