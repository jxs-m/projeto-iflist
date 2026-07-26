package com.murilo.appcompras.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.murilo.appcompras.domain.model.ListMode
import com.murilo.appcompras.ui.theme.BlueCentralized
import com.murilo.appcompras.ui.theme.PurplePartilhada

@Composable
fun ModeBadge(mode: ListMode, modifier: Modifier = Modifier) {
    val (bgColor, label) = when (mode) {
        ListMode.COMPRA_CENTRALIZADA -> BlueCentralized to "Compra Centralizada (Rateio)"
        ListMode.MESA_PARTILHADA -> PurplePartilhada to "Mesa Partilhada (Logística)"
    }

    Text(
        text = label,
        color = Color.White,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .background(bgColor, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
