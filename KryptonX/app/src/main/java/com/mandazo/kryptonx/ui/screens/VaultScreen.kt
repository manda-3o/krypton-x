package com.mandazo.kryptonx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mandazo.kryptonx.data.entities.VaultNote
import com.mandazo.kryptonx.ui.AppViewModel
import com.mandazo.kryptonx.ui.theme.*
import com.mandazo.kryptonx.util.PinUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(vm: AppViewModel) {
    val context = LocalContext.current
    var hasPin by remember { mutableStateOf(PinUtil.hasPin(context)) }
    var unlocked by remember { mutableStateOf(false) }
    var pinBuffer by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    if (!hasPin) {
        PinScreen(
            title = "Crée un code PIN à 4 chiffres pour protéger ton coffre-fort.",
            pinBuffer = pinBuffer,
            onDigit = { d ->
                if (pinBuffer.length < 4) pinBuffer += d
                if (pinBuffer.length == 4) {
                    PinUtil.setPin(context, pinBuffer)
                    hasPin = true; unlocked = true; pinBuffer = ""
                }
            },
            onBackspace = { pinBuffer = pinBuffer.dropLast(1) },
            error = false
        )
        Text(
            "⚠️ Protection locale basique (PIN + obfuscation), pas un chiffrement de niveau militaire.",
            color = TextDim, fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 30.dp)
        )
        return
    }

    if (!unlocked) {
        PinScreen(
            title = "Entre ton code PIN",
            pinBuffer = pinBuffer,
            onDigit = { d ->
                if (pinBuffer.length < 4) pinBuffer += d
                if (pinBuffer.length == 4) {
                    if (PinUtil.verifyPin(context, pinBuffer)) { unlocked = true; pinBuffer = "" }
                    else { error = true; pinBuffer = "" }
                }
            },
            onBackspace = { pinBuffer = pinBuffer.dropLast(1) },
            error = error
        )
        return
    }

    val notes by vm.vaultNotes.collectAsState()
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<VaultNote?>(null) }
    val cryptoKey = context.getSharedPreferences("kryptonx_vault_prefs", 0).getString("pin_hash", "kryptonx") ?: "kryptonx"

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            ScreenHeader("Vault", "Notes sécurisées localement")
            if (notes.isEmpty()) {
                EmptyState("Aucune note")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    items(notes, key = { it.id }) { note ->
                        val content = PinUtil.xorDeobfuscate(note.cipher, cryptoKey)
                        VaultNoteCard(note.title, content,
                            onOpen = { editing = note; showForm = true },
                            onDelete = { vm.deleteVaultNote(note) })
                    }
                }
            }
            MiniButton("🔒 Verrouiller", TextDim) { unlocked = false }
        }
        FloatingActionButton(
            onClick = { editing = null; showForm = true },
            containerColor = Cyan, contentColor = androidx.compose.ui.graphics.Color(0xFF04140F),
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        ) { Icon(Icons.Filled.Add, contentDescription = "Ajouter") }
    }

    formSheet(show = showForm, onDismiss = { showForm = false }, title = if (editing != null) "Modifier la note" else "Nouvelle note") {
        var title by remember(editing) { mutableStateOf(editing?.title ?: "") }
        var content by remember(editing) {
            mutableStateOf(editing?.let { PinUtil.xorDeobfuscate(it.cipher, cryptoKey) } ?: "")
        }
        KTextField(title, { title = it }, "Titre")
        Spacer(Modifier.height(10.dp))
        KTextField(content, { content = it }, "Contenu", singleLine = false)
        PrimaryButton("Enregistrer") {
            if (title.isNotBlank()) {
                val cipher = PinUtil.xorObfuscate(content, cryptoKey)
                if (editing != null) vm.updateVaultNote(editing!!.copy(title = title, cipher = cipher))
                else vm.addVaultNote(VaultNote(title = title, cipher = cipher))
                showForm = false
            }
        }
    }
}

@Composable
private fun VaultNoteCard(title: String, content: String, onOpen: () -> Unit, onDelete: () -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(PanelColor, RoundedCornerShape(12.dp))
            .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Text(title, color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(Modifier.height(4.dp))
        Text(content.take(140), color = TextDim, fontSize = 12.sp)
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniButton("Ouvrir", Cyan, onOpen)
            MiniButton("Supprimer", Red, onDelete)
        }
    }
}

@Composable
private fun PinScreen(title: String, pinBuffer: String, onDigit: (String) -> Unit, onBackspace: () -> Unit, error: Boolean) {
    Column(
        Modifier.fillMaxSize().padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, color = TextDim, fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(4) { i ->
                Box(
                    Modifier.size(14.dp)
                        .background(if (i < pinBuffer.length) Cyan else PanelColor, CircleShape)
                        .border(2.dp, if (i < pinBuffer.length) Cyan else BorderColor, CircleShape)
                )
            }
        }
        Spacer(Modifier.height(30.dp))
        val keys = listOf("1","2","3","4","5","6","7","8","9","","0","⌫")
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            keys.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    row.forEach { k ->
                        if (k.isEmpty()) Box(Modifier.size(64.dp))
                        else Box(
                            Modifier.size(64.dp)
                                .background(PanelColor, CircleShape)
                                .border(1.dp, BorderColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.TextButton(onClick = {
                                if (k == "⌫") onBackspace() else onDigit(k)
                            }) {
                                if (k == "⌫") Icon(Icons.Filled.Backspace, contentDescription = "Effacer", tint = TextDim)
                                else Text(k, color = TextColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
