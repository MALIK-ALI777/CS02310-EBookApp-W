package com.example.ebookapp;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiSelector;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;

// Walks through every screen of the app on the emulator and saves a PNG
// screenshot of each one into the additionalTestOutputDir folder, which
// AGP pulls back to the build machine before uninstalling the app, so the
// project document and slides can use real screenshots. Each screen is
// captured independently so one slow screen cannot block the rest.
@RunWith(AndroidJUnit4.class)
public class ScreenshotTest {

    private Context context;
    private UiDevice device;
    private File shotDir;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        // AGP pulls additionalTestOutputDir back to the build machine;
        // the external files folder would be deleted on uninstall.
        String outDir = InstrumentationRegistry.getArguments()
                .getString("additionalTestOutputDir");
        if (outDir != null && !outDir.isEmpty()) {
            shotDir = new File(outDir);
        } else {
            shotDir = new File(context.getExternalFilesDir(null), "screenshots");
        }
        if (!shotDir.exists()) {
            shotDir.mkdirs();
        }
        DBHelper db = new DBHelper(context);
        db.getReadableDatabase();
        // Demo reader so Home/Profile/Favorites show real data.
        db.registerUser("Malik Ali Hassan", "malik@example.com", "malik123");
        int userId = db.getUserId("malik@example.com");
        if (!db.isFavorite(userId, 1)) {
            db.toggleFavorite(userId, 1);
        }
        new SessionManager(context).saveSession(userId, "malik@example.com", "user");
    }

    private void open(Class<?> activity, int bookId) {
        Intent intent = new Intent(context, activity);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        if (bookId > 0) {
            intent.putExtra("bookId", bookId);
        }
        context.startActivity(intent);
    }

    private void shot(String name, long waitMs) {
        try {
            Thread.sleep(waitMs);
            device.takeScreenshot(new File(shotDir, name + ".png"));
        } catch (Exception ignored) {
        }
    }

    private void capture(String name, Class<?> activity, int bookId, long waitMs) {
        try {
            open(activity, bookId);
            shot(name, waitMs);
        } catch (Exception ignored) {
        }
    }

    private void tapText(String text) {
        try {
            UiObject item = device.findObject(new UiSelector().text(text));
            if (item.exists()) {
                item.click();
            }
        } catch (Exception ignored) {
        }
    }

    @Test(timeout = 240000)
    public void captureAllScreens() {
        capture("01_splash", SplashActivity.class, -1, 700);
        new SessionManager(context).clearSession();
        capture("02_login", LoginActivity.class, -1, 1500);
        capture("03_register", RegisterActivity.class, -1, 1500);
        DBHelper db2 = new DBHelper(context);
        new SessionManager(context).saveSession(
                db2.getUserId("malik@example.com"), "malik@example.com", "user");

        try {
            open(MainActivity.class, -1);
            shot("04_home", 2500);
            tapText("Favorites");
            shot("07_favorites", 1500);
            tapText("Profile");
            shot("08_profile", 2000);
        } catch (Exception ignored) {
        }

        capture("05_book_detail", BookDetailActivity.class, 1, 2500);
        capture("06_reader", ReaderActivity.class, 1, 2000);
        capture("09_manage_books", ManageBooksActivity.class, -1, 2500);
        capture("10_add_book", AddBookActivity.class, -1, 1500);
        capture("11_edit_book", EditBookActivity.class, 1, 2000);
        new SessionManager(context).clearSession();
    }
}
