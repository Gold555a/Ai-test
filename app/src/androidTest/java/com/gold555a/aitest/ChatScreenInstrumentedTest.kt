package com.gold555a.aitest

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.ActivityTestRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.espresso.assertion.ViewAssertions.matches

@RunWith(AndroidJUnit4::class)
class ChatScreenInstrumentedTest {
    @get:Rule val activityRule = ActivityTestRule(MainActivity::class.java)

    @Test
    fun showsChatTitle() {
        onView(withText("AI Test")).check(matches(androidx.test.espresso.matcher.ViewMatchers.isDisplayed()))
    }

    @Test
    fun explainsOfflineModelSetupWithoutServerCredentials() {
        onView(withText("Локальный AI работает на устройстве. API-ключ и IP-адрес не нужны."))
            .check(matches(androidx.test.espresso.matcher.ViewMatchers.isDisplayed()))
        onView(withText("Скачать модель Gemma 3 1B (~555 МБ)"))
            .check(matches(androidx.test.espresso.matcher.ViewMatchers.isDisplayed()))
        onView(withText("Выбрать файл .task"))
            .check(matches(androidx.test.espresso.matcher.ViewMatchers.isDisplayed()))
    }
}
