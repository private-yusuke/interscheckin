package pub.yusuke.interscheckin.ui.splash

import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import pub.yusuke.interscheckin.navigation.InterscheckinScreens

class SplashViewModelTest {
    @Test
    fun firstLaunchOpensLocationAccessOnce() {
        val viewModel = splashViewModel(alreadyDisplayed = false)
        assertSame(InterscheckinScreens.LocationAccessAcquirement, viewModel.nextInterscheckinScreenStateFlow.value)

        viewModel.onNavigatedToAnotherScreen()
        assertNull(viewModel.nextInterscheckinScreenStateFlow.value)
    }

    @Test
    fun returningUserOpensMain() {
        val viewModel = splashViewModel(alreadyDisplayed = true)
        assertSame(InterscheckinScreens.Main, viewModel.nextInterscheckinScreenStateFlow.value)
    }

    private fun splashViewModel(alreadyDisplayed: Boolean) = SplashViewModel(
        object : SplashContract.Interactor {
            override fun locationAccessAcquirementScreenAlreadyNavigatedTo() = alreadyDisplayed
        },
    )
}
