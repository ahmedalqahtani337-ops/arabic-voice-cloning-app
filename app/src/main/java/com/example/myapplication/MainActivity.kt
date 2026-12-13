package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.VoiceAppViewModel
import com.example.myapplication.ui.screens.VoiceCloningStudioScreen
import com.example.myapplication.ui.screens.VoiceLibraryScreen
import com.example.myapplication.ui.screens.VoiceSynthesizerScreen
import com.example.myapplication.ui.theme.MyApplicationTheme

enum class VoiceScreenTab {
    LIBRARY,
    SYNTHESIZER,
    STUDIO
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        VoiceAppMainScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun VoiceAppMainScreen(
    viewModel: VoiceAppViewModel = viewModel()
) {
    var currentTab by remember { mutableStateOf(VoiceScreenTab.LIBRARY) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentTab == VoiceScreenTab.LIBRARY,
                    onClick = { currentTab = VoiceScreenTab.LIBRARY },
                    icon = { Icon(Icons.Default.GraphicEq, contentDescription = "المكتبة") },
                    label = { Text("مكتبة الأصوات", fontWeight = if (currentTab == VoiceScreenTab.LIBRARY) FontWeight.Bold else FontWeight.Normal) }
                )
                NavigationBarItem(
                    selected = currentTab == VoiceScreenTab.SYNTHESIZER,
                    onClick = { currentTab = VoiceScreenTab.SYNTHESIZER },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "توليد الحديث") },
                    label = { Text("توليد الكلام", fontWeight = if (currentTab == VoiceScreenTab.SYNTHESIZER) FontWeight.Bold else FontWeight.Normal) }
                )
                NavigationBarItem(
                    selected = currentTab == VoiceScreenTab.STUDIO,
                    onClick = { currentTab = VoiceScreenTab.STUDIO },
                    icon = { Icon(Icons.Default.Mic, contentDescription = "استنساخ") },
                    label = { Text("استنساخ نبرة", fontWeight = if (currentTab == VoiceScreenTab.STUDIO) FontWeight.Bold else FontWeight.Normal) }
                )
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                VoiceScreenTab.LIBRARY -> VoiceLibraryScreen(
                    viewModel = viewModel,
                    onNavigateToStudio = { currentTab = VoiceScreenTab.STUDIO },
                    onNavigateToSynthesizer = { currentTab = VoiceScreenTab.SYNTHESIZER }
                )
                VoiceScreenTab.SYNTHESIZER -> VoiceSynthesizerScreen(
                    viewModel = viewModel,
                    onNavigateToLibrary = { currentTab = VoiceScreenTab.LIBRARY }
                )
                VoiceScreenTab.STUDIO -> VoiceCloningStudioScreen(
                    viewModel = viewModel,
                    onCloneSuccess = { currentTab = VoiceScreenTab.LIBRARY },
                    onBackClick = { currentTab = VoiceScreenTab.LIBRARY }
                )
            }
        }
    }
}
