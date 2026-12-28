package com.nuvio.app.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class ReturnToLiveTvGuideTest {
    @Test
    fun existingGuideIsReusedRatherThanRecreated() {
        val guide = LiveTvGuideRoute("TV-guide")
        val player = PlayerRoute(1, "DR1")
        val stack = NavBackStack<NavKey>(TabsRoute, guide, player)
        NuvioNavigator(stack).returnToLiveTvGuide(player, "TV-guide")
        assertEquals(listOf<NavKey>(TabsRoute, guide), stack.toList())
        assertSame(guide, stack.last())
    }

    @Test
    fun playingFromChannelListReplacesPlayerWithGuide() {
        val player = PlayerRoute(2, "DR2")
        val stack = NavBackStack<NavKey>(TabsRoute, player)
        val navigator = NuvioNavigator(stack)
        navigator.returnToLiveTvGuide(player, "TV-guide")
        assertEquals(listOf<NavKey>(TabsRoute, LiveTvGuideRoute("TV-guide")), stack.toList())
        navigator.popBackStack()
        assertEquals(listOf<NavKey>(TabsRoute), stack.toList())
    }

    @Test
    fun anExistingGuideDeeperInStackIsReused() {
        val guide = LiveTvGuideRoute("TV-guide")
        val detail = DetailRoute("movie", "test")
        val player = PlayerRoute(3, "DR1")
        val stack = NavBackStack<NavKey>(TabsRoute, guide, detail, player)
        NuvioNavigator(stack).returnToLiveTvGuide(player, "TV-guide")
        assertEquals(listOf<NavKey>(TabsRoute, guide), stack.toList())
        assertSame(guide, stack.last())
    }

    @Test
    fun stalePlayerCallbacksCannotChangeNavigation() {
        val old = PlayerRoute(4, "Old")
        val current = PlayerRoute(5, "Current")
        val stack = NavBackStack<NavKey>(TabsRoute, current)
        NuvioNavigator(stack).returnToLiveTvGuide(old, "TV-guide")
        assertEquals(listOf<NavKey>(TabsRoute, current), stack.toList())
    }
}
