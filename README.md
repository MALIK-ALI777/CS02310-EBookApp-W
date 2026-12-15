# E-Book App

A simple E-Book Android app built for the Mobile Application Development (MAD) course project.

- **Student:** Malik Ali Hassan (70149553)
- **Section:** W
- **Course:** Mobile Application Development, BS Software Engineering, University of Lahore
- **Stack:** Android Studio, Java, XML layouts, Material Components, SQLite (Empty Views Activity template, no Compose)

## Roles

- **User:** register, login, browse and search books, filter by category, view book details, read books, save favorites.
- **Admin:** login, add new books, remove books. Admin accounts are not created from the Register screen; the admin account is seeded into the database on first run.

### Admin login (for testing)

- Email: `hassanmalikali777@gmail.com`
- Password: `malik777`
- On the Login screen, select **Admin** before logging in.

Readers create their own account from the Register screen, then log in with **User** selected.

## What was built in each lab

### Lab 1: UI (XML only)

- Screens: Login, Register, Home, Book Details, Reader, Favorites, Manage Books (admin), Add Book (admin).
- Reusable item layouts for book cards and admin rows.
- Shared colors, vector icons, and shape drawables for chips, covers, search bar and tags.
- Book covers are a colored box with a book icon (no image files needed).

### Lab 2: Connectivity with Java

- `Book` model class and dummy book data (10 books across Fiction, Technology, Self-Help, Finance, Islamic).
- One Activity per screen, all registered in `AndroidManifest.xml`; Login is the launcher.
- Home, Favorites and Manage Books use `RecyclerView` with adapters instead of static cards.
- Navigation with Intents (book id passed as an extra), bottom navigation between Home and Favorites, back buttons, logout.

### Lab 3: Functionality

- Login validation: empty fields, email format, User/Admin role toggle, error messages.
- Register validation: empty fields, email format, password length, passwords must match.
- Session with SharedPreferences: the app remembers the logged-in user; Logout clears the session.
- Live search by title/author and category chip filtering on Home.
- Favorite heart toggle on book cards and on the Details screen; Favorites screen with saved count and an empty state.
- Reader controls: A-/A+ font size, night mode, Prev/Next paging with a page indicator.
- Admin: Add Book form validation and remove-book confirmation dialog.

### Lab 4: Database connectivity (SQLite)

- `DBHelper` extends `SQLiteOpenHelper` with three tables:
  - `users(id, name, email UNIQUE, password, role)` — role is `user` or `admin`
  - `books(id, title, author, category, pages, rating, description, content, cover_color)`
  - `favorites(user_id, book_id)` — favorites are saved per user
- On first run the database seeds the admin account and the 10 sample books.
- Login and Register work against the `users` table, and the selected role must match the account's role.
- All book lists are read from the database. Add Book inserts a row, Remove Book deletes the row (and its favorite rows), and favorites are stored in the `favorites` table.

## How to run

1. Open the project in Android Studio.
2. Let Gradle sync finish (it downloads the AndroidX and Material libraries).
3. Run the app on an emulator or a phone (minSdk 24).
4. Register as a reader, or log in as admin with the credentials above.

## Screenshots

Screenshots to be added here (Login, Home, Book Details, Reader, Favorites, Manage Books).

## Known limitations

- Passwords are stored as plain text in the local SQLite database. Hashing (for example SHA-256) was left out to keep the code simple for the course labs.
- Book covers are colored boxes with an icon, not real cover images.
- Reader paging splits the book text by paragraphs (two paragraphs per page).
