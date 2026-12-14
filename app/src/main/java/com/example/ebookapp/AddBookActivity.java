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
        EditText etBookTitle = findViewById(R.id.etBookTitle);
        EditText etBookAuthor = findViewById(R.id.etBookAuthor);
        EditText etBookCategory = findViewById(R.id.etBookCategory);
        EditText etBookPages = findViewById(R.id.etBookPages);
        EditText etBookDescription = findViewById(R.id.etBookDescription);
        EditText etBookContent = findViewById(R.id.etBookContent);
        Button btnSaveBook = findViewById(R.id.btnSaveBook);

        btnBack.setOnClickListener(v -> finish());

        btnSaveBook.setOnClickListener(v -> {
            String title = etBookTitle.getText().toString().trim();
            String author = etBookAuthor.getText().toString().trim();
            String category = etBookCategory.getText().toString().trim();
            String description = etBookDescription.getText().toString().trim();
            String content = etBookContent.getText().toString().trim();

            int pages = 100;
            try {
                pages = Integer.parseInt(etBookPages.getText().toString().trim());
            } catch (NumberFormatException e) {
                pages = 100;
            }

            String[] colors = {"orange", "blue", "green", "red", "purple"};
            String color = colors[BookData.books.size() % colors.length];

            Book book = new Book(BookData.nextId(), title, author, category, pages,
                    4.5, description, content, color);
            BookData.books.add(book);
            Toast.makeText(this, "Book added", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
