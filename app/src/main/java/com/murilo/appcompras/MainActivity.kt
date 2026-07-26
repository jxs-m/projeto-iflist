package com.murilo.appcompras

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.murilo.appcompras.ui.screens.ChatScreen
import com.murilo.appcompras.ui.screens.ListDetailScreen
import com.murilo.appcompras.ui.theme.IFListTheme
import com.murilo.appcompras.ui.viewmodel.ChatViewModel
import com.murilo.appcompras.ui.viewmodel.ShoppingListViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IFListTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "list_detail") {
                    composable("list_detail") {
                        val shoppingListViewModel: ShoppingListViewModel = hiltViewModel()
                        ListDetailScreen(
                            viewModel = shoppingListViewModel,
                            onNavigateToChat = { listId ->
                                navController.navigate("chat/$listId")
                            }
                        )
                    }

                    composable("chat/{listId}") { backStackEntry ->
                        val listId = backStackEntry.arguments?.getString("listId") ?: "list_1"
                        val chatViewModel: ChatViewModel = hiltViewModel()
                        ChatScreen(
                            listId = listId,
                            viewModel = chatViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
