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
import androidx.compose.ui.window.Dialog
import com.murilo.appcompras.domain.model.Group
import com.murilo.appcompras.ui.components.PixQrCodeDialog
import com.murilo.appcompras.ui.theme.GreenPrimary
import com.murilo.appcompras.ui.viewmodel.GroupViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupsScreen(
    viewModel: GroupViewModel
) {
    val groups by viewModel.groups.collectAsState()
    val context = LocalContext.current

    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var showJoinGroupDialog by remember { mutableStateOf(false) }
    var qrInviteCode by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meus Grupos", fontWeight = FontWeight.Bold, fontSize = 20.sp) }
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                SmallFloatingActionButton(
                    onClick = { showJoinGroupDialog = true },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text("🔑 Entrar por Código", fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))
                FloatingActionButton(
                    onClick = { showCreateGroupDialog = true },
                    containerColor = GreenPrimary
                ) {
                    Text("+", fontSize = 24.sp, color = androidx.compose.ui.graphics.Color.White)
                }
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

            items(groups) { group ->
                GroupCard(
                    group = group,
                    onCopyInviteCode = { code ->
                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        val clip = android.content.ClipData.newPlainText("Código do Grupo", code)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Código $code copiado!", Toast.LENGTH_SHORT).show()
                    },
                    onShowQrCode = { code -> qrInviteCode = code }
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        if (showCreateGroupDialog) {
            CreateGroupDialog(
                onDismiss = { showCreateGroupDialog = false },
                onCreateGroup = { name, desc ->
                    viewModel.createGroup(name, desc)
                    showCreateGroupDialog = false
                    Toast.makeText(context, "Grupo $name criado!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        if (showJoinGroupDialog) {
            JoinGroupDialog(
                onDismiss = { showJoinGroupDialog = false },
                onJoinGroup = { code ->
                    viewModel.joinGroup(code)
                    showJoinGroupDialog = false
                    Toast.makeText(context, "Entrando no grupo...", Toast.LENGTH_SHORT).show()
                }
            )
        }

        qrInviteCode?.let { code ->
            PixQrCodeDialog(
                recipientName = "Convite de Grupo",
                amount = 0.0,
                pixCode = "IFLIST-INVITE-CODE:$code",
                onDismiss = { qrInviteCode = null },
                onCopyPixCode = { codeToCopy ->
                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    val clip = android.content.ClipData.newPlainText("Código Convite", codeToCopy)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(context, "Código copiado!", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
fun GroupCard(
    group: Group,
    onCopyInviteCode: (String) -> Unit,
    onShowQrCode: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                    text = group.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "👥 ${group.memberIds.size} Membros",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Código de Convite:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(group.inviteCode, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Row {
                        IconButton(onClick = { onCopyInviteCode(group.inviteCode) }) {
                            Text("📋", fontSize = 16.sp)
                        }
                        IconButton(onClick = { onShowQrCode(group.inviteCode) }) {
                            Text("📱", fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreateGroupDialog(
    onDismiss: () -> Unit,
    onCreateGroup: (name: String, description: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Criar Novo Grupo", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do Grupo") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descrição (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { if (name.isNotBlank()) onCreateGroup(name, description) },
                        enabled = name.isNotBlank()
                    ) { Text("Criar") }
                }
            }
        }
    }
}

@Composable
fun JoinGroupDialog(
    onDismiss: () -> Unit,
    onJoinGroup: (code: String) -> Unit
) {
    var code by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Entrar em um Grupo", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Código do Convite") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { if (code.isNotBlank()) onJoinGroup(code) },
                        enabled = code.isNotBlank()
                    ) { Text("Entrar") }
                }
            }
        }
    }
}
