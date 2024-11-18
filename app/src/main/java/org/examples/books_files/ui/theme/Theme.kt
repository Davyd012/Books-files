package org.examples.books_files.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import org.examples.books_files.App


@Composable
fun VGRBibleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
//    val colorScheme = when {
//        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
//            val context = LocalContext.current
//            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
//        }
//
//        darkTheme -> DarkColorScheme
//        else -> LightColorScheme
//    }
    val colorScheme = LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }


    val current = LocalView.current
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && App.statusBarHeight == 0.dp) {
        App.hasCutOut = hasCutout()
        val insets = current.rootWindowInsets?.let { insets ->
            WindowInsetsCompat.toWindowInsetsCompat(insets)
        }
        if (insets?.displayCutout != null) {
            val density = current.resources.displayMetrics.density
            val statusBarHeightDp =
                insets.getInsets(WindowInsetsCompat.Type.statusBars()).top.let { (it / density).dp }

            App.statusBarHeight = statusBarHeightDp
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun hasCutout(): Boolean {
    val view = LocalView.current
    var hasCutout = false

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val windowInsets = ViewCompat.getRootWindowInsets(view)
        hasCutout = windowInsets?.displayCutout != null
    }

    return hasCutout
}