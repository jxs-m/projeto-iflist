package com.murilo.appcompras.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.murilo.appcompras.domain.model.MemberShare
import com.murilo.appcompras.domain.model.User
import com.murilo.appcompras.ui.components.PixQrCodeDialog
import com.murilo.appcompras.ui.theme.GreenPrimary
import com.murilo.appcompras.ui.viewmodel.ShoppingListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtSplitScreen(
    viewModel: ShoppingListViewModel,
    onBack: () -> Unit
) {
    val currentList by viewModel.currentList.collectAsState()
    val debtSplit by viewModel.debtSplitState.collectAsState()
    val context = LocalContext.current

    var selectedPixShare by remember { mutableStateOf<MemberShare?>(null) }

    LaunchedEffect(currentList) {
        val defaultMembers = listOf(
            User("user_1", "Murilo", "murilo@iflist.com", "murilo_pix_key_123"),
            User("user_2", "Ana", "ana@iflist.com", "ana_pix_key_456"),
            User("user_3", "Carlos", "carlos@iflist.com", "carlos_pix_key_789")
        )
        viewModel.calculateSplit(defaultMembers)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fechamento & Rateio PIX", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { padding ->
        val split = debtSplit

        if (split == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = GreenPrimary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { Spacer(modifier = Modifier.height(4.dp)) }

                // Card Resumo Geral do Fechamento
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Total da Compra Centralizada",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "R$ %.2f".format(split.totalAmount),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Participantes", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text("${split.memberShares.size} pessoas", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Column {
                                    Text("Favorecido / PIX", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text(split.recipientName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }

                // Banner de Regra de Arredondamento Centavos (RN08)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("💡 ", fontSize = 16.sp)
                            Text(
                                text = "Arredondamento RN08: Restos de dízimas ou centavos quebrados da divisão são alocados com segurança para o organizador da compra (${split.recipientName}).",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Título Membros
                item {
                    Text(
                        text = "Divisão por Integrante",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                // Lista de Participantes e Valores
                items(split.memberShares) { share ->
                    MemberShareCard(
                        share = share,
                        recipientName = split.recipientName,
                        onCopyPix = {
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val clip = android.content.ClipData.newPlainText("PIX Copia e Cola", share.pixCopiaECola)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "PIX Copia e Cola de R$ %.2f copiado!".format(share.amount), Toast.LENGTH_SHORT).show()
                        },
                        onShowQrCode = { selectedPixShare = share }
                    )
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }

        selectedPixShare?.let { share ->
            PixQrCodeDialog(
                recipientName = split?.recipientName ?: "Favorecido",
                amount = share.amount,
                pixCode = share.pixCopiaECola,
                onDismiss = { selectedPixShare = null },
                onCopyPixCode = { code ->
                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    val clip = android.content.ClipData.newPlainText("PIX Copia e Cola", code)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(context, "PIX Copia e Cola copiado!", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
fun MemberShareCard(
    share: MemberShare,
    recipientName: String,
    onCopyPix: () -> Unit,
    onShowQrCode: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = share.userName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Deve pagar a $recipientName",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "R$ %.2f".format(share.amount),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = GreenPrimary
                )
            }

            Row {
                IconButton(onClick = onCopyPix) {
                    Text("📋", fontSize = 18.sp)
                }
                IconButton(onClick = onShowQrCode) {
                    Text("📱", fontSize = 18.sp)
                }
            }
        }
    }
}
