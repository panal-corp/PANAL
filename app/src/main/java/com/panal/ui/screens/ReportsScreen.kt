package com.panal.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panal.R
import com.panal.data.PanalDatabase
import com.panal.ui.theme.PanalPalette

@Composable
fun ReportsScreen(db: PanalDatabase, onBack: () -> Unit) {
    var tab by remember { mutableStateOf("Ventas") }
    val totalVentas = remember { db.obtenerTotalVentas() }
    val serie = remember { db.obtenerVentasPorDia() }
    val topProductos = remember { db.obtenerTopProductos() }

    val montoMostrado = when (tab) {
        "Ganancias" -> totalVentas * 0.32
        else -> totalVentas
    }

    Column(modifier = Modifier.fillMaxSize().background(PanalPalette.Bg).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_flecha_atras), "Volver", tint = PanalPalette.TextPrimary)
            }
            Text("Reportes", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Ventas", "Productos", "Ganancias").forEach { t ->
                FilterChip(
                    selected = tab == t,
                    onClick = { tab = t },
                    label = { Text(t) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PanalPalette.Gold,
                        selectedLabelColor = Color.Black
                    )
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        Card(colors = CardDefaults.cardColors(containerColor = PanalPalette.Card), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("$tab totales", color = PanalPalette.TextSecondary, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("$${"%,.0f".format(montoMostrado)}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
                    Text("↑ +15%", color = PanalPalette.Green, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(14.dp))

                val maxV = (serie.maxOfOrNull { it.total } ?: 1f).coerceAtLeast(1f)
                Canvas(modifier = Modifier.fillMaxWidth().height(105.dp)) {
                    val stepX = size.width / (serie.size - 1).coerceAtLeast(1)
                    val pts = serie.mapIndexed { i, v ->
                        Offset(i * stepX, size.height - (v.total / maxV) * size.height)
                    }
                    for (i in 0 until pts.size - 1) {
                        drawLine(PanalPalette.Gold, pts[i], pts[i + 1], strokeWidth = 5f)
                    }
                    pts.forEach { drawCircle(PanalPalette.Gold, radius = 8f, center = it) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    serie.forEach { Text(it.diaLabel, fontSize = 11.sp, color = PanalPalette.TextSecondary) }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Productos más vendidos", fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
        Spacer(Modifier.height(8.dp))

        val maxU = (topProductos.maxOfOrNull { it.unidades } ?: 1).coerceAtLeast(1)
        topProductos.forEachIndexed { idx, prod ->
            val ratio = (prod.unidades.toFloat() / maxU).coerceIn(0.05f, 1f)
            Card(
                colors = CardDefaults.cardColors(containerColor = PanalPalette.Card),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${idx + 1}. ${prod.nombre}", color = PanalPalette.TextPrimary, fontWeight = FontWeight.Medium)
                        Text("${prod.unidades} u.", color = PanalPalette.Gold, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth().height(6.dp).background(PanalPalette.CardAlt, RoundedCornerShape(4.dp))) {
                        Box(Modifier.fillMaxWidth(ratio).fillMaxHeight().background(PanalPalette.Gold, RoundedCornerShape(4.dp)))
                    }
                }
            }
        }
    }
}