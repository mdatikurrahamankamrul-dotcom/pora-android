package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PoraAppUiJourneyTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun waitForHomeReady() {
        composeRule.mainClock.advanceTimeBy(1600)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("category_general_card")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    @Test
    fun homeDisplaysCategoriesAndLanguageSwitchUpdatesUi() {
        waitForHomeReady()

        composeRule.onNodeWithTag("category_general_card").assertIsDisplayed()
        composeRule.onNodeWithTag("category_madrasa_card").assertIsDisplayed()
        composeRule.onNodeWithText("সাধারণ শিক্ষা").assertIsDisplayed()

        // Switch language to English and wait for DataStore emission
        composeRule.onNodeWithTag("lang_en_pill").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("General Education")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("General Education").assertIsDisplayed()
        composeRule.onNodeWithText("Madrasa Education").assertIsDisplayed()
    }

    @Test
    fun browseGeneralEducationClassToLibraryAndBack() {
        waitForHomeReady()

        composeRule.onNodeWithTag("category_general_card").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("class_selection_list")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("class_selection_list")
            .performScrollToNode(hasTestTag("class_card_8"))
        composeRule.onNodeWithTag("class_card_8").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("library_search_input")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("book_card_gen_8_bn").assertIsDisplayed()

        // Filter via search
        composeRule.onNodeWithTag("library_search_input").performTextInput("English")
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("book_card_gen_8_en")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("book_card_gen_8_en").assertIsDisplayed()
    }

    @Test
    fun bottomNavigationSwitchesBetweenTabs() {
        waitForHomeReady()

        composeRule.onNodeWithTag("nav_downloads").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("downloads_tab_offline")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("downloads_tab_offline").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_info").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_profile").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("edit_profile_button")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("edit_profile_button").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("category_general_card")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("category_general_card").assertIsDisplayed()
    }
}
