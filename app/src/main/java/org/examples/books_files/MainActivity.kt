package org.examples.books_files

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.compose.rememberNavController
import org.examples.books_files.navigation.AppNavHost
import org.examples.books_files.ui.theme.VGRBibleTheme

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.S)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestStoragePermissions()


        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Check API version for handling different methods
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // For Android 11 and above
            window.attributes.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)

            insetsController.apply {
//                hide(WindowInsetsCompat.Type.navigationBars())
//                hide(WindowInsetsCompat.Type.statusBars())
                hide(WindowInsetsCompat.Type.systemBars())
                systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            // For below Android 11
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                    WindowManager.LayoutParams.FLAG_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        }

        setContent {
            VGRBibleTheme {
                AppNavHost(
                    diContainer = App.diContainer,
                    navController = rememberNavController()
                )
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun requestStoragePermissions() {
        val permissions = arrayOf(
            Manifest.permission.MANAGE_MEDIA,
            Manifest.permission.MANAGE_DOCUMENTS,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
        ActivityCompat.requestPermissions(this, permissions, 1)
    }
}