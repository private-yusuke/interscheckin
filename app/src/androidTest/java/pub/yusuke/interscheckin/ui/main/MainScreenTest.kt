package pub.yusuke.interscheckin.ui.main

import android.os.Build
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.test.platform.app.InstrumentationRegistry
import com.google.android.gms.location.FusedLocationProviderClient
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit4.MockKRule
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.collections.immutable.toImmutableList
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import pub.yusuke.interscheckin.R
import pub.yusuke.interscheckin.ui.main.util.MainScreenTestData
import javax.inject.Inject

@HiltAndroidTest
class MainScreenTest {
    val mockkRule = MockKRule(this)
    val hiltRule = HiltAndroidRule(this)
    val composeTestRule = createComposeRule()

    @get:Rule
    val uiTestRule = RuleChain
        .outerRule(mockkRule)
        .around(hiltRule)
        .around(composeTestRule)

    @Inject
    lateinit var vm: MainContract.ViewModel

    @MockK
    lateinit var navController: NavController

    @Inject
    lateinit var fusedLocationProviderClient: FusedLocationProviderClient

    private val venues = List(40) { index ->
        MainScreenTestData.venue.copy(id = "id-$index", name = "Venue $index", distance = 500L + index, icon = null)
    }.toImmutableList()
    private val closerVenues = List(10) { index ->
        MainScreenTestData.venue.copy(id = "near-$index", name = "Nearby $index", distance = 1L + index, icon = null)
    }
    private val refreshedState = MainContract.VenuesState.Idle((closerVenues + venues).toImmutableList())

    /**
     * See also [FakeMainViewModelModule] for initial setup
     */
    @Before
    fun init() {
        /*
         * io.mockk.proxy.MockKAgentException: Mocking static is supported starting from Android P
         */
        Assume.assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)

