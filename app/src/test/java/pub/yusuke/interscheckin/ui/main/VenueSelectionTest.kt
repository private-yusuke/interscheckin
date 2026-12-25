package pub.yusuke.interscheckin.ui.main

import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class VenueSelectionTest {
    private val venue = MainContract.Venue("selected", "Station", "Transit", 10, null)
    private val other = venue.copy(id = "other")

    @Test
    fun restoredIdResolvesToTheLatestVenueAfterReordering() {
        val updated = venue.copy(distance = 25)
        val refreshed = MainContract.VenuesState.Idle(persistentListOf(other, updated))

        assertSame(updated, refreshed.selectedVenue(venue.id))
    }

    @Test
    fun refreshKeepsSelectionInThePreviousList() {
        val loading = MainContract.VenuesState.Loading(persistentListOf(venue, other))

        assertSame(venue, loading.selectedVenue(venue.id))
        assertNull(loading.selectedVenue(null))
    }

    @Test
    fun missingVenueCannotBeReplacedByAnotherWithTheSameName() {
        val refreshed = MainContract.VenuesState.Idle(persistentListOf(other))

        assertNull(refreshed.selectedVenue(venue.id))
        assertNull(MainContract.VenuesState.Loading(persistentListOf()).selectedVenue(venue.id))
        assertNull(MainContract.VenuesState.Error(IllegalStateException()).selectedVenue(venue.id))
    }
}
