package pub.yusuke.interscheckin.ui.main

import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.mockkStatic
import org.junit.Rule
import org.junit.Test
import pub.yusuke.interscheckin.MainActivity
import pub.yusuke.interscheckin.R
import pub.yusuke.interscheckin.repositories.locationaccessacquirementscreendisplayedonce.LocationAccessAcquirementScreenDisplayedOnceRepository
import javax.inject.Inject

@HiltAndroidTest
@SdkSuppress(minSdkVersion = Build.VERSION_CODES.P)
class MainActivityRecreationTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val compose = createEmptyComposeRule()

    @Inject
    lateinit var onboarding: LocationAccessAcquirementScreenDisplayedOnceRepository

    @Test
    fun selectedVenueSurvivesActivityRecreation() {
        hiltRule.inject()
        val wasDisplayed = onboarding.locationAccessAcquirementScreenDisplayedOnce
        try {
            onboarding.locationAccessAcquirementScreenDisplayedOnce = true
            mockkStatic("pub.yusuke.fusedlocationktx.LocationUtilsKt") {
                ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                    val venue = "Black Walnut Brewery"
                    val label = InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.main_venue_selected)
                    compose.waitUntil(timeoutMillis = 15_000) {
                        compose.onAllNodesWithText(venue, substring = true).fetchSemanticsNodes().isNotEmpty()
                    }
                    compose.onNodeWithText(venue, substring = true).performClick()
                    val selectedRow = hasText(venue, substring = true) and hasText(label)
                    compose.onNode(selectedRow).assertIsDisplayed()

                    scenario.recreate()

                    compose.onNode(selectedRow).assertIsDisplayed()
                    compose.onNodeWithContentDescription("Create a Checkin").assertIsEnabled()
                }
            }
        } finally {
            onboarding.locationAccessAcquirementScreenDisplayedOnce = wasDisplayed
        }
    }
}
