# E-Book App

A complete E-Book Android app built for the Mobile Application Development
(CS02310) semester project. Readers register, browse and search books, read
them in the app and save favorites. The admin manages the book library with
full CRUD (create, read, update, delete) on a local SQLite database.

- **Team:** Malik Ali Hassan (70149553) and Muhammad Mohsin (70146131)
- **Section:** W
- **Instructor:** Abdul Hanan
- **Course:** Mobile Application Development (CS02310), BS Software Engineering,
  University of Lahore
- **GitHub:** https://github.com/MALIK-ALI777/EBookApp
- **Stack:** Android Studio, Java, XML layouts, Material Components,
  RecyclerView, CardView, Glide, SharedPreferences, SQLite
  (Empty Views Activity template, no Compose)

## Roles

- **User:** register, login, browse and search books, filter by category,
  view book details, read books, save favorites, profile and reader settings.
- **Admin:** login, add new books, edit books, remove books. Admin accounts
  are not created from the Register screen; the admin account is seeded into
  the database on first run.

### Admin login (for testing)

- Email: `hassanmalikali777@gmail.com`
- Password: `malik777`
- On the Login screen, select **Admin** before logging in.

Readers create their own account from the Register screen, then log in with
**User** selected.

## Main features

- Animated splash screen with app logo, custom launcher icon, wave background
- Sign Up and Login with validation, User/Admin role selection, logout
- Bottom Navigation with three fragments: Home, Favorites, Profile
- Home: live search, category chips, book list in RecyclerView with CardView
  items and online cover images loaded with Glide
- Book details with rating, pages, category and description
- Reader with A-/A+ font size, night mode and Prev/Next paging
- Favorites per user, with saved count and an empty-state message
- Profile screen with user info and reader settings (default font size,
  night mode) saved in SharedPreferences
- Admin Manage Books: add, edit (pre-filled form) and delete books with a
  confirmation dialog; a Toast confirms every operation
- Full CRUD on SQLite; data stays after the app is closed and reopened

## Lab coverage (Lab 1 to Lab 12)

| Lab | Topic | Where it is used in this app |
|---|---|---|
| Lab 1 & 2 | Java theory and concepts | `Book` model class with constructor, getters and setters; `ArrayList` of books; try-catch around database and number parsing |
| Lab 3 | Android Studio setup, first app | Proper project structure; XML layouts with TextView, EditText, Button; `findViewById`, `setOnClickListener`, Toast messages |
| Lab 4 | ImageView, Intent, lifecycle, Wave UI | Online cover images with Glide plus local icons; Intent navigation with back buttons; lists refreshed in `onResume`; wave background on the splash screen |
| Lab 5 | Splash, app icon, Intent data, SignUp/SignIn | Animated `SplashActivity`; custom book launcher icon; Sign Up and Login with validation; book id sent with `putExtra()` and read with `getIntExtra()` |
| Lab 6 | Bottom Navigation and Fragments | `BottomNavigationView` with vector icons; Home, Favorites and Profile fragments loaded through `FragmentManager` |
| Lab 7 | RecyclerView, ListView, ScrollView | Book lists in RecyclerView (model, Adapter, ViewHolder) with CardView items and item clicks; ScrollView on details, profile and forms |
| Lab 8 | Intent data passing, SharedPreferences | Selected book passed to Details, Reader and Edit screens by Intent; login session and reader settings saved in SharedPreferences |
| Lab 9 | Firebase Realtime Database | Coming in the Firebase stage |
| Lab 10 | Firebase Firestore setup and data | Coming in the Firebase stage |
| Lab 11 | Firebase Authentication | Coming in the Firebase stage |
| Lab 12 | Firebase Firestore CRUD | Coming in the Firebase stage |

## Database design (SQLite)

- `users(id, name, email UNIQUE, password, role)` — role is `user` or `admin`
- `books(id, title, author, category, pages, rating, description, content,
  cover_color, cover_url)`
- `favorites(user_id, book_id)` — favorites are saved per user

On first run the database seeds the admin account and 10 sample books
(Fiction, Technology, Self-Help, Finance, Islamic).

CRUD on books: Add Book inserts a row (Create), lists and details read rows
(Read), Edit Book updates a row from a pre-filled form (Update), and Remove
Book deletes the row and its favorite rows after an AlertDialog (Delete).

## How to run

1. Open the project in Android Studio.
2. Let Gradle sync finish (it downloads the AndroidX, Material and Glide
   libraries).
3. Run the app on an emulator or a phone (minSdk 24).
4. Register as a reader, or log in as admin with the credentials above.

## Screenshots

Screenshots to be added here (Splash, Login, Home, Book Details, Reader,
Favorites, Profile, Manage Books, Add/Edit Book).

## Known limitations

- Passwords are stored as plain text in the local SQLite database. Hashing
  (for example SHA-256) was left out to keep the code simple for the course.
- Reader paging splits the book text by paragraphs (two paragraphs per page).
- Firebase features (Labs 9-12) are added in the next stage.
