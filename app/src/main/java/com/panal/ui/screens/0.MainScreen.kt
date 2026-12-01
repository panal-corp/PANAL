package com.panal.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panal.R
import com.panal.data.PanalDatabase
import com.panal.security.ControlUnit
import com.panal.ui.theme.PanalPalette

@Composable
fun MainScreen(
    db: PanalDatabase,
    onOpenDrawer: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val usuario = ControlUnit.usuarioActual
    val productos = remember { db.obtenerProductos() }
    val totalStock = productos.sumOf { it.stock }
    val bajosStock = productos.count { it.stock < it.stockMinimo }
    val ventasSemana = remember { db.obtenerVentasPorDia() }
    val ventasHoy = ventasSemana.lastOrNull()?.total ?: 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PanalPalette.Bg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onOpenDrawer) {
                Icon(painterResource(R.drawable.ic_menu), "Menú", tint = PanalPalette.TextPrimary)
            }
            IconButton(onClick = { onNavigate("inventario_bajo") }) {
                Icon(painterResource(R.drawable.ic_notificaciones), "Alertas", tint = PanalPalette.Gold)
            }
        }

        Text(
            text = "Hola, ${usuario?.nombreCompleto?.substringBefore(" ") ?: "Regina"} 👋",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = PanalPalette.TextPrimary
        )
        Text("Que tengas un excelente día", fontSize = 13.sp, color = PanalPalette.TextSecondary)
        Spacer(Modifier.height(16.dp))

        // KPI principal: Ventas del día
        Card(
            colors = CardDefaults.cardColors(containerColor = PanalPalette.Card),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().clickable { onNavigate("pos") }
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Ventas del día", fontSize = 13.sp, color = PanalPalette.TextSecondary)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("$${"%,.0f".format(ventasHoy)}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("↑ +12%", fontSize = 13.sp, color = PanalPalette.Green, fontWeight = FontWeight.Bold)
                    }
                }
                Icon(painterResource(R.drawable.ic_ventas_dia), null, tint = PanalPalette.Gold, modifier = Modifier.size(34.dp))
            }
        }

        Spacer(Modifier.height(12.dp))

        // KPIs secundarios: Productos en stock y Poco stock
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(
                colors = CardDefaults.cardColors(containerColor = PanalPalette.Card),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).clickable { onNavigate("inventario") }
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_inventario), null, tint = PanalPalette.Gold, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Productos en stock", fontSize = 11.sp, color = PanalPalette.TextSecondary)
                        Text("$totalStock", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = PanalPalette.Card),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).clickable { onNavigate("inventario_bajo") }
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_advertencia), null, tint = PanalPalette.Gold, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Poco stock", fontSize = 11.sp, color = PanalPalette.TextSecondary)
                        Text("$bajosStock", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Gráfica de barras semanal
        Card(
            colors = CardDefaults.cardColors(containerColor = PanalPalette.Card),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Ventas de la semana", fontWeight = FontWeight.SemiBold, color = PanalPalette.TextPrimary)
                    Text("Ver más >", color = PanalPalette.Gold, fontSize = 12.sp, modifier = Modifier.clickable { onNavigate("reportes") })
                }
                Spacer(Modifier.height(14.dp))
                val maxVal = (ventasSemana.maxOfOrNull { it.total } ?: 1f).coerceAtLeast(1f)
                Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                    val barW = size.width / (ventasSemana.size * 2f)
                    ventasSemana.forEachIndexed { i, v ->
                        val h = (v.total / maxVal) * size.height
                        drawRoundRect(
                            color = PanalPalette.Gold,
                            topLeft = Offset(i * barW * 2f + barW * 0.5f, size.height - h),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    ventasSemana.forEach { Text(it.diaLabel, fontSize = 11.sp, color = PanalPalette.TextSecondary) }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Cuadrícula 2x2 de accesos
        val accesos = listOf(
            Triple("Punto de Venta", R.drawable.ic_carrito, "pos"),
            Triple("Inventario", R.drawable.ic_inventario, "inventario"),
            Triple("Reportes", R.drawable.ic_reportes, "reportes"),
            Triple("Usuarios", R.drawable.ic_usuarios, "usuarios"),
            Triple("Carga QR7L", R.drawable.ic_cobrar, "qr_upload"),
            Triple("Descarga QR7L", R.drawable.ic_camara, "qr_download")
        )
        accesos.chunked(2).forEach { fila ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                fila.forEach { (titulo, iconRes, dest) ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PanalPalette.Card),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 6.dp)
                            .clickable { onNavigate(dest) }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(painterResource(iconRes), titulo, tint = PanalPalette.Gold, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(titulo, fontSize = 13.sp, color = PanalPalette.TextPrimary, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}