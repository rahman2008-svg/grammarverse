package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.room.Room
import com.example.data.GrammarDatabase
import com.example.data.GrammarRepository
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GrammarViewModel

class MainActivity : ComponentActivity() {

    private val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            GrammarDatabase::class.java,
            "grammarverse_offline_db"
        ).fallbackToDestructiveMigration().build()
    }

    private val repository by lazy { GrammarRepository(db.grammarDao()) }

    private val viewModel: GrammarViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return GrammarViewModel(repository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppLayout(viewModel)
            }
        }
    }
}

@Composable
fun MainAppLayout(viewModel: GrammarViewModel) {
    val navController = rememberNavController()
    var selectedItem by remember { mutableStateOf("home") }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("bottom_nav_bar")
            ) {
                NavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = if (selectedItem == "home") Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                            contentDescription = "Dashboard"
                        )
                    },
                    label = { Text("Dashboard") },
                    selected = selectedItem == "home",
                    onClick = {
                        selectedItem = "home"
                        navController.navigate("home") {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.testTag("nav_home")
                )

                NavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = if (selectedItem == "course") Icons.Filled.MenuBook else Icons.Outlined.MenuBook,
                            contentDescription = "Course"
                        )
                    },
                    label = { Text("Learn") },
                    selected = selectedItem == "course",
                    onClick = {
                        selectedItem = "course"
                        navController.navigate("course?tab=Beginner") {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.testTag("nav_course")
                )

                NavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = if (selectedItem == "practice") Icons.Filled.FitnessCenter else Icons.Outlined.FitnessCenter,
                            contentDescription = "Practice"
                        )
                    },
                    label = { Text("Practice") },
                    selected = selectedItem == "practice",
                    onClick = {
                        selectedItem = "practice"
                        navController.navigate("practice") {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.testTag("nav_practice")
                )

                NavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = if (selectedItem == "speaking") Icons.Filled.RecordVoiceOver else Icons.Outlined.RecordVoiceOver,
                            contentDescription = "Speaking"
                        )
                    },
                    label = { Text("Speak") },
                    selected = selectedItem == "speaking",
                    onClick = {
                        selectedItem = "speaking"
                        navController.navigate("speaking") {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.testTag("nav_speaking")
                )

                NavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = if (selectedItem == "dictionary") Icons.Filled.Spellcheck else Icons.Outlined.Spellcheck,
                            contentDescription = "Dictionary"
                        )
                    },
                    label = { Text("Words") },
                    selected = selectedItem == "dictionary",
                    onClick = {
                        selectedItem = "dictionary"
                        navController.navigate("dictionary") {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.testTag("nav_dictionary")
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToCourse = { tab ->
                        selectedItem = "course"
                        navController.navigate("course?tab=$tab") {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToPractice = { type ->
                        selectedItem = "practice"
                        navController.navigate("practice") {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToDictionary = {
                        selectedItem = "dictionary"
                        navController.navigate("dictionary") {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToSpeaking = {
                        selectedItem = "speaking"
                        navController.navigate("speaking") {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToAbout = {
                        navController.navigate("about")
                    }
                )
            }

            composable(
                route = "course?tab={tab}",
                arguments = listOf(navArgument("tab") {
                    type = NavType.StringType
                    defaultValue = "Beginner"
                })
            ) { backStackEntry ->
                val tab = backStackEntry.arguments?.getString("tab") ?: "Beginner"
                CourseScreen(viewModel = viewModel, initialTab = tab)
            }

            composable("practice") {
                PracticeScreen(
                    viewModel = viewModel,
                    onNavigateToTestPlayer = { type, category, title ->
                        val catArg = category ?: "none"
                        val titleArg = title ?: "none"
                        navController.navigate("test_player/$type/$catArg/$titleArg")
                    }
                )
            }

            composable(
                route = "test_player/{type}/{category}/{title}",
                arguments = listOf(
                    navArgument("type") { type = NavType.StringType },
                    navArgument("category") { type = NavType.StringType },
                    navArgument("title") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val type = backStackEntry.arguments?.getString("type") ?: "MCQ"
                val cat = backStackEntry.arguments?.getString("category").let { if (it == "none") null else it }
                val title = backStackEntry.arguments?.getString("title").let { if (it == "none") null else it }

                TestPlayerScreen(
                    viewModel = viewModel,
                    questionType = type,
                    category = cat,
                    customQuizTitle = title,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("speaking") {
                SpeakingScreen(viewModel = viewModel)
            }

            composable("dictionary") {
                DictionaryScreen(viewModel = viewModel)
            }

            composable("about") {
                AboutScreen(viewModel = viewModel, onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}
