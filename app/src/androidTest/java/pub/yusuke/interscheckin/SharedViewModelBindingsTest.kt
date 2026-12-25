package pub.yusuke.interscheckin

import android.os.Build
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.filters.SdkSuppress
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.mockkStatic
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import pub.yusuke.interscheckin.repositories.locationaccessacquirementscreendisplayedonce.LocationAccessAcquirementScreenDisplayedOnceRepository
import pub.yusuke.interscheckin.ui.credentialsettings.CredentialSettingsViewModel
import pub.yusuke.interscheckin.ui.histories.HistoriesViewModel
import pub.yusuke.interscheckin.ui.locationaccessacquirement.LocationAccessAcquirementViewModel
import pub.yusuke.interscheckin.ui.locationsettings.LocationSettingsViewModel
import pub.yusuke.interscheckin.ui.main.MainViewModel
import pub.yusuke.interscheckin.ui.resetsettings.ResetSettingsViewModel
import javax.inject.Inject

@HiltAndroidTest
@SdkSuppress(minSdkVersion = Build.VERSION_CODES.P)
class SharedViewModelBindingsTest {
    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var onboarding: LocationAccessAcquirementScreenDisplayedOnceRepository

    @Test
    fun activityFactoryCanCreateEverySharedViewModel() {
        hiltRule.inject()
        val wasDisplayed = onboarding.locationAccessAcquirementScreenDisplayedOnce
        try {
            onboarding.locationAccessAcquirementScreenDisplayedOnce = true
            mockkStatic("pub.yusuke.fusedlocationktx.LocationUtilsKt") {
                ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                    scenario.onActivity { assertSharedViewModels(ViewModelProvider(it)) }
                }
            }
        } finally {
            onboarding.locationAccessAcquirementScreenDisplayedOnce = wasDisplayed
        }
    }

    private fun assertSharedViewModels(provider: ViewModelProvider) {
        listOf(
            MainViewModel::class.java,
            HistoriesViewModel::class.java,
            CredentialSettingsViewModel::class.java,
            LocationAccessAcquirementViewModel::class.java,
            LocationSettingsViewModel::class.java,
            ResetSettingsViewModel::class.java,
        ).forEach { type ->
            assertEquals(type, provider[type].javaClass)
        }
    }
}
