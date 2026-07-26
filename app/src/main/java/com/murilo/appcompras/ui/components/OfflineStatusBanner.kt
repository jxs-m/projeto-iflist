package com.murilo.appcompras.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.murilo.appcompras.ui.theme.AlertRed

@Composable
fun OfflineStatusBanner(isOffline: Boolean) {
    if (isOffline) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AlertRed)
                .padding(vertical = 6.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "⚡ MODO OFFLINE (Salvo no dispositivo - Sincroniza ao reconectar)",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
