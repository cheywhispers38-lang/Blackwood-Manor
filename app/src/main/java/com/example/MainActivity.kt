package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Castle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.audio.GothicSoundEngine
import com.example.data.MansionRepository
import com.example.data.local.MansionDatabase
import com.example.notifications.ManorNotificationHelper
import com.example.ui.ManorViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChapterPlayScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LoreJournalScreen
import com.example.ui.screens.MansionMapScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BlackwoodManorTheme
import com.example.ui.theme.CryptSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PaleAmber
import com.example.ui.theme.ShadowManor
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ManorNotificationHelper.ensureChannel(this)
        setContent {
            BlackwoodManorTheme {
                AppNavigation()
            }
        }
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedManorShell(
                currentUserId = user.uid,
                playerDisplayName = user.displayName?.takeIf { it.isNotBlank() } ?: "Investigator",
                playerEmail = user.email
            )
        }
    }
}

private enum class TopLevelTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    MANOR("manor_map", R.string.nav_manor, Icons.Filled.Castle, Icons.Outlined.Castle),
    LEADERBOARD("leaderboard", R.string.nav_leaderboard, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    LORE("lore_journal", R.string.nav_lore, Icons.Filled.AutoStories, Icons.Outlined.AutoStories),
    SETTINGS("settings", R.string.nav_settings, Icons.Filled.Tune, Icons.Outlined.Tune)
}

@Composable
private fun AuthenticatedManorShell(
    currentUserId: String,
    playerDisplayName: String,
    playerEmail: String?
) {
    val viewModel: ManorViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as Application
                val dbId = app.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(dbId)
                val roomDao = MansionDatabase.getInstance(app).mansionDao()
                val repository = MansionRepository(roomDao, firestore)
                ManorViewModel(
                    repository = repository,
                    soundEngine = GothicSoundEngine(),
                    currentUserId = currentUserId,
                    playerDisplayName = playerDisplayName
                )
            }
        }
    )

    val hubState by viewModel.hubState.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showTopLevelChrome = currentRoute in TopLevelTab.entries.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianVoid,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showTopLevelChrome && !useNavigationRail) {
                    NavigationBar(
                        containerColor = ShadowManor,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        TopLevelTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(TopLevelTab.MANOR.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PaleAmber,
                                    selectedTextColor = PaleAmber,
                                    indicatorColor = CryptSlate
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelChrome && useNavigationRail) {
                    NavigationRail(containerColor = ShadowManor) {
                        TopLevelTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(TopLevelTab.MANOR.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = TopLevelTab.MANOR.route,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(TopLevelTab.MANOR.route) {
                        MansionMapScreen(
                            hubState = hubState,
                            syncStatus = syncStatus,
                            playerName = playerDisplayName,
                            onSelectDifficulty = viewModel::selectDifficulty,
                            onSyncNow = { viewModel.syncNow(silent = false) },
                            onOpenChapter = { chapterId ->
                                viewModel.clearSyncBanner()
                                navController.navigate("chapter/$chapterId")
                            }
                        )
                    }
                    composable(TopLevelTab.LEADERBOARD.route) {
                        LeaderboardScreen(
                            state = leaderboardState,
                            selectedDifficulty = hubState.difficulty,
                            currentUserId = currentUserId
                        )
                    }
                    composable(TopLevelTab.LORE.route) {
                        LoreJournalScreen(allProgress = hubState.allProgress)
                    }
                    composable(TopLevelTab.SETTINGS.route) {
                        SettingsScreen(
                            hubState = hubState,
                            syncStatus = syncStatus,
                            playerName = playerDisplayName,
                            playerEmail = playerEmail,
                            onSelectDifficulty = viewModel::selectDifficulty,
                            onToggleSound = viewModel::setSoundEnabled,
                            onToggleNotifications = viewModel::setNotificationsEnabled,
                            onSyncNow = { viewModel.syncNow(silent = false) },
                            onSignedOut = {}
                        )
                    }
                    composable(
                        route = "chapter/{chapterId}",
                        arguments = listOf(navArgument("chapterId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val chapterId = backStackEntry.arguments?.getInt("chapterId") ?: 1
                        ChapterPlayScreen(
                            chapterId = chapterId,
                            difficulty = hubState.difficulty,
                            soundEnabled = hubState.soundEnabled,
                            viewModel = viewModel,
                            onBackToMap = { navController.popBackStack() },
                            onAdvanceToChapter = { nextId ->
                                navController.navigate("chapter/$nextId") {
                                    popUpTo(TopLevelTab.MANOR.route)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
