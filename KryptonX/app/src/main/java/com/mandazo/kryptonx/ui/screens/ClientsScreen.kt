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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mandazo.kryptonx.data.entities.Client
import com.mandazo.kryptonx.data.entities.Intervention
import com.mandazo.kryptonx.ui.AppViewModel
import com.mandazo.kryptonx.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientsScreen(vm: AppViewModel) {
    val clients by vm.clients.collectAsState()
    val allInterventions by vm.allInterventions.collectAsState()
    var showClientForm by remember { mutableStateOf(false) }
    var openedClient by remember { mutableStateOf<Client?>(null) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            ScreenHeader("Clients", "Maintenance informatique")
            if (clients.isEmpty()) {
                EmptyState("Aucun client enregistré")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    items(clients, key = { it.id }) { client ->
                        val total = allInterventions.filter { it.clientId == client.id }.sumOf { it.prix }
                        val count = allInterventions.count { it.clientId == client.id }
                        ClientCard(client, total, count,
                            onOpen = { openedClient = client },
                            onDelete = { vm.deleteClient(client) })
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showClientForm = true },
            containerColor = Cyan, contentColor = androidx.compose.ui.graphics.Color(0xFF04140F),
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        ) { Icon(Icons.Filled.Add, contentDescription = "Ajouter") }
    }

    formSheet(show = showClientForm, onDismiss = { showClientForm = false }, title = "Nouveau client") {
        var nom by remember { mutableStateOf("") }
        var tel by remember { mutableStateOf("") }
        KTextField(nom, { nom = it }, "Nom")
        Spacer(Modifier.height(10.dp))
        KTextField(tel, { tel = it }, "Téléphone")
        PrimaryButton("Ajouter") {
            if (nom.isNotBlank()) { vm.addClient(nom, tel); showClientForm = false }
        }
    }

    openedClient?.let { client ->
        ClientDetailSheet(vm, client, onDismiss = { openedClient = null })
    }
}

@Composable
private fun ClientCard(client: Client, total: Int, count: Int, onOpen: () -> Unit, onDelete: () -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(PanelColor, RoundedCornerShape(12.dp))
            .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(client.nom, color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("${client.telephone.ifBlank { "—" }} · $count intervention(s)", color = TextDim, fontSize = 11.sp)
            }
            Text("${total} Ar", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniButton("Voir détail", Cyan, onOpen)
            MiniButton("Supprimer", Red, onDelete)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClientDetailSheet(vm: AppViewModel, client: Client, onDismiss: () -> Unit) {
    val interventions by vm.interventionsFor(client.id).collectAsState(initial = emptyList())
    var showForm by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = PanelColor) {
        Column(Modifier.padding(20.dp).padding(bottom = 30.dp)) {
            Text(client.nom, color = TextColor, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(client.telephone, color = TextDim, fontSize = 12.sp, modifier = Modifier.padding(bottom = 14.dp))

            SectionLabel("Interventions")
            if (interventions.isEmpty()) {
                EmptyState("Aucune intervention")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    interventions.forEach { i ->
                        InterventionCard(i, onDelete = { vm.deleteIntervention(i) })
                    }
                }
            }
            PrimaryButton("＋ Nouvelle intervention") { showForm = true }
        }
    }

    formSheet(show = showForm, onDismiss = { showForm = false }, title = "Nouvelle intervention") {
        var machine by remember { mutableStateOf("") }
        var probleme by remember { mutableStateOf("") }
        var diagnostic by remember { mutableStateOf("") }
        var actions by remember { mutableStateOf("") }
        var prix by remember { mutableStateOf("") }
        KTextField(machine, { machine = it }, "Machine")
        Spacer(Modifier.height(10.dp))
        KTextField(probleme, { probleme = it }, "Problème", singleLine = false)
        Spacer(Modifier.height(10.dp))
        KTextField(diagnostic, { diagnostic = it }, "Diagnostic", singleLine = false)
        Spacer(Modifier.height(10.dp))
        KTextField(actions, { actions = it }, "Actions effectuées", singleLine = false)
        Spacer(Modifier.height(10.dp))
        KTextField(prix, { prix = it }, "Prix (Ar)")
        PrimaryButton("Ajouter") {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE).format(Date())
            vm.addIntervention(
                Intervention(
                    clientId = client.id, machine = machine, probleme = probleme,
                    diagnostic = diagnostic, actions = actions,
                    prix = prix.toIntOrNull() ?: 0, date = today
                )
            )
            showForm = false
        }
    }
}

@Composable
private fun InterventionCard(i: Intervention, onDelete: () -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(ElevatedColor, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(i.machine.ifBlank { "Machine" }, color = TextColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("${i.prix} Ar", color = Cyan, fontSize = 12.sp)
        }
        Text(i.date, color = TextDim, fontSize = 10.sp)
        Spacer(Modifier.height(6.dp))
        Text("Problème : ${i.probleme.ifBlank { "—" }}", color = TextDim, fontSize = 11.sp)
        Text("Diagnostic : ${i.diagnostic.ifBlank { "—" }}", color = TextDim, fontSize = 11.sp)
        Row(Modifier.padding(top = 6.dp)) { MiniButton("Supprimer", Red, onDelete) }
    }
}
