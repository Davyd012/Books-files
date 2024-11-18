package org.examples.books_files.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import org.examples.books_files.di.DIContainer
import org.examples.books_files.features.home.HomeScreen
import org.examples.books_files.features.home.HomeViewModel
import org.examples.books_files.features.tapes_list.TapesListScreen
import org.examples.books_files.features.tapes_list.TapesListViewModel

@Composable
fun AppNavHost(
    diContainer: DIContainer,
    navController: NavHostController,
) {
    val navigator = Navigator(navController)
    NavHost(navController = navController, startDestination = Home) {
        composable<Home> {
            val vm = remember { HomeViewModel(tapesDao = diContainer.database.tapesDao()) }
            HomeScreen(vm, nav = navigator)
        }

        composable<TapesList> {
            val vm = remember { TapesListViewModel(tapesDao = diContainer.database.tapesDao()) }
            TapesListScreen(vm)
        }
    }
}
