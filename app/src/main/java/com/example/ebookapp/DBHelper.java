package com.example.ebookapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;

// SQLite database for the app: users, books and per-user favorites.
// On first run it seeds one admin account and the sample books.
public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ebook.db";
    private static final int DATABASE_VERSION = 3;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "email TEXT UNIQUE, " +
                "password TEXT, " +
                "role TEXT)");

        db.execSQL("CREATE TABLE books (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "author TEXT, " +
                "category TEXT, " +
                "pages INTEGER, " +
                "rating REAL, " +
                "description TEXT, " +
                "content TEXT, " +
                "cover_color TEXT, " +
                "cover_url TEXT)");

        db.execSQL("CREATE TABLE favorites (" +
                "user_id INTEGER, " +
                "book_id INTEGER, " +
                "PRIMARY KEY (user_id, book_id))");

        // Seed the admin account. Admins are never created from Register.
        ContentValues admin = new ContentValues();
        admin.put("name", "Admin");
        admin.put("email", "hassanmalikali777@gmail.com");
        admin.put("password", hashPassword("malik777"));
        admin.put("role", "admin");
        db.insert("users", null, admin);

        // Seed the sample books.
        for (Book book : BookData.createBooks()) {
            db.insert("books", null, bookValues(book));
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Version 2 adds online cover images (Lab 4, Glide).
            db.execSQL("ALTER TABLE books ADD COLUMN cover_url TEXT");
            for (Book book : BookData.createBooks()) {
                ContentValues values = new ContentValues();
                values.put("cover_url", book.getCoverUrl());
                db.update("books", values, "title = ?", new String[]{book.getTitle()});
            }
        }
        if (oldVersion < 3) {
            // Version 3 stores passwords as SHA-256 hashes, not plain text.
            Cursor cursor = db.query("users", new String[]{"id", "password"},
                    null, null, null, null, null);
            while (cursor.moveToNext()) {
                ContentValues values = new ContentValues();
                values.put("password", hashPassword(cursor.getString(1)));
                db.update("users", values, "id = ?",
                        new String[]{String.valueOf(cursor.getInt(0))});
            }
            cursor.close();
        }
    }

    // Security: passwords are never stored as plain text. Only the
    // SHA-256 hash is saved, and login compares hashes.
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            return password;
        }
    }

    private ContentValues bookValues(Book book) {
        ContentValues values = new ContentValues();
        values.put("title", book.getTitle());
        values.put("author", book.getAuthor());
        values.put("category", book.getCategory());
        values.put("pages", book.getPages());
        values.put("rating", book.getRating());
        values.put("description", book.getDescription());
        values.put("content", book.getContent());
        values.put("cover_color", book.getCoverColor());
        values.put("cover_url", book.getCoverUrl());
        return values;
    }

    private Book bookFromCursor(Cursor cursor) {
        Book book = new Book(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("title")),
                cursor.getString(cursor.getColumnIndexOrThrow("author")),
                cursor.getString(cursor.getColumnIndexOrThrow("category")),
                cursor.getInt(cursor.getColumnIndexOrThrow("pages")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("rating")),
                cursor.getString(cursor.getColumnIndexOrThrow("description")),
                cursor.getString(cursor.getColumnIndexOrThrow("content")),
                cursor.getString(cursor.getColumnIndexOrThrow("cover_color")));
        int urlIndex = cursor.getColumnIndex("cover_url");
        if (urlIndex >= 0) book.setCoverUrl(cursor.getString(urlIndex));
        return book;
    }

    // ---------- Users ----------

    // Returns true if the user was created, false if the email already exists.
    public boolean registerUser(String name, String email, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password", hashPassword(password));
        values.put("role", "user");
        long result = db.insert("users", null, values);
        return result != -1;
    }

    // Returns the user's role ("user" or "admin"), or null if login fails.
    public String loginUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("users", new String[]{"role"},
                "email = ? AND password = ?",
                new String[]{email, hashPassword(password)}, null, null, null);
        String role = null;
        if (cursor.moveToFirst()) {
            role = cursor.getString(0);
        }
        cursor.close();
        return role;
    }

    public int getUserId(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("users", new String[]{"id"},
                "email = ?", new String[]{email}, null, null, null);
        int id = -1;
        if (cursor.moveToFirst()) {
            id = cursor.getInt(0);
        }
        cursor.close();
        return id;
    }

    public String getUserName(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("users", new String[]{"name"},
                "email = ?", new String[]{email}, null, null, null);
        String name = "";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();
        return name == null ? "" : name;
    }

    // Update operation: change the display name shown on the Profile tab.
    public void updateUserName(String email, String name) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        db.update("users", values, "email = ?", new String[]{email});
    }

    // ---------- Books ----------

    public ArrayList<Book> getAllBooks() {
        ArrayList<Book> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("books", null, null, null, null, null, "id ASC");
        while (cursor.moveToNext()) {
            list.add(bookFromCursor(cursor));
        }
        cursor.close();
        return list;
    }

    public Book getBookById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("books", null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        Book book = null;
        if (cursor.moveToFirst()) {
            book = bookFromCursor(cursor);
        }
        cursor.close();
        return book;
    }

    public long addBook(Book book) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert("books", null, bookValues(book));
    }

    // Update operation of CRUD: saves edited book fields back to SQLite.
    public int updateBook(Book book) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update("books", bookValues(book), "id = ?",
                new String[]{String.valueOf(book.getId())});
    }

    public void deleteBook(int bookId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("favorites", "book_id = ?", new String[]{String.valueOf(bookId)});
        db.delete("books", "id = ?", new String[]{String.valueOf(bookId)});
    }

    // ---------- Favorites ----------

    public boolean isFavorite(int userId, int bookId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("favorites", null,
                "user_id = ? AND book_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(bookId)},
                null, null, null);
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    // Adds the favorite if it is missing, removes it if it exists.
    // Returns the new state: true means the book is now a favorite.
    public boolean toggleFavorite(int userId, int bookId) {
        SQLiteDatabase db = getWritableDatabase();
        if (isFavorite(userId, bookId)) {
            db.delete("favorites", "user_id = ? AND book_id = ?",
                    new String[]{String.valueOf(userId), String.valueOf(bookId)});
            return false;
        } else {
            ContentValues values = new ContentValues();
            values.put("user_id", userId);
            values.put("book_id", bookId);
            db.insert("favorites", null, values);
            return true;
        }
    }

    public ArrayList<Book> getFavoriteBooks(int userId) {
        ArrayList<Book> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT books.* FROM books " +
                        "INNER JOIN favorites ON books.id = favorites.book_id " +
                        "WHERE favorites.user_id = ? ORDER BY books.id ASC",
                new String[]{String.valueOf(userId)});
        while (cursor.moveToNext()) {
            Book book = bookFromCursor(cursor);
            book.setFavorite(true);
            list.add(book);
        }
        cursor.close();
        return list;
    }
}
