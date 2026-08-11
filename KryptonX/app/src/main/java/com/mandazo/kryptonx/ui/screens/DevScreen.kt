package com.mandazo.kryptonx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mandazo.kryptonx.data.entities.DevNote
import com.mandazo.kryptonx.ui.AppViewModel
import com.mandazo.kryptonx.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevScreen(vm: AppViewModel) {
    val notes by vm.devNotes.collectAsState()
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<DevNote?>(null) }
    val clipboard = LocalClipboardManager.current

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            ScreenHeader("Dev", "Notes, commandes et snippets")
            if (notes.isEmpty()) {
                EmptyState("Aucun snippet pour le moment")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    items(notes, key = { it.id }) { note ->
                        DevNoteCard(
                            note = note,
                            onCopy = { clipboard.setText(AnnotatedString(note.code)) },
                            onFavorite = { vm.updateDevNote(note.copy(favorite = !note.favorite)) },
                            onEdit = { editing = note; showForm = true },
                            onDelete = { vm.deleteDevNote(note) }
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { editing = null; showForm = true },
            containerColor = Cyan, contentColor = androidx.compose.ui.graphics.Color(0xFF04140F),
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        ) { Icon(Icons.Filled.Add, contentDescription = "Ajouter") }
    }

    formSheet(show = showForm, onDismiss = { showForm = false }, title = if (editing != null) "Modifier le snippet" else "Nouveau snippet") {
        var title by remember(editing) { mutableStateOf(editing?.title ?: "") }
        var category by remember(editing) { mutableStateOf(editing?.category ?: "") }
        var code by remember(editing) { mutableStateOf(editing?.code ?: "") }
        KTextField(title, { title = it }, "Titre")
        Spacer(Modifier.height(10.dp))
        KTextField(category, { category = it }, "Catégorie (ex: Linux, Git…)")
        Spacer(Modifier.height(10.dp))
        KTextField(code, { code = it }, "Commande / code", singleLine = false)
        PrimaryButton(if (editing != null) "Enregistrer" else "Ajouter") {
            if (title.isNotBlank()) {
                if (editing != null) vm.updateDevNote(editing!!.copy(title = title, category = category, code = code))
                else vm.addDevNote(title, category, code)
                showForm = false
            }
        }
    }
}

@Composable
private fun DevNoteCard(note: DevNote, onCopy: () -> Unit, onFavorite: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(PanelColor, RoundedCornerShape(12.dp))
            .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text((if (note.favorite) "★ " else "") + note.title, color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(note.category.ifBlank { "—" }, color = Cyan, fontSize = 10.sp)
        }
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier.fillMaxWidth()
                .background(androidx.compose.ui.graphics.Color(0xFF0E1218), RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) { Text(note.code, color = Cyan, fontSize = 12.sp) }
        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniButton("Copier", Cyan, onCopy)
            MiniButton(if (note.favorite) "Retirer" else "Favori", TextDim, onFavorite)
            MiniButton("Modifier", TextDim, onEdit)
            MiniButton("Suppr.", Red, onDelete)
        }
    }
}

@Composable
fun MiniButton(text: String, color: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color)
    ) { Text(text, fontSize = 11.sp) }
}
