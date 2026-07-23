package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseSeeder
import com.example.data.local.NewsRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.SessionManager
import com.example.ui.screens.ArticleDetailScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateArticleScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.NewsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val sessionManager = SessionManager(applicationContext)
        val newsRepository = NewsRepository(db.articleDao(), db.userDao(), db.adDao())
        val authRepository = AuthRepository(db.userDao())

        val newsViewModel = NewsViewModel(newsRepository)
        val authViewModel = AuthViewModel(authRepository, sessionManager)

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LaunchedEffect(Unit) {
                        DatabaseSeeder.seedInitialData(db, applicationContext)
                        authViewModel.checkSavedSession()
                    }

                    ZamalekNewsAppNavHost(
                        newsViewModel = newsViewModel,
                        authViewModel = authViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun ZamalekNewsAppNavHost(
    newsViewModel: NewsViewModel,
    authViewModel: AuthViewModel
) {
    val navController = rememberNavController()
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                newsViewModel = newsViewModel,
                currentUser = currentUser,
                onNavigateToArticle = { articleId ->
                    navController.navigate("article/$articleId")
                },
                onNavigateToCreate = {
                    if (currentUser == null) {
                        navController.navigate("auth")
                    } else {
                        navController.navigate("create")
                    }
                },
                onNavigateToProfile = {
                    if (currentUser == null) {
                        navController.navigate("auth")
                    } else {
                        navController.navigate("profile")
                    }
                },
                onNavigateToAuth = {
                    navController.navigate("auth")
                }
            )
        }

        composable(
            route = "article/{articleId}",
            arguments = listOf(navArgument("articleId") { type = NavType.LongType })
        ) { backStackEntry ->
            val articleId = backStackEntry.arguments?.getLong("articleId") ?: 0L
            ArticleDetailScreen(
                articleId = articleId,
                newsViewModel = newsViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("create") {
            CreateArticleScreen(
                newsViewModel = newsViewModel,
                currentUser = currentUser,
                onBackClick = { navController.popBackStack() },
                onPublishSuccess = { articleId ->
                    navController.popBackStack()
                    navController.navigate("article/$articleId")
                },
                onNavigateToAuth = {
                    navController.navigate("auth")
                }
            )
        }

        composable("auth") {
            AuthScreen(
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() },
                onAuthSuccess = {
                    navController.popBackStack()
                }
            )
        }

        composable("profile") {
            ProfileScreen(
                authViewModel = authViewModel,
                newsViewModel = newsViewModel,
                onBackClick = { navController.popBackStack() },
                onNavigateToArticle = { articleId ->
                    navController.navigate("article/$articleId")
                },
                onNavigateToCreate = {
                    navController.navigate("create")
                }
            )
        }
    }
}
