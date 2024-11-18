package org.examples.books_files.navigation

import androidx.navigation.NavHostController

class Navigator(
    private val navController: NavHostController
) {
    fun toTapes() {
        navController.navigate(TapesList) {
            launchSingleTop = true
        }
    }
}