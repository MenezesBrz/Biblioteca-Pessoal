package com.example.biblioteca_pessoal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.biblioteca_pessoal.ui.screens.DetailScreen
import com.example.biblioteca_pessoal.ui.screens.FormScreen
import com.example.biblioteca_pessoal.ui.screens.ListScreen
import com.example.biblioteca_pessoal.ui.screens.LoginScreen
import com.example.biblioteca_pessoal.ui.screens.SplashScreen
import com.example.biblioteca_pessoal.ui.theme.BibliotecaTheme
import com.example.biblioteca_pessoal.ui.viewmodel.BookViewModel

class MainActivity : ComponentActivity() {
    private val vm: BookViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("sessao", MODE_PRIVATE)
        val idArg = listOf(navArgument("id") { type = NavType.LongType })

        setContent {
            BibliotecaTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val nav = rememberNavController()
                    NavHost(nav, startDestination = "splash") {
                        composable("splash") {
                            SplashScreen {
                                val next = if (prefs.getBoolean("lembrar", false)) "list" else "login"
                                nav.navigate(next) { popUpTo("splash") { inclusive = true } }
                            }
                        }
                        composable("login") {
                            LoginScreen { lembrar ->
                                prefs.edit().putBoolean("lembrar", lembrar).apply()
                                nav.navigate("list") { popUpTo("login") { inclusive = true } }
                            }
                        }
                        composable("list") {
                            ListScreen(vm, onAdd = { nav.navigate("form/-1") }, onOpen = { nav.navigate("detail/$it") })
                        }
                        composable("form/{id}", arguments = idArg) { entry ->
                            FormScreen(vm, entry.arguments?.getLong("id") ?: -1L) { nav.popBackStack() }
                        }
                        composable("detail/{id}", arguments = idArg) { entry ->
                            val id = entry.arguments?.getLong("id") ?: -1L
                            DetailScreen(vm, id, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("form/$id") })
                        }
                    }
                }
            }
        }
    }
}
