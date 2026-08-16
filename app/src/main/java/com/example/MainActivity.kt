package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NoteDetailScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.theme.DeepIndigoBg
import com.example.ui.theme.DeepIndigoBgDarker
import com.example.ui.theme.GlassCardBorder
import com.example.ui.theme.NoteFlowAITheme
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.NoteViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: NoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoteFlowAITheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DeepIndigoBg),
                    color = DeepIndigoBg
                ) {
                    NoteFlowApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun NoteFlowApp(viewModel: NoteViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val analysisResult by viewModel.analysisResult.collectAsStateWithLifecycle()
    val allNotes by viewModel.allNotes.collectAsStateWithLifecycle()

    // Back press navigation handling
    BackHandler(enabled = currentScreen !is AppScreen.Home) {
        when (currentScreen) {
            is AppScreen.Results -> viewModel.navigateTo(AppScreen.Home)
            is AppScreen.History -> viewModel.navigateTo(AppScreen.Home)
            is AppScreen.Detail -> viewModel.navigateTo(AppScreen.History)
            AppScreen.Home -> { /* Default exit */ }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = DeepIndigoBg,
        bottomBar = {
            ElegantDarkBottomBar(
                currentScreen = currentScreen,
                hasAnalysis = analysisResult != null,
                notesCount = allNotes.size,
                onNavigate = { screen -> viewModel.navigateTo(screen) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(260)) togetherWith fadeOut(animationSpec = tween(180))
                },
                label = "screen_transition"
            ) { screen ->
                when (screen) {
                    is AppScreen.Home -> HomeScreen(viewModel = viewModel)
                    is AppScreen.Results -> ResultsScreen(viewModel = viewModel)
                    is AppScreen.History -> HistoryScreen(viewModel = viewModel)
                    is AppScreen.Detail -> NoteDetailScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun ElegantDarkBottomBar(
    currentScreen: AppScreen,
    hasAnalysis: Boolean,
    notesCount: Int,
    onNavigate: (AppScreen) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(DeepIndigoBgDarker.copy(alpha = 0.95f))
            .border(width = 1.dp, color = GlassCardBorder)
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                label = "Record",
                icon = Icons.Default.Mic,
                isSelected = currentScreen is AppScreen.Home,
                onClick = { onNavigate(AppScreen.Home) },
                testTag = "bottom_nav_record"
            )

            BottomNavItem(
                label = "Library",
                icon = Icons.Default.Folder,
                isSelected = currentScreen is AppScreen.History || currentScreen is AppScreen.Detail,
                badgeCount = if (notesCount > 0) notesCount else null,
                onClick = { onNavigate(AppScreen.History) },
                testTag = "bottom_nav_history"
            )

            BottomNavItem(
                label = "Insights",
                icon = Icons.Default.AutoAwesome,
                isSelected = currentScreen is AppScreen.Results,
                onClick = {
                    if (hasAnalysis) {
                        onNavigate(AppScreen.Results)
                    } else {
                        onNavigate(AppScreen.Home)
                    }
                },
                testTag = "bottom_nav_insights"
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    badgeCount: Int? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) TealAccent else TextMuted,
                modifier = Modifier.size(24.dp)
            )

            if (badgeCount != null && badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(TealAccent)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) TextWhite else TextMuted,
                fontSize = 11.sp
            )
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Active indicator dot
        Box(
            modifier = Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(if (isSelected) TealAccent else Color.Transparent)
        )
    }
}
