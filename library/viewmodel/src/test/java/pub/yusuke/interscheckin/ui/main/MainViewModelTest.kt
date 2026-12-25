package pub.yusuke.interscheckin.ui.main

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import pub.yusuke.interscheckin.repositories.periodiclocationretrieval.PeriodicLocationRetrievalIntervalPreset
import pub.yusuke.interscheckin.repositories.periodiclocationretrieval.PeriodicLocationRetrievalPreferences
import pub.yusuke.interscheckin.ui.MainDispatcherRule

class MainViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun periodicUpdatesUseTheSelectedIntervalAndSkipTheSameFix() = runTest {
        val interactor = TestInteractor()
        val viewModel = MainViewModel(interactor)
        testScheduler.runCurrent()

        assertEquals(15L, interactor.requestedIntervalSeconds)
        assertEquals(
            MainContract.PeriodicLocationRetrievalState.Enabled(15),
            viewModel.periodicLocationRetrievalEnabledState.value,
        )
        assertEquals(1, interactor.venueRequests)
        assertSame(MainContract.SnackbarState.SkipUpdatingVenueList, viewModel.snackbarMessageState.value)
        val venues = (viewModel.venuesState.value as MainContract.VenuesState.Idle).venues
        assertEquals(listOf("near", "far"), venues.map { it.id })

        viewModel.onVibrationRequested()
        viewModel.checkIn(venues.first().id, "hello", isPrivate = true)
        assertEquals(1, interactor.vibrations)
        val checkin = (viewModel.checkinState.value as MainContract.CheckinState.Idle).lastCheckin
        assertEquals(MainContract.Checkin("near", "Station", "hello"), checkin)
    }

    @Test
    fun unavailableProviderDoesNotRequestLocationUpdates() = runTest {
        val interactor = TestInteractor(available = false)
        val viewModel = MainViewModel(interactor)
        testScheduler.runCurrent()

        assertSame(MainContract.LocationState.Unavailable, viewModel.locationState.value)
        assertSame(MainContract.SnackbarState.LocationProvidersNotAvailable, viewModel.snackbarMessageState.value)
        assertEquals(0L, interactor.requestedIntervalSeconds)
        assertEquals(0, interactor.venueRequests)
    }

    private class TestInteractor(private val available: Boolean = true) : MainContract.Interactor {
        private val fix = object : MainContract.Location {
            override val latitude = 35.0
            override val longitude = 139.0
            override val accuracy = 5f
        }
        var requestedIntervalSeconds = 0L
        var venueRequests = 0
        var vibrations = 0

        override fun locationProvidersAvailable() = available
        override fun preciseLocationAccessAvailable() = true
        override fun fetchDrivingModeFlow() = flowOf(true)
        override fun fetchPeriodicLocationRetrievalPreferencesFlow() = flowOf(
            PeriodicLocationRetrievalPreferences(true, PeriodicLocationRetrievalIntervalPreset.Medium),
        )

        override fun fetchLocationFlow(intervalSeconds: Long) = flowOf(fix, fix).also {
            requestedIntervalSeconds = intervalSeconds
        }

        override suspend fun fetchVenues(
            latitude: Double,
            longitude: Double,
            hacc: Double?,
            limit: Int?,
            query: String?,
        ): List<MainContract.Venue> {
            venueRequests++
            assertEquals("交差", query)
            assertEquals(fix.accuracy.toDouble(), hacc)
            return listOf(
                MainContract.Venue("far", "Park", "", 100, null),
                MainContract.Venue("near", "Station", "", 20, null),
            )
        }

        override suspend fun createCheckin(
            venueId: String,
            shout: String,
            latitude: Double,
            longitude: Double,
            isPrivate: Boolean,
        ): MainContract.Checkin {
            assertEquals(fix.latitude, latitude, 0.0)
            assertEquals(fix.longitude, longitude, 0.0)
            assertTrue(isPrivate)
            return MainContract.Checkin(venueId, "Station", shout)
        }

        override fun vibrate() {
            vibrations++
        }

        override suspend fun fetchLocation(): MainContract.Location = error("Expected periodic updates")
        override suspend fun enableDrivingMode(enabled: Boolean) = error("Unexpected driving mode change")
        override suspend fun enablePeriodicLocationRetrieval(enabled: Boolean) = error("Unexpected preference change")
    }
}
