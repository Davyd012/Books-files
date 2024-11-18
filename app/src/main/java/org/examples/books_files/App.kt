package org.examples.books_files

import android.app.Application
import android.content.Context
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.examples.books_files.di.DiContainerImpl

class App: Application() {
    companion object {
        lateinit var instance: App
            private set

        val diContainer = DiContainerImpl()

        var statusBarHeight: Dp = 0.dp
        var hasCutOut: Boolean = false

        val context: Context
            get() = instance.applicationContext
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}