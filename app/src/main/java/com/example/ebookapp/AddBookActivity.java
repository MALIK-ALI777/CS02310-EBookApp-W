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

// Admin form to add a new book to the list.
public class AddBookActivity extends AppCompatActivity {

    private EditText etBookTitle, etBookAuthor, etBookCategory,
            etBookPages, etBookDescription, etBookContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_book);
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
        Button btnSaveBook = findViewById(R.id.btnSaveBook);

        btnBack.setOnClickListener(v -> finish());
        btnSaveBook.setOnClickListener(v -> saveBook());
    }

    private void saveBook() {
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

        DBHelper db = new DBHelper(this);
        String[] colors = {"orange", "blue", "green", "red", "purple"};
        String color = colors[db.getAllBooks().size() % colors.length];

        Book book = new Book(0, title, author, category, pages,
                4.5, description, content, color);
        db.addBook(book);
        Toast.makeText(this, "Book added", Toast.LENGTH_SHORT).show();
        finish();
    }
}
