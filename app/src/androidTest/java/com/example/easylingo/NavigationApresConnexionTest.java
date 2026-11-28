package com.example.easylingo;

// Projet EasyLingo — Test du retour après connexion. Responsable : Kaoutar El-Houssaini.

import android.app.Activity;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBackUnconditionally;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

@RunWith(AndroidJUnit4.class)
public class NavigationApresConnexionTest {
    @Test
    public void retourAndroidNeRouvrePasLaConnexion() {
        try (ActivityScenario<AuthentificationActivity> scenario =
                     ActivityScenario.launch(AuthentificationActivity.class)) {
            onView(withId(R.id.email_field)).perform(replaceText("kaoutar@example.com"));
            onView(withId(R.id.password_field)).perform(
                    replaceText("mot-de-passe"), closeSoftKeyboard());
            onView(withId(R.id.sign_in)).perform(click());
            onView(withId(R.id.language_spinner)).check(matches(isDisplayed()));

            pressBackUnconditionally();

            assertEquals(Lifecycle.State.DESTROYED, scenario.getState());
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                for (Activity activity : ActivityLifecycleMonitorRegistry.getInstance()
                        .getActivitiesInStage(Stage.RESUMED)) {
                    assertFalse(activity instanceof AuthentificationActivity);
                    assertFalse(activity instanceof ChoixLangueActivity);
                }
            });
        }
    }
}
