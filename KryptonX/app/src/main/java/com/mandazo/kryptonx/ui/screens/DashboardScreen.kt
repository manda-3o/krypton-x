package com.mandazo.kryptonx.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mandazo.kryptonx.ui.AppViewModel
import com.mandazo.kryptonx.ui.theme.TextColor

@Composable
fun DashboardScreen(vm: AppViewModel) {
    val devNotes by vm.devNotes.collectAsState()
    val vehicle by vm.vehicle.collectAsState()
    val motoLogs by vm.motoLogs.collectAsState()
    val clients by vm.clients.collectAsState()
    val interventions by vm.allInterventions.collectAsState()
    val vaultNotes by vm.vaultNotes.collectAsState()

    val revenue = interventions.sumOf { it.prix }
    val km = vehicle?.km ?: 0
    val next = nextMaintenance(vehicle, motoLogs)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenHeader("Bonjour, Manda", "Système opérationnel")

        Panel {
            ReadoutRow("Notes / snippets", devNotes.size.toString())
            ReadoutRow("Interventions", interventions.size.toString())
            ReadoutRow("Prochain entretien", next?.let { "${it.second} km (${it.first})" } ?: "—")
        }

        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("${revenue} Ar", "Revenus maintenance", Modifier.weight(1f))
            StatTile("${km} km", "Kilométrage moto", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("${clients.size}", "Clients suivis", Modifier.weight(1f))
            StatTile("${vaultNotes.size}", "Notes Vault", Modifier.weight(1f))
        }
    }
}

@Composable
private fun ReadoutRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = androidx.compose.ui.graphics.Color(0xFF8592A6), fontSize = 12.sp)
        Text(value, color = TextColor, fontSize = 13.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
    }
}

fun nextMaintenance(
    vehicle: com.mandazo.kryptonx.data.entities.MotoVehicle?,
    logs: List<com.mandazo.kryptonx.data.entities.MotoLog>
): Pair<String, Int>? {
    if (vehicle == null) return null
    val km = vehicle.km
    val items = listOf(
        "vidange" to vehicle.vidangeInterval,
        "bougie" to vehicle.bougieInterval,
        "pneu avant" to vehicle.pneuAvantInterval,
        "pneu arrière" to vehicle.pneuArriereInterval
    )
    var best: Pair<String, Int>? = null
    for ((type, every) in items) {
        val lastLog = logs.filter { it.type == type }.maxByOrNull { it.km }
        val base = lastLog?.km ?: 0
        val remaining = (base + every) - km
        if (best == null || remaining < best!!.second) best = type to remaining
    }
    return best?.let { it.first to maxOf(0, it.second) }
}
