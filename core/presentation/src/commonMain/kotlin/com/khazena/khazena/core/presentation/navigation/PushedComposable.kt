package com.khazena.khazena.core.presentation.navigation

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.runtime.Composable
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.khazena.khazena.core.designsystem.pushEnter
import com.khazena.khazena.core.designsystem.pushExit
import com.khazena.khazena.core.designsystem.pushPopEnter
import com.khazena.khazena.core.designsystem.pushPopExit

/** A screen pushed over another: slides in from the trailing edge, back reverses it. */
inline fun <reified T : Any> NavGraphBuilder.pushedComposable(noinline content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit) =
    composable<T>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
        content = content,
    )