        /*
         * To mock `suspend fun FusedLocationProviderClient.currentLocation()`,
         * calling `mockkStatic` is required.
         * See https://mockk.io/#extension-functions
         */
        mockkStatic("pub.yusuke.fusedlocationktx.LocationUtilsKt")
        hiltRule.inject()
    }

    @After
    fun deinit() {
        unmockkStatic("pub.yusuke.fusedlocationktx.LocationUtilsKt")
    }

    @Test
    fun verifyCheckinButtonDisabledWhileUpdatingVenuesList() {
        // when (both the location and the venues not loaded yet)
        every { vm.locationState } returns mutableStateOf(MainScreenTestData.locationStateLoading)
        every { vm.venuesState } returns mutableStateOf(MainScreenTestData.venuesStateLoading)

        composeTestRule.setContent {
            MainScreen(
                viewModel = vm,
                navController = navController,
            )
        }

        // then
        composeTestRule
            .onNodeWithContentDescription("Create a Checkin")
            .assertIsNotEnabled()
    }

    @Test
    fun verifyCheckinButtonEnabledAfterUpdatingVenuesList() {
        composeTestRule.setContent {
            MainScreen(
                viewModel = vm,
                navController = navController,
            )
        }

        // when
        composeTestRule
            .onNodeWithText("test categories")
            .performClick()

        // then
        composeTestRule
            .onNodeWithContentDescription("Create a Checkin")
            .assertIsEnabled()
    }

    @Test
    fun refreshAtTopShowsTheClosestNewVenueFirst() {
        val state = mutableStateOf<MainContract.VenuesState>(MainContract.VenuesState.Idle(venues))
        every { vm.venuesState } returns state
        composeTestRule.setContent { MainScreen(navController = navController, viewModel = vm) }
        val first = composeTestRule.onNodeWithText("Venue 0 (500 m)").assertIsDisplayed()
        val originalTop = first.getUnclippedBoundsInRoot().top

        state.value = MainContract.VenuesState.Loading(venues)
        first.assertIsDisplayed()
        state.value = refreshedState

        val closest = composeTestRule.onNodeWithText("Nearby 0 (1 m)").assertIsDisplayed()
        assertEquals(originalTop, closest.getUnclippedBoundsInRoot().top)
    }

    @Test
    fun refreshPreservesAPartiallyScrolledFirstVenue() {
        val state = mutableStateOf<MainContract.VenuesState>(MainContract.VenuesState.Idle(venues))
        every { vm.venuesState } returns state
        composeTestRule.setContent { MainScreen(navController = navController, viewModel = vm) }
        val first = composeTestRule.onNodeWithText("Venue 0 (500 m)")
        val originalTop = first.getUnclippedBoundsInRoot().top

        state.value = MainContract.VenuesState.Loading(venues)
        composeTestRule.onNode(hasScrollToIndexAction()).performSemanticsAction(SemanticsActions.ScrollBy) { scrollBy ->
            assertTrue(scrollBy(0f, 24f))
        }
        val scrolledTop = first.assertIsDisplayed().getUnclippedBoundsInRoot().top
        assertTrue(scrolledTop < originalTop)

        state.value = refreshedState
        assertEquals(scrolledTop, first.assertIsDisplayed().getUnclippedBoundsInRoot().top)
    }

    @Test
    fun selectedVenueStaysVisibleAcrossPortraitAndLandscapeRestoration() {
        val state = mutableStateOf<MainContract.VenuesState>(MainContract.VenuesState.Idle(venues))
        every { vm.venuesState } returns state

        val restoration = StateRestorationTester(composeTestRule)
        val portrait = DpSize(400.dp, 800.dp)
        var size = portrait
        restoration.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(size)) {
                MainScreen(navController = navController, viewModel = vm)
            }
        }
        val list = composeTestRule.onNode(hasScrollToIndexAction())
        list.performScrollToIndex(20)
        composeTestRule.onNodeWithText("Venue 20 (520 m)").performClick()

        val selectedLabel = InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.main_venue_selected)
        val selectedRow = hasText("Venue 20 (520 m)") and hasText(selectedLabel)
        list.onChildren().onFirst().assert(selectedRow).assertIsDisplayed()
        state.value = refreshedState
        list.onChildren().onFirst().assert(selectedRow).assertIsDisplayed()
        for (newSize in listOf(DpSize(800.dp, 400.dp), portrait)) {
            size = newSize
            restoration.emulateSavedInstanceStateRestore()
            list.onChildren().onFirst().assert(selectedRow).assertIsDisplayed()
            composeTestRule.onNodeWithContentDescription("Create a Checkin").assertIsEnabled()
        }

        composeTestRule.onNodeWithContentDescription("Create a Checkin").performClick()
        composeTestRule.waitForIdle()
        coVerify(exactly = 1) { vm.checkIn("id-20", "", false) }
    }

    @Test
    fun restoredSelectionUsesTheSameIdWhenVenuesReload() {
        val venue = MainScreenTestData.venue
        val other = venue.copy(id = "other", distance = 2)
        val state = mutableStateOf<MainContract.VenuesState>(
            MainContract.VenuesState.Idle(listOf(venue, other).toImmutableList()),
        )
        every { vm.venuesState } returns state
        val restoration = StateRestorationTester(composeTestRule)
        restoration.setContent { MainScreen(navController = navController, viewModel = vm) }
        composeTestRule.onNodeWithContentDescription("Create a Checkin").assertIsNotEnabled()
        composeTestRule.onNodeWithText("test venue (1 m)").performClick()

        state.value = MainScreenTestData.venuesStateLoading
        restoration.emulateSavedInstanceStateRestore()
        composeTestRule.onNodeWithContentDescription("Create a Checkin").assertIsEnabled()
        state.value = MainContract.VenuesState.Idle(listOf(other).toImmutableList())
        composeTestRule.onNodeWithContentDescription("Create a Checkin").assertIsNotEnabled()

        state.value = MainContract.VenuesState.Idle(listOf(other, venue.copy(distance = 9)).toImmutableList())
        composeTestRule.onNodeWithContentDescription("Create a Checkin").assertIsEnabled().performClick()
        composeTestRule.waitForIdle()
        coVerify(exactly = 1) { vm.checkIn(venue.id, "", false) }
    }

    @Test
    fun verifyShoutConsumedAfterCreatingCheckinByClickingButton() {
        composeTestRule.setContent {
            MainScreen(
                viewModel = vm,
                navController = navController,
            )
        }

        // given
        val shout = "shout test"
        composeTestRule
            .onNodeWithContentDescription("TextField for shout")
            .performTextInput(shout)

        // when
        composeTestRule
            .onNodeWithText("test categories")
            .performClick()
        composeTestRule
            .onNodeWithContentDescription("Create a Checkin")
            .performClick()
        composeTestRule.waitUntil {
            vm.checkinState.value is MainContract.CheckinState.Idle
        }

        // then
        assert(
            composeTestRule
                .onNodeWithContentDescription("TextField for shout")
                .fetchSemanticsNode()
                .config[SemanticsProperties.EditableText]
                .text
                .isEmpty(),
        )
        val checkin = (vm.checkinState.value as MainContract.CheckinState.Idle).lastCheckin
        assert(checkin.shout == shout)
    }

    @Test
    fun verifyShoutConsumedAfterCreatingCheckinByLongClick() {
        composeTestRule.setContent {
            MainScreen(
                viewModel = vm,
                navController = navController,
            )
        }

        // given
        val shout = "shout test"
        composeTestRule
            .onNodeWithContentDescription("TextField for shout")
            .performTextInput(shout)

        // when
        composeTestRule
            .onNodeWithText("test venue", substring = true)
            .performTouchInput {
                longClick()
            }
        composeTestRule.waitUntil {
            vm.checkinState.value is MainContract.CheckinState.Idle
        }

        // then
        assert(
            composeTestRule
                .onNodeWithContentDescription("TextField for shout")
                .fetchSemanticsNode()
                .config[SemanticsProperties.EditableText]
                .text
                .isEmpty(),
        )
        val checkin = (vm.checkinState.value as MainContract.CheckinState.Idle).lastCheckin
        assert(checkin.shout == shout)
    }

    @Test
    fun verifyCreatingCheckinWithLongClickWhileUpdatingVenuesList() {
        // when (both the location and the venues are loading)
        every { vm.locationState } returns mutableStateOf(MainScreenTestData.locationStateLoading)
        every { vm.venuesState } returns mutableStateOf(MainScreenTestData.venuesStateLoading)

        composeTestRule.setContent {
            MainScreen(
                viewModel = vm,
                navController = navController,
            )
        }

        // given
        val shout = "shout test"
        composeTestRule
            .onNodeWithContentDescription("TextField for shout")
            .performTextInput(shout)

        // when
        composeTestRule
            .onNodeWithText("test venue", substring = true)
            .performTouchInput {
                longClick()
            }
        composeTestRule.waitUntil {
            vm.checkinState.value is MainContract.CheckinState.Idle
        }

        // then
        coVerify { vm.checkIn(MainScreenTestData.venue.id, shout) }
    }
}
