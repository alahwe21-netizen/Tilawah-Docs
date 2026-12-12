package com.muslimlokal.tilawah.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.muslimlokal.tilawah.BuildConfig
import com.muslimlokal.tilawah.presentation.bookmark.BookmarkScreen
import com.muslimlokal.tilawah.presentation.debug.quran.QuranRenderTestScreen
import com.muslimlokal.tilawah.presentation.home.HomeScreen
import com.muslimlokal.tilawah.presentation.quran.list.JuzListScreen
import com.muslimlokal.tilawah.presentation.quran.list.SurahListScreen
import com.muslimlokal.tilawah.presentation.quran.reader.QuranReaderScreen
import com.muslimlokal.tilawah.presentation.quran.search.SearchScreen
import com.muslimlokal.tilawah.presentation.settings.AboutScreen
import com.muslimlokal.tilawah.presentation.settings.SettingsScreen
import com.muslimlokal.tilawah.presentation.startup.StartupScreen

@Composable
fun TilawahNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = StartupRoute,
        modifier = modifier,
    ) {
        composable<StartupRoute> {
            StartupScreen(onReady = { navController.navigate(HomeRoute) { popUpTo(StartupRoute) { inclusive = true } } })
        }
        composable<HomeRoute> {
            HomeScreen(
                onOpenSurahList = { navController.navigate(SurahListRoute) },
                onOpenJuzList = { navController.navigate(JuzListRoute) },
                onOpenSearch = { navController.navigate(SearchRoute) },
                onOpenBookmarks = { navController.navigate(BookmarksRoute) },
                onOpenSettings = { navController.navigate(SettingsRoute) },
                onOpenQuranDebug = { if (BuildConfig.DEBUG) navController.navigate(QuranDebugRoute) },
            )
        }

        composable<SurahListRoute> {
            SurahListScreen(
                onSurahClick = { surah -> navController.navigate(ReaderRoute(surah)) },
                onBack = { navController.popBackStack() },
            )
        }

        composable<JuzListRoute> {
            JuzListScreen(
                onJuzClick = { juz -> navController.navigate(ReaderRoute(juzId = juz)) },
                onBack = { navController.popBackStack() },
            )
        }

        composable<ReaderRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ReaderRoute>()
            QuranReaderScreen(
                surahNumber = route.surah,
                juzId = route.juzId,
                onBack = { navController.popBackStack() },
            )
        }

        composable<SearchRoute> {
            SearchScreen(onBack = { navController.popBackStack() })
        }

        composable<BookmarksRoute> {
            BookmarkScreen(onBack = { navController.popBackStack() })
        }

        composable<SettingsRoute> {
            SettingsScreen(
                onOpenAbout = { navController.navigate(AboutRoute) },
                onBack = { navController.popBackStack() },
            )
        }

        composable<AboutRoute> {
            AboutScreen(onBack = { navController.popBackStack() })
        }

        if (BuildConfig.DEBUG) {
            composable<QuranDebugRoute> { QuranRenderTestScreen() }
        }
    }
}
