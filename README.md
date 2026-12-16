# E-Book App

A simple E-Book Android app built for the Mobile Application Development
(CS02310) semester project. Readers register, browse and search books, read
them inside the app and save favorites. The admin manages the book library
with full CRUD (add, view, edit, delete). Everything is stored locally on
the phone in an SQLite database, so the app works fully offline except for
the online book cover images.

## Team

| Name | SAP ID | Section |
| --- | --- | --- |
| Malik Ali Hassan | 70149553 | W |
| Muhammad Mohsin | 70146131 | W |

- Course: CS02310 Mobile Application Development
- Instructor: Abdul Hanan
- University of Lahore

## Features

**Reader**
- Register and login with validation (name, email format, password length,
  confirm password)
- Animated splash screen and custom launcher icon
- Home screen with bottom navigation (Home, Favorites, Profile)
- Book list in a RecyclerView with CardView items and online covers (Glide)
- Live search by title/author and category filter chips
- Book details screen (cover, author, category, pages, rating, description)
- Reader screen with font size control, night mode and page navigation
- Favorites saved per user in SQLite
- Profile screen with reader settings, edit name and logout

**Admin**
- Separate admin login (seeded account, never created from Register)
- Manage Books list with book count
- Add Book with form validation
- Edit Book with a pre-filled form (update)
- Delete Book with a confirmation dialog

**Security**
- Passwords are never stored as plain text. Only the SHA-256 hash of the
  password is saved in SQLite, and login compares hashes.
- The admin account is seeded in the database on first run and cannot be
  created from the Register screen. Admin login credentials are provided
  at the demo.

## Database Design (SQLite)

One local database `ebook.db` with three tables:

| Table | Fields | Purpose |
| --- | --- | --- |
| `users` | id, name, email (unique), password (SHA-256 hash), role | Reader and admin accounts |
| `books` | id, title, author, category, pages, rating, description, content, cover_color, cover_url | The book library (10 sample books seeded on first run) |
| `favorites` | user_id, book_id | Which reader saved which book |

Login session and reader settings (default font size, night mode) are saved
in SharedPreferences.

## Tech Stack

- Java + XML layouts, Material components
- SQLite (`SQLiteOpenHelper`) for all data
- SharedPreferences for session and settings
- RecyclerView + CardView for lists
- Fragments + BottomNavigationView for the main screens
- Glide for online book cover images
- JUnit / Espresso / UiAutomator instrumented tests

## How to Run

1. Clone or download this repository.
2. Open the project folder in Android Studio.
3. Let Gradle sync finish, then run on an emulator or a phone
   (Android 7.0 / API 24 or above).
4. Register a reader account, or log in as admin with the credentials
   provided at the demo.

No extra setup or API keys are needed. Internet is only used to load the
book cover images; if a cover cannot load, a colored placeholder is shown.

## Project Structure

```
app/src/main/java/com/example/ebookapp/
  SplashActivity     animated splash, session check
  LoginActivity      user/admin login with validation
  RegisterActivity   reader registration with validation
  MainActivity       bottom navigation host
  HomeFragment       search, category filter, book list
  FavoritesFragment  saved books of the logged-in reader
  ProfileFragment    profile info, settings, edit name, logout
  BookDetailActivity book details, favorite toggle, read button
  ReaderActivity     reading screen, font/night/paging
  ManageBooksActivity admin book list
  AddBookActivity    admin add book form
  EditBookActivity   admin edit book form
  BookAdapter / AdminBookAdapter   RecyclerView adapters
  Book               book model class
  BookData           the 10 seeded sample books
  DBHelper           SQLite database (users, books, favorites)
  SessionManager     login session + reader settings
```

Screenshots of every screen are included in the project document and slides.
