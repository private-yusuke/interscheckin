package pub.yusuke.interscheckin.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pub.yusuke.interscheckin.ui.credentialsettings.CredentialSettingsContract
import pub.yusuke.interscheckin.ui.credentialsettings.CredentialSettingsViewModel
import pub.yusuke.interscheckin.ui.locationaccessacquirement.LocationAccessAcquirementContract
import pub.yusuke.interscheckin.ui.locationaccessacquirement.LocationAccessAcquirementViewModel
import pub.yusuke.interscheckin.ui.resetsettings.ResetSettingsContract
import pub.yusuke.interscheckin.ui.resetsettings.ResetSettingsViewModel

class SettingsViewModelsTest {
    @Test
    fun savedCredentialsAreExposedByTheirRespectiveFlows() = runTest {
        val token = MutableStateFlow("")
        val apiKey = MutableStateFlow("")
        val interactor = object : CredentialSettingsContract.Interactor {
            override fun fetchFoursquareOAuthTokenFlow() = token
            override fun fetchFoursquareApiKeyFlow() = apiKey

            override suspend fun setFoursquareOAuthToken(foursquareOAuthToken: String) {
                token.value = foursquareOAuthToken
            }

            override suspend fun setFoursquareApiKey(foursquareApiKey: String) {
                apiKey.value = foursquareApiKey
            }
        }
        val viewModel = CredentialSettingsViewModel(interactor)

        viewModel.saveSettings("test-token", "test-key")

        assertEquals("test-token", viewModel.foursquareOAuthTokenFlow.first())
        assertEquals("test-key", viewModel.foursquareApiKeyFlow.first())
    }

    @Test
    fun renderingLocationAccessRecordsTheVisit() {
        var displayed = false
        val interactor = object : LocationAccessAcquirementContract.Interactor {
            override fun setLocationAccessAcquirementScreenDisplayed() {
                displayed = true
            }
        }

        LocationAccessAcquirementViewModel(interactor).onScreenRendered()

        assertTrue(displayed)
    }

    @Test
    fun resetUsesTheInjectedInteractor() = runTest {
        var resets = 0
        val interactor = object : ResetSettingsContract.Interactor {
            override suspend fun resetCachedVenuesDatabase() {
                resets++
            }
        }

        ResetSettingsViewModel(interactor).resetCachedVenues()

        assertEquals(1, resets)
    }
}
