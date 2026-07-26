package com.murilo.appcompras.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.murilo.appcompras.ui.theme.GreenPrimary
import com.murilo.appcompras.ui.viewmodel.GroupViewModel
import com.murilo.appcompras.ui.viewmodel.ShoppingListViewModel

enum class MainTab(val title: String, val icon: String) {
    HOME("Início", "🏠"),
    GROUPS("Grupos", "👥"),
    SPLIT("Rateio", "💰"),
    PROFILE("Perfil", "👤")
}

@Composable
fun MainScreen(
    shoppingListViewModel: ShoppingListViewModel,
    groupViewModel: GroupViewModel,
    onNavigateToListDetail: (String) -> Unit,
    onNavigateToChat: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    val currentList by shoppingListViewModel.currentList.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar {
                MainTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Text(tab.icon, fontSize = 18.sp) },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GreenPrimary,
                            selectedTextColor = GreenPrimary
                        )
                    )
                }
            }
        }
    ) { padding ->
        Surface(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                MainTab.HOME -> {
                    HomeScreen(
                        shoppingListViewModel = shoppingListViewModel,
                        groupViewModel = groupViewModel,
                        onNavigateToListDetail = onNavigateToListDetail,
                        onNavigateToChat = onNavigateToChat,
                        onNavigateToSplit = { listId ->
                            shoppingListViewModel.selectList(listId)
                            selectedTab = MainTab.SPLIT
                        }
                    )
                }
                MainTab.GROUPS -> {
                    GroupsScreen(viewModel = groupViewModel)
                }
                MainTab.SPLIT -> {
                    DebtSplitScreen(
                        viewModel = shoppingListViewModel,
                        onBack = { selectedTab = MainTab.HOME }
                    )
                }
                MainTab.PROFILE -> {
                    ProfileScreen(viewModel = shoppingListViewModel)
                }
            }
        }
    }
}
