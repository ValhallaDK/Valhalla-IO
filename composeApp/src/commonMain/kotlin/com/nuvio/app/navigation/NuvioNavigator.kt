package com.nuvio.app.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlin.reflect.KClass

internal class NuvioNavigator(
    private val backStack: NavBackStack<NavKey>,
    private val onExternalNavigate: ((AppRoute, launchSingleTop: Boolean) -> Unit)? = null,
    private val onExternalBack: (() -> Unit)? = null,
    private val onExternalReplace: ((AppRoute) -> Unit)? = null,
    private val onLocalNavigate: ((AppRoute?, AppRoute) -> Unit)? = null,
    private val onLocalPop: (() -> Unit)? = null,
    private val beforeNavigate: ((AppRoute) -> Unit)? = null,
) {
    val currentRoute: AppRoute?
        get() = backStack.lastOrNull() as? AppRoute

    val routes: List<AppRoute>
        get() = backStack.filterIsInstance<AppRoute>()

    fun navigate(route: AppRoute, options: NuvioNavigateOptions.() -> Unit = {}) {
        val resolvedOptions = NuvioNavigateOptions().apply(options)

        if (resolvedOptions.launchSingleTop && currentRoute == route) return

        val popUpToRoute = resolvedOptions.popUpToRoute
        if (popUpToRoute != null) {
            val targetIndex = backStack.indexOfLast { popUpToRoute.isInstance(it) }
            if (targetIndex >= 0) {
                if (
                    onExternalReplace != null &&
                    resolvedOptions.popUpToInclusive &&
                    targetIndex == backStack.lastIndex
                ) {
                    beforeNavigate?.invoke(route)
                    onExternalReplace(route)
                    return
                }

                val firstRemovedIndex = if (resolvedOptions.popUpToInclusive) targetIndex else targetIndex + 1
                if (firstRemovedIndex <= backStack.lastIndex) {
                    backStack.subList(firstRemovedIndex, backStack.size).clear()
                }
            }
        }

        if (resolvedOptions.launchSingleTop && currentRoute == route) return
        beforeNavigate?.invoke(route)
        if (onExternalNavigate != null) {
            onExternalNavigate.invoke(route, resolvedOptions.launchSingleTop)
        } else {
            onLocalNavigate?.invoke(currentRoute, route)
            backStack.add(route)
        }
    }

    /** Close playback. An explicit channel request opens its whole category in a fresh guide.
     * Without a channel (or via ordinary Back), preserve the existing guide viewport.
     */
    fun returnToLiveTvGuide(expectedPlayer: PlayerRoute, guideTitle: String, channelKey: String? = null) {
        if (currentRoute !== expectedPlayer) return
        val previous = routes.dropLast(1)
        if (!channelKey.isNullOrBlank()) {
            val guide = LiveTvGuideRoute(guideTitle, channelKey, expectedPlayer.launchId)
            if (previous.any { it is LiveTvGuideRoute }) {
                navigate(guide) { popUpTo<LiveTvGuideRoute> { inclusive = true } }
            } else {
                navigate(guide) { popUpTo<PlayerRoute> { inclusive = true } }
            }
            return
        }
        if (previous.lastOrNull() is LiveTvGuideRoute) {
            popBackStack(expectedPlayer)
            return
        }
        val existing = previous.filterIsInstance<LiveTvGuideRoute>().lastOrNull()
        if (existing != null) {
            navigate(existing) {
                popUpTo<LiveTvGuideRoute>()
                launchSingleTop = true
            }
        } else {
            // Played from the channel list, Home, etc.: replace the player, never stack a
            // guide on top of a playing source or reopen the player on the next Back.
            navigate(LiveTvGuideRoute(guideTitle)) {
                popUpTo<PlayerRoute> { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    fun popBackStack(expectedRoute: AppRoute? = null): Boolean {
        if (expectedRoute != null && currentRoute != expectedRoute) return false
        if (backStack.size > 1) {
            onLocalPop?.invoke()
            backStack.removeAt(backStack.lastIndex)
            return true
        }
        onExternalBack?.invoke()
        return onExternalBack != null
    }
}

internal class NuvioNavigateOptions {
    var launchSingleTop: Boolean = false
    internal var popUpToRoute: KClass<out AppRoute>? = null
    internal var popUpToInclusive: Boolean = false

    inline fun <reified T : AppRoute> popUpTo(noinline options: NuvioPopUpToOptions.() -> Unit = {}) {
        val resolved = NuvioPopUpToOptions().apply(options)
        popUpToRoute = T::class
        popUpToInclusive = resolved.inclusive
    }
}

internal class NuvioPopUpToOptions {
    var inclusive: Boolean = false
}
