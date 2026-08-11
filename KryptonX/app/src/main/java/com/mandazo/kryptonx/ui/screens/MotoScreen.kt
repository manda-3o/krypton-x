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
import com.mandazo.kryptonx.data.entities.MotoLog
import com.mandazo.kryptonx.data.entities.MotoVehicle
import com.mandazo.kryptonx.ui.AppViewModel
import com.mandazo.kryptonx.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotoScreen(vm: AppViewModel) {
    val vehicle by vm.vehicle.collectAsState()
    val logs by vm.motoLogs.collectAsState()
    var showLogForm by remember { mutableStateOf(false) }
    var showVehicleForm by remember { mutableStateOf(false) }

    val v = vehicle ?: MotoVehicle()
    val next = nextMaintenance(vehicle, logs)
    val totalSpent = logs.sumOf { it.prix }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            ScreenHeader(
                if (v.marque.isNotBlank()) "${v.marque} ${v.modele}" else "Moto",
                "Suivi d'entretien"
            )

            Panel {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Kilométrage", color = TextDim, fontSize = 12.sp)
                    Text("${v.km} km", color = TextColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                next?.let {
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Prochain : ${it.first}", color = TextDim, fontSize = 12.sp)
                        Text("${it.second} km", color = if (it.second < 300) Red else Green, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("${totalSpent} Ar", "Dépenses totales", Modifier.weight(1f))
                StatTile("${logs.size}", "Interventions", Modifier.weight(1f))
            }

            SectionLabel("Véhicule")
            Panel {
                Text("Plaque : ${v.plaque.ifBlank { "—" }}", color = TextDim, fontSize = 13.sp)
                MiniButton("Modifier le véhicule", Cyan) { showVehicleForm = true }
            }

            SectionLabel("Historique")
            if (logs.isEmpty()) {
                EmptyState("Aucun entretien enregistré")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.weight(1f)) {
                    items(logs, key = { it.id }) { log ->
                        MotoLogCard(log, onDelete = { vm.deleteMotoLog(log) })
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showLogForm = true },
            containerColor = Cyan, contentColor = androidx.compose.ui.graphics.Color(0xFF04140F),
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        ) { Icon(Icons.Filled.Add, contentDescription = "Ajouter") }
    }

    formSheet(show = showVehicleForm, onDismiss = { showVehicleForm = false }, title = "Mon véhicule") {
        var marque by remember { mutableStateOf(v.marque) }
        var modele by remember { mutableStateOf(v.modele) }
        var plaque by remember { mutableStateOf(v.plaque) }
        var km by remember { mutableStateOf(v.km.toString()) }
        var vidange by remember { mutableStateOf(v.vidangeInterval.toString()) }
        var bougie by remember { mutableStateOf(v.bougieInterval.toString()) }
        KTextField(marque, { marque = it }, "Marque")
        Spacer(Modifier.height(10.dp))
        KTextField(modele, { modele = it }, "Modèle")
        Spacer(Modifier.height(10.dp))
        KTextField(plaque, { plaque = it }, "Plaque")
        Spacer(Modifier.height(10.dp))
        KTextField(km, { km = it }, "Kilométrage actuel")
        Spacer(Modifier.height(10.dp))
        KTextField(vidange, { vidange = it }, "Intervalle vidange (km)")
        Spacer(Modifier.height(10.dp))
        KTextField(bougie, { bougie = it }, "Intervalle bougie (km)")
        PrimaryButton("Enregistrer") {
            vm.saveVehicle(
                v.copy(
                    marque = marque, modele = modele, plaque = plaque,
                    km = km.toIntOrNull() ?: v.km,
                    vidangeInterval = vidange.toIntOrNull() ?: v.vidangeInterval,
                    bougieInterval = bougie.toIntOrNull() ?: v.bougieInterval
                )
            )
            showVehicleForm = false
        }
    }

    formSheet(show = showLogForm, onDismiss = { showLogForm = false }, title = "Nouvel entretien") {
        val types = listOf("vidange", "bougie", "pneu avant", "pneu arrière", "freins", "batterie", "autre")
        var type by remember { mutableStateOf(types[0]) }
        var km by remember { mutableStateOf(v.km.toString()) }
        var prix by remember { mutableStateOf("") }
        var garage by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        Text("Type", color = TextDim, fontSize = 12.sp)
        Row(Modifier.padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            // simple horizontal chip-like row using a scrollable row would be nicer; kept simple with a dropdown-like list
        }
        var expanded by remember { mutableStateOf(false) }
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text(type) }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                types.forEach { t -> DropdownMenuItem(text = { Text(t) }, onClick = { type = t; expanded = false }) }
            }
        }
        Spacer(Modifier.height(10.dp))
        KTextField(km, { km = it }, "Kilométrage")
        Spacer(Modifier.height(10.dp))
        KTextField(prix, { prix = it }, "Prix (Ar)")
        Spacer(Modifier.height(10.dp))
        KTextField(garage, { garage = it }, "Garage")
        Spacer(Modifier.height(10.dp))
        KTextField(notes, { notes = it }, "Notes", singleLine = false)
        PrimaryButton("Ajouter") {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE).format(Date())
            vm.addMotoLog(
                MotoLog(
                    type = type, date = today, km = km.toIntOrNull() ?: v.km,
                    prix = prix.toIntOrNull() ?: 0, garage = garage, notes = notes
                )
            )
            showLogForm = false
        }
    }
}

@Composable
private fun MotoLogCard(log: MotoLog, onDelete: () -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(PanelColor, RoundedCornerShape(12.dp))
            .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(log.type, color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("${log.date} · ${log.km} km · ${log.garage.ifBlank { "—" }}", color = TextDim, fontSize = 11.sp)
            }
            Text("${log.prix} Ar", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        if (log.notes.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(log.notes, color = TextDim, fontSize = 12.sp)
        }
        Row(Modifier.padding(top = 8.dp)) { MiniButton("Supprimer", Red, onDelete) }
    }
}
