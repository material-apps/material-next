package com.materialapps.playground

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

private const val SCREEN_CATALOG = "catalog"
private const val SCREEN_SIDEBAR = "sidebar"
private const val SCREEN_TYPOGRAPHY = "typography"
private const val SCREEN_COLORS = "colors"

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            PlaygroundTheme {
                PlaygroundApp()
            }
        }
    }
}

/**
 * Multi-screen playground navigation without a navigation library: the catalog lists built
 * components, and each playground returns to the catalog through its exit action or back.
 */
@Composable
private fun PlaygroundApp() {
    var screen by rememberSaveable { mutableStateOf(SCREEN_CATALOG) }

    when (screen) {
        SCREEN_SIDEBAR -> SidebarPlayground(
            onExit = { screen = SCREEN_CATALOG },
        )

        SCREEN_TYPOGRAPHY -> TypographyPlayground(
            onExit = { screen = SCREEN_CATALOG },
        )

        SCREEN_COLORS -> ColorsPlayground(
            onExit = { screen = SCREEN_CATALOG },
        )

        else -> CatalogScreen(
            onOpenSidebar = { screen = SCREEN_SIDEBAR },
            onOpenTypography = { screen = SCREEN_TYPOGRAPHY },
            onOpenColors = { screen = SCREEN_COLORS },
        )
    }
}
