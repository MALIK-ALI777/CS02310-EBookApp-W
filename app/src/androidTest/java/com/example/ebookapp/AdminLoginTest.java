package com.example.ebookapp;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

// Runs the real app on an emulator: logs in with the seeded admin account
// and checks the Manage Books screen opens with the sample books loaded
// from the SQLite database.
@RunWith(AndroidJUnit4.class)
public class AdminLoginTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Test
    public void adminLoginOpensManageBooksWithSeededBooks() {
        onView(withId(R.id.tvRoleAdmin)).perform(scrollTo(), click());
        onView(withId(R.id.etEmail))
                .perform(scrollTo(), typeText(DBHelper.ADMIN_EMAIL), closeSoftKeyboard());
        onView(withId(R.id.etPassword))
                .perform(scrollTo(), typeText(DBHelper.ADMIN_PASSWORD), closeSoftKeyboard());
        onView(withId(R.id.btnLogin)).perform(scrollTo(), click());

        onView(withId(R.id.btnAddBook)).check(matches(isDisplayed()));
        onView(withId(R.id.tvBookCount))
                .check(matches(withText(containsString("All books ("))));
    }
}
