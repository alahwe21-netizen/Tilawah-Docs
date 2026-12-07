package com.muslimlokal.tilawah.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.muslimlokal.tilawah.presentation.bookmark.BookmarkScreen
import com.muslimlokal.tilawah.presentation.home.HomeScreen
import com.muslimlokal.tilawah.presentation.quran.list.SurahListScreen
import com.muslimlokal.tilawah.presentation.quran.reader.QuranReaderScreen
import com.muslimlokal.tilawah.presentation.quran.search.SearchScreen
import com.muslimlokal.tilawah.presentation.settings.AboutScreen
import com.muslimlokal.tilawah.presentation.settings.SettingsScreen

@Composable
fun TilawahNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        composable<HomeRoute> {
            HomeScreen(
                onOpenSurahList = { navController.navigate(SurahListRoute) },
                onOpenSearch = { navController.navigate(SearchRoute) },
                onOpenBookmarks = { navController.navigate(BookmarksRoute) },
                onOpenSettings = { navController.navigate(SettingsRoute) },
            )
        }

        composable<SurahListRoute> {
            SurahListScreen(
                onSurahClick = { surah -> navController.navigate(ReaderRoute(surah)) },
                onBack = { navController.popBackStack() },
            )
        }

        composable<ReaderRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ReaderRoute>()
            QuranReaderScreen(
                surahNumber = route.surah,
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
    }
}
