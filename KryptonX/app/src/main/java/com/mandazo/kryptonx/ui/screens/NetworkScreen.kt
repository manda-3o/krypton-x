package com.mandazo.kryptonx.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mandazo.kryptonx.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.net.URLEncoder

@Composable
fun NetworkScreen() {
    val scope = rememberCoroutineScope()
    var target by remember { mutableStateOf("github.com") }
    var pingResult by remember { mutableStateOf("") }
    var isPinging by remember { mutableStateOf(false) }

    var dnsTarget by remember { mutableStateOf("google.com") }
    var dnsResult by remember { mutableStateOf("") }

    var cidrIp by remember { mutableStateOf("192.168.1.0") }
    var cidrPrefix by remember { mutableStateOf("24") }
    var cidrResult by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ScreenHeader("Réseau", "Outils réseau (natifs Android)")

        SectionLabel("Test de connexion (ping ICMP)")
        Panel {
            KTextField(target, { target = it }, "Hôte, ex: github.com")
            PrimaryButton(if (isPinging) "Test en cours…" else "Tester") {
                if (!isPinging) {
                    isPinging = true
                    scope.launch {
                        pingResult = withContext(Dispatchers.IO) { pingHost(target) }
                        isPinging = false
                    }
                }
            }
            if (pingResult.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(pingResult, color = TextDim, fontSize = 12.sp)
            }
        }

        SectionLabel("Résolution DNS")
        Panel {
            KTextField(dnsTarget, { dnsTarget = it }, "Domaine, ex: google.com")
            PrimaryButton("Résoudre") {
                scope.launch {
                    dnsResult = withContext(Dispatchers.IO) { resolveDns(dnsTarget) }
                }
            }
            if (dnsResult.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(dnsResult, color = TextDim, fontSize = 12.sp)
            }
        }

        SectionLabel("Calculateur de sous-réseau (CIDR)")
        Panel {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KTextField(cidrIp, { cidrIp = it }, "Adresse IP", Modifier.weight(1f))
                KTextField(cidrPrefix, { cidrPrefix = it }, "Préfixe", Modifier.weight(1f))
            }
            PrimaryButton("Calculer") {
                cidrResult = calcSubnet(cidrIp, cidrPrefix.toIntOrNull() ?: -1) ?: "IP ou préfixe invalide"
            }
            if (cidrResult.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(cidrResult, color = Cyan, fontSize = 12.sp)
            }
        }

        SectionLabel("Ports courants")
        Panel {
            Text(
                "21 FTP · 22 SSH · 23 Telnet · 25 SMTP · 53 DNS · 80 HTTP · 110 POP3 · 143 IMAP · 443 HTTPS · 3306 MySQL · 5432 PostgreSQL · 6379 Redis · 8080 HTTP-alt · 27017 MongoDB",
                color = TextDim, fontSize = 12.sp
            )
        }
        Spacer(Modifier.height(30.dp))
    }
}

private fun pingHost(host: String): String {
    return try {
        val start = System.currentTimeMillis()
        val reachable = InetAddress.getByName(host).isReachable(3000)
        val elapsed = System.currentTimeMillis() - start
        if (reachable) "✅ $host joignable en ${elapsed} ms"
        else {
            // Fallback: HTTP HEAD request, some hosts block ICMP
            val conn = URL("https://$host").openConnection() as HttpURLConnection
            conn.requestMethod = "HEAD"
            conn.connectTimeout = 3000
            val t0 = System.currentTimeMillis()
            conn.connect()
            val code = conn.responseCode
            val elapsedHttp = System.currentTimeMillis() - t0
            "🌐 $host a répondu en HTTP ($code) en ${elapsedHttp} ms"
        }
    } catch (e: Exception) {
        "❌ $host injoignable (${e.message ?: "erreur réseau"})"
    }
}

private fun resolveDns(host: String): String {
    return try {
        val addresses = InetAddress.getAllByName(host)
        addresses.joinToString("\n") { "${it.hostName}  →  ${it.hostAddress}" }
    } catch (e: Exception) {
        "Résolution impossible."
    }
}

fun calcSubnet(ip: String, prefix: Int): String? {
    val parts = ip.split(".").mapNotNull { it.toIntOrNull() }
    if (parts.size != 4 || parts.any { it < 0 || it > 255 } || prefix < 0 || prefix > 32) return null
    val ipNum = (parts[0].toLong() shl 24) or (parts[1].toLong() shl 16) or (parts[2].toLong() shl 8) or parts[3].toLong()
    val maskNum = if (prefix == 0) 0L else (0xFFFFFFFFL shl (32 - prefix)) and 0xFFFFFFFFL
    val network = ipNum and maskNum
    val broadcast = network or (maskNum.inv() and 0xFFFFFFFFL)
    fun toIp(n: Long) = "${(n shr 24) and 255}.${(n shr 16) and 255}.${(n shr 8) and 255}.${n and 255}"
    val hostCount = if (prefix >= 31) 0 else (1L shl (32 - prefix)) - 2
    return listOf(
        "Adresse réseau : ${toIp(network)}",
        "Masque         : ${toIp(maskNum)}",
        "Broadcast      : ${toIp(broadcast)}",
        "Première IP    : ${if (prefix >= 31) toIp(network) else toIp(network + 1)}",
        "Dernière IP    : ${if (prefix >= 31) toIp(broadcast) else toIp(broadcast - 1)}",
        "Hôtes utilisables : ${maxOf(0, hostCount)}"
    ).joinToString("\n")
}
