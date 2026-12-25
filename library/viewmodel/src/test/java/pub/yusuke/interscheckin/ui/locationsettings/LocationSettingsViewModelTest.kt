package pub.yusuke.interscheckin.ui.locationsettings

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import pub.yusuke.interscheckin.repositories.periodiclocationretrieval.PeriodicLocationRetrievalIntervalPreset
import pub.yusuke.interscheckin.repositories.periodiclocationretrieval.PeriodicLocationRetrievalPreferences
import pub.yusuke.interscheckin.repositories.periodiclocationretrieval.PeriodicLocationRetrievalRepository
import pub.yusuke.interscheckin.ui.MainDispatcherRule

class LocationSettingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun existingPresetNamesRetainTheirIntervalsInSeconds() {
        val intervals = PeriodicLocationRetrievalIntervalPreset.entries.associate { it.name to it.intervalSeconds }
        assertEquals(mapOf("High" to 10L, "Medium" to 15L, "Low" to 30L), intervals)
    }

    @Test
    fun changesRoundTripThroughTheSharedRepositoryPreset() = runTest {
        val repository = TestRepository()
        val interactor = LocationSettingsInteractor(repository)
        val viewModel = LocationSettingsViewModel(interactor)
        testScheduler.runCurrent()
        assertEquals(
            LocationSettingsContract.ScreenState.Idle(false, PeriodicLocationRetrievalIntervalPreset.Medium),
            viewModel.screenStateFlow.value,
        )

        viewModel.setPeriodicLocationRetrievalEnabled(true)
        viewModel.setPeriodicLocationRetrievalPreset(PeriodicLocationRetrievalIntervalPreset.Low)
        testScheduler.runCurrent()

        val restored = LocationSettingsViewModel(interactor)
        testScheduler.runCurrent()
        assertEquals(
            LocationSettingsContract.ScreenState.Idle(true, PeriodicLocationRetrievalIntervalPreset.Low),
            restored.screenStateFlow.value,
        )
        assertEquals(restored.screenStateFlow.value, viewModel.screenStateFlow.value)
    }

    private class TestRepository : PeriodicLocationRetrievalRepository {
        override val periodicLocationRetrievalPreferencesFlow = MutableStateFlow(
            PeriodicLocationRetrievalPreferences(false, PeriodicLocationRetrievalIntervalPreset.Medium),
        )

        override suspend fun enablePeriodicLocationRetrieval(enabled: Boolean) {
            periodicLocationRetrievalPreferencesFlow.value = fetchInitialPreferences().copy(enabled = enabled)
        }

        override suspend fun setIntervalPreset(preset: PeriodicLocationRetrievalIntervalPreset) {
            periodicLocationRetrievalPreferencesFlow.value = fetchInitialPreferences().copy(intervalPreset = preset)
        }

        override suspend fun fetchInitialPreferences() = periodicLocationRetrievalPreferencesFlow.value
    }
}
