package pub.yusuke.interscheckin.ui.main

import androidx.window.core.layout.WindowSizeClass

internal sealed interface MainScreenType {
    data object Compact : MainScreenType
    data object PortraitMedium : MainScreenType
    data object Extra : MainScreenType
}

internal fun screenType(windowSizeClass: WindowSizeClass) = when {
    windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) ->
        MainScreenType.Extra
    windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND) ->
        MainScreenType.PortraitMedium
    else -> MainScreenType.Compact
}
