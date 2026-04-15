package com.prank.wechat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.prank.wechat.feature.chat.ChatScreen
import com.prank.wechat.feature.editor.EditorScreen
import com.prank.wechat.feature.editor.EditorViewModel
import com.prank.wechat.feature.export.ExportScreen
import com.prank.wechat.feature.home.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface {
                    AppNavGraph()
                }
            }
        }
    }
}

@Composable
private fun AppNavGraph() {
    val navController = rememberNavController()
    val vm: EditorViewModel = viewModel()

    NavHost(navController = navController, startDestination = "home") {

        composable("home") {
            HomeScreen(
                vm = vm,
                onNewSession = { navController.navigate("editor") },
                onOpenSession = { id ->
                    vm.loadSession(id)
                    navController.navigate("editor")
                }
            )
        }

        composable("editor") {
            EditorScreen(
                vm = vm,
                onPreview = { navController.navigate("preview") },
                onBack = { navController.popBackStack() }
            )
        }

        composable("preview") {
            val session by vm.session.collectAsState()
            ExportScreen(
                session = session,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
