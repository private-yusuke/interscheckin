package pub.yusuke.interscheckin.ui.main

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

internal val MainContract.VenuesState.displayedVenues: ImmutableList<MainContract.Venue>
    get() = when (this) {
        is MainContract.VenuesState.Idle -> venues
        is MainContract.VenuesState.Loading -> lastVenues
        is MainContract.VenuesState.Error -> persistentListOf()
    }

internal fun MainContract.VenuesState.selectedVenue(id: String?): MainContract.Venue? =
    displayedVenues.firstOrNull { it.id == id }
