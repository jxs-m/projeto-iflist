package com.murilo.appcompras.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.murilo.appcompras.domain.model.ListItem
import com.murilo.appcompras.domain.model.ListMode
import com.murilo.appcompras.ui.theme.CardBackground
import com.murilo.appcompras.ui.theme.GreenPrimary

@Composable
fun ListItemCard(
    item: ListItem,
    mode: ListMode,
    currentUserId: String,
    onTogglePurchased: (ListItem, Double?) -> Unit,
    onAssignToggle: (ListItem) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var priceText by remember(item.unitPrice) { mutableStateOf(item.unitPrice?.toString() ?: "") }
    var showPriceInput by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Quantidade: ${item.quantity.toInt()}x",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    item.notes?.let {
                        Text(text = "Obs: $it", fontSize = 12.sp, color = Color.LightGray)
                    }
                }

                when (mode) {
                    ListMode.COMPRA_CENTRALIZADA -> {
                        // RN03: No modo Centralizada, botão de comprado requer preço
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (item.unitPrice != null) {
                                Text(
                                    text = "R$ ${String.format(java.util.Locale.US, "%.2f", item.totalPrice)}",
                                    fontWeight = FontWeight.Bold,
                                    color = GreenPrimary,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                            }
                            Checkbox(
                                checked = item.isPurchased,
                                onCheckedChange = { checked ->
                                    if (checked && item.unitPrice == null) {
                                        showPriceInput = true
                                    } else {
                                        onTogglePurchased(item, item.unitPrice)
                                    }
                                }
                            )
                        }
                    }

                    ListMode.MESA_PARTILHADA -> {
                        // RN01: Botão "Eu levo" e atribuição exclusiva
                        val isAssignedToMe = item.assignedUserId == currentUserId
                        val isAssignedToOther = item.assignedUserId != null && !isAssignedToMe

                        Button(
                            onClick = { onAssignToggle(item) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    isAssignedToMe -> GreenPrimary
                                    isAssignedToOther -> Color.DarkGray
                                    else -> MaterialTheme.colorScheme.primary
                                }
                            ),
                            enabled = !isAssignedToOther,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = when {
                                    isAssignedToMe -> "Vou Levar ✓"
                                    isAssignedToOther -> "Assumido por ${item.assignedUserName}"
                                    else -> "Eu levo ✋"
                                },
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Input de preço para Compra Centralizada (RN03)
            if (showPriceInput && mode == ListMode.COMPRA_CENTRALIZADA) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Preço Unitário (R$)", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val parsed = priceText.toDoubleOrNull() ?: 0.0
                            showPriceInput = false
                            onTogglePurchased(item, parsed)
                        },
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text("Confirmar")
                    }
                }
            }
        }
    }
}
