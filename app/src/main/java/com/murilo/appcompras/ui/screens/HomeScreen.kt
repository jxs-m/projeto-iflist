package com.murilo.appcompras.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.murilo.appcompras.domain.model.Group
import com.murilo.appcompras.domain.model.ListMode
import com.murilo.appcompras.domain.model.ShoppingList
import com.murilo.appcompras.ui.components.ModeBadge
import com.murilo.appcompras.ui.theme.GreenPrimary
import com.murilo.appcompras.ui.viewmodel.GroupViewModel
import com.murilo.appcompras.ui.viewmodel.ShoppingListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    shoppingListViewModel: ShoppingListViewModel,
    groupViewModel: GroupViewModel,
    onNavigateToListDetail: (String) -> Unit,
    onNavigateToChat: (String) -> Unit,
    onNavigateToSplit: (String) -> Unit
) {
    val lists by shoppingListViewModel.allLists.collectAsState()
    val groups by groupViewModel.groups.collectAsState()
    val isOfflineMode by shoppingListViewModel.isOfflineMode.collectAsState()

    var filterMode by remember { mutableStateOf<ListMode?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filteredLists = remember(lists, filterMode) {
        if (filterMode == null) lists else lists.filter { it.mode == filterMode }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "IFList",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Compras & Rateios Colaborativos",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = GreenPrimary
            ) {
                Text("+", fontSize = 24.sp, color = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Card de Status Offline / Simulação Gaiola de Faraday
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOfflineMode) Color(0xFFFEF2F2) else Color(0xFFF0FDF4)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isOfflineMode) "⚡ Modo Offline (Gaiola de Faraday)" else "🌐 Modo Online Sincronizado",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = if (isOfflineMode) Color(0xFF991B1B) else Color(0xFF166534)
                            )
                        }
                        Switch(
                            checked = isOfflineMode,
                            onCheckedChange = { shoppingListViewModel.toggleOfflineMode() }
                        )
                    }
                }
            }

            // Cards KPI de Resumo
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(
                        title = "Listas Ativas",
                        value = "${lists.size}",
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Grupos",
                        value = "${groups.size}",
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Rateios",
                        value = "${lists.count { it.mode == ListMode.COMPRA_CENTRALIZADA }}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Filtros por Modo de Lista
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = filterMode == null,
                        onClick = { filterMode = null },
                        label = { Text("Todas (${lists.size})") }
                    )
                    FilterChip(
                        selected = filterMode == ListMode.COMPRA_CENTRALIZADA,
                        onClick = { filterMode = ListMode.COMPRA_CENTRALIZADA },
                        label = { Text("Centralizadas") }
                    )
                    FilterChip(
                        selected = filterMode == ListMode.MESA_PARTILHADA,
                        onClick = { filterMode = ListMode.MESA_PARTILHADA },
                        label = { Text("Mesa Partilhada") }
                    )
                }
            }

            // Lista de Listas de Compras
            items(filteredLists) { shoppingList ->
                ShoppingListCard(
                    shoppingList = shoppingList,
                    onOpenDetail = {
                        shoppingListViewModel.selectList(shoppingList.id)
                        onNavigateToListDetail(shoppingList.id)
                    },
                    onOpenChat = { onNavigateToChat(shoppingList.id) },
                    onOpenSplit = {
                        shoppingListViewModel.selectList(shoppingList.id)
                        onNavigateToSplit(shoppingList.id)
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        if (showCreateDialog) {
            CreateListDialog(
                groups = groups,
                onDismiss = { showCreateDialog = false },
                onCreateList = { groupId, title, mode ->
                    shoppingListViewModel.createNewList(groupId, title, mode, System.currentTimeMillis())
                    showCreateDialog = false
                }
            )
        }
    }
}

@Composable
fun KpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(text = title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ShoppingListCard(
    shoppingList: ShoppingList,
    onOpenDetail: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenSplit: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetail() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = shoppingList.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                ModeBadge(mode = shoppingList.mode)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (shoppingList.mode == ListMode.COMPRA_CENTRALIZADA)
                    "Foco Financeiro • Rateio & PIX Copia e Cola"
                else
                    "Foco Logístico • Atribuição Pessoal (\"Eu levo\")",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onOpenChat) {
                    Text("💬 Chat", fontSize = 13.sp)
                }
                if (shoppingList.mode == ListMode.COMPRA_CENTRALIZADA) {
                    Spacer(modifier = Modifier.width(4.dp))
                    TextButton(onClick = onOpenSplit) {
                        Text("💰 Rateio", fontSize = 13.sp)
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
                Button(
                    onClick = onOpenDetail,
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                ) {
                    Text("Abrir", fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun CreateListDialog(
    groups: List<Group>,
    onDismiss: () -> Unit,
    onCreateList: (groupId: String, title: String, mode: ListMode) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf(ListMode.COMPRA_CENTRALIZADA) }
    var selectedGroupId by remember { mutableStateOf(groups.firstOrNull()?.id ?: "group_1") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Nova Lista de Compras", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nome da Lista") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("Modo da Lista:", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedMode == ListMode.COMPRA_CENTRALIZADA,
                        onClick = { selectedMode = ListMode.COMPRA_CENTRALIZADA }
                    )
                    Text("Compra Centralizada (Rateio)", fontSize = 13.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedMode == ListMode.MESA_PARTILHADA,
                        onClick = { selectedMode = ListMode.MESA_PARTILHADA }
                    )
                    Text("Mesa Partilhada (Eventos)", fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onCreateList(selectedGroupId, title, selectedMode)
                            }
                        },
                        enabled = title.isNotBlank()
                    ) {
                        Text("Criar")
                    }
                }
            }
        }
    }
}
