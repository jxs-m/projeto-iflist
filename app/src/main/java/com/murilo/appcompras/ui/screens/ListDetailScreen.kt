package com.murilo.appcompras.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.murilo.appcompras.domain.model.ListMode
import com.murilo.appcompras.domain.model.User
import com.murilo.appcompras.ui.components.ListItemCard
import com.murilo.appcompras.ui.components.ModeBadge
import com.murilo.appcompras.ui.components.OfflineStatusBanner
import com.murilo.appcompras.ui.components.PixQrCodeDialog
import com.murilo.appcompras.ui.theme.GreenPrimary
import com.murilo.appcompras.ui.viewmodel.ShoppingListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListDetailScreen(
    viewModel: ShoppingListViewModel,
    onNavigateToChat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val list by viewModel.currentList.collectAsState()
    val items by viewModel.currentItems.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val debtSplit by viewModel.debtSplitState.collectAsState()
    val alertMessage by viewModel.uiAlertMessage.collectAsState()

    var showAddItemDialog by remember { mutableStateOf(false) }
    var filterOnlyMyItems by remember { mutableStateOf(false) } // RF11: Checklist pessoal
    var selectedPixShare by remember { mutableStateOf<com.murilo.appcompras.domain.model.MemberShare?>(null) }

    val currentListMode = list?.mode ?: ListMode.COMPRA_CENTRALIZADA
    val currentUserId = currentUser?.id ?: "user_1"

    val displayedItems = if (filterOnlyMyItems && currentListMode == ListMode.MESA_PARTILHADA) {
        items.filter { it.assignedUserId == currentUserId }
    } else {
        items
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = list?.title ?: "Carregando Lista...",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        list?.let { ModeBadge(mode = it.mode) }
                    }
                },
                actions = {
                    IconButton(onClick = { list?.let { onNavigateToChat(it.id) } }) {
                        Text("💬", fontSize = 20.sp)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddItemDialog = true },
                containerColor = GreenPrimary
            ) {
                Text("+", fontSize = 24.sp, color = Color.White)
            }
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OfflineStatusBanner(isOffline = false)

            alertMessage?.let { msg ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = msg, fontSize = 13.sp, color = Color.White)
                        TextButton(onClick = { viewModel.clearAlert() }) {
                            Text("OK", color = Color.White)
                        }
                    }
                }
            }

            // Alternadores de Modo para Demonstração
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FilterChip(
                    selected = viewModel.selectedListId.collectAsState().value == "list_1",
                    onClick = { viewModel.selectList("list_1") },
                    label = { Text("Compra Centralizada") }
                )
                FilterChip(
                    selected = viewModel.selectedListId.collectAsState().value == "list_2",
                    onClick = { viewModel.selectList("list_2") },
                    label = { Text("Mesa Partilhada") }
                )
            }

            // RF11: Filtro de Checklist Pessoal em Mesa Partilhada
            if (currentListMode == ListMode.MESA_PARTILHADA) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = filterOnlyMyItems,
                        onCheckedChange = { filterOnlyMyItems = it }
                    )
                    Text("Exibir apenas Meus Itens Assumidos (Checklist Pessoal)", fontSize = 13.sp)
                }
            }

            // Lista de Itens
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                items(displayedItems) { item ->
                    ListItemCard(
                        item = item,
                        mode = currentListMode,
                        currentUserId = currentUserId,
                        onTogglePurchased = { itemToUpdate, price ->
                            viewModel.toggleItemPurchased(itemToUpdate, price)
                        },
                        onAssignToggle = { itemToAssign ->
                            viewModel.toggleAssignItem(itemToAssign)
                        },
                        onDelete = {}
                    )
                }
            }

            // Barra de Rodapé: Fechamento de Rateio no modo Centralizada (RF08, RF09)
            if (currentListMode == ListMode.COMPRA_CENTRALIZADA) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val demoMembers = listOf(
                            User("user_1", "Murilo", "murilo@iflist.app"),
                            User("user_2", "Ana", "ana@iflist.app"),
                            User("user_3", "Carlos", "carlos@iflist.app")
                        )

                        Button(
                            onClick = { viewModel.calculateSplit(demoMembers) },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Fechar Conta e Calcular Rateio (Pix)", fontWeight = FontWeight.Bold)
                        }

                        debtSplit?.let { split ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Total da Compra: R$ ${String.format(java.util.Locale.US, "%.2f", split.totalAmount)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Divisão entre ${split.memberShares.size + 1} pessoas:",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )

                            split.memberShares.forEach { share ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${share.userName}: R$ ${String.format(java.util.Locale.US, "%.2f", share.amount)}")
                                    OutlinedButton(onClick = { selectedPixShare = share }) {
                                        Text("Gerar Pix 📱", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal de QR Code Pix
    selectedPixShare?.let { share ->
        PixQrCodeDialog(
            recipientName = currentUser?.name ?: "Murilo",
            amount = share.amount,
            pixCode = share.pixCopiaECola,
            onDismiss = { selectedPixShare = null },
            onCopyPixCode = {}
        )
    }

    // Modal de Adicionar Item
    if (showAddItemDialog) {
        var newItemName by remember { mutableStateOf("") }
        var newItemQty by remember { mutableStateOf("1") }
        var newItemNotes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddItemDialog = false },
            title = { Text("Adicionar Item à Lista") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newItemName,
                        onValueChange = { newItemName = it },
                        label = { Text("Nome do Produto") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newItemQty,
                        onValueChange = { newItemQty = it },
                        label = { Text("Quantidade") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newItemNotes,
                        onValueChange = { newItemNotes = it },
                        label = { Text("Observação (opcional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qty = newItemQty.toDoubleOrNull() ?: 1.0
                        if (newItemName.isNotBlank()) {
                            viewModel.addItem(newItemName, qty, newItemNotes.ifBlank { null })
                            showAddItemDialog = false
                        }
                    }
                ) {
                    Text("Adicionar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddItemDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
