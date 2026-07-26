package com.murilo.appcompras

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.murilo.appcompras.ui.screens.ChatScreen
import com.murilo.appcompras.ui.screens.ListDetailScreen
import com.murilo.appcompras.ui.screens.MainScreen
import com.murilo.appcompras.ui.theme.IFListTheme
import com.murilo.appcompras.ui.viewmodel.ChatViewModel
import com.murilo.appcompras.ui.viewmodel.GroupViewModel
import com.murilo.appcompras.ui.viewmodel.ShoppingListViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IFListTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "main") {
                    composable("main") {
                        val shoppingListViewModel: ShoppingListViewModel = hiltViewModel()
                        val groupViewModel: GroupViewModel = hiltViewModel()
                        MainScreen(
                            shoppingListViewModel = shoppingListViewModel,
                            groupViewModel = groupViewModel,
                            onNavigateToListDetail = { listId ->
                                shoppingListViewModel.selectList(listId)
                                navController.navigate("list_detail/$listId")
                            },
                            onNavigateToChat = { listId ->
                                navController.navigate("chat/$listId")
                            }
                        )
                    }

                    composable("list_detail/{listId}") { backStackEntry ->
                        val listId = backStackEntry.arguments?.getString("listId") ?: "list_1"
                        val shoppingListViewModel: ShoppingListViewModel = hiltViewModel()
                        LaunchedEffect(listId) {
                            shoppingListViewModel.selectList(listId)
                        }
                        ListDetailScreen(
                            viewModel = shoppingListViewModel,
                            onNavigateToChat = { id ->
                                navController.navigate("chat/$id")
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
