package com.example.ebookapp;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;

// Walks through every screen of the app on the emulator and saves a PNG
// screenshot of each one to the app's external files folder, so the
// project document and slides can use real screenshots.
@RunWith(AndroidJUnit4.class)
public class ScreenshotTest {

    private Context context;
    private UiDevice device;
    private File shotDir;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        shotDir = new File(context.getExternalFilesDir(null), "screenshots");
        if (!shotDir.exists()) {
            shotDir.mkdirs();
        }
        // Make sure the seeded admin + sample books exist.
        new DBHelper(context).getReadableDatabase();
    }

    private void shot(String name) throws Exception {
        Thread.sleep(1200);
        device.takeScreenshot(new File(shotDir, name + ".png"));
    }

    private Intent intentFor(Class<?> activity, int bookId) {
        Intent intent = new Intent(context, activity);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (bookId > 0) {
            intent.putExtra("bookId", bookId);
        }
        return intent;
    }

    @Test
    public void captureAllScreens() throws Exception {
        try (ActivityScenario<SplashActivity> s =
                     ActivityScenario.launch(intentFor(SplashActivity.class, -1))) {
            Thread.sleep(600);
            device.takeScreenshot(new File(shotDir, "01_splash.png"));
        }

        try (ActivityScenario<LoginActivity> s =
                     ActivityScenario.launch(intentFor(LoginActivity.class, -1))) {
            shot("02_login");
        }

        try (ActivityScenario<RegisterActivity> s =
                     ActivityScenario.launch(intentFor(RegisterActivity.class, -1))) {
            shot("03_register");
        }

        try (ActivityScenario<MainActivity> s =
                     ActivityScenario.launch(intentFor(MainActivity.class, -1))) {
            shot("04_home");
            onView(withId(R.id.nav_favorites)).perform(click());
            shot("07_favorites");
            onView(withId(R.id.nav_profile)).perform(click());
            shot("08_profile");
        }

        try (ActivityScenario<BookDetailActivity> s =
                     ActivityScenario.launch(intentFor(BookDetailActivity.class, 1))) {
            shot("05_book_detail");
        }

        try (ActivityScenario<ReaderActivity> s =
                     ActivityScenario.launch(intentFor(ReaderActivity.class, 1))) {
            shot("06_reader");
        }

        try (ActivityScenario<ManageBooksActivity> s =
                     ActivityScenario.launch(intentFor(ManageBooksActivity.class, -1))) {
            shot("09_manage_books");
        }

        try (ActivityScenario<AddBookActivity> s =
                     ActivityScenario.launch(intentFor(AddBookActivity.class, -1))) {
            shot("10_add_book");
        }

        try (ActivityScenario<EditBookActivity> s =
                     ActivityScenario.launch(intentFor(EditBookActivity.class, 1))) {
            shot("11_edit_book");
        }

        try (ActivityScenario<ReadersActivity> s =
                     ActivityScenario.launch(intentFor(ReadersActivity.class, -1))) {
            shot("12_readers");
        }

        try (ActivityScenario<FeedbackActivity> s =
                     ActivityScenario.launch(intentFor(FeedbackActivity.class, -1))) {
            shot("13_feedback");
        }
    }
}
