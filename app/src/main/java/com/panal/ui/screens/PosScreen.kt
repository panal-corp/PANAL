package com.panal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panal.R
import com.panal.data.PanalDatabase
import com.panal.model.ItemCarrito
import com.panal.model.Producto
import com.panal.security.ControlUnit
import com.panal.ui.theme.PanalPalette

@Composable
fun PosScreen(db: PanalDatabase, onBack: () -> Unit) {
    var busqueda by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Todos") }
    var recarga by remember { mutableIntStateOf(0) }
    val carrito = remember { mutableStateListOf<ItemCarrito>() }
    var aviso by remember { mutableStateOf<String?>(null) }

    val productos = remember(busqueda, categoria, recarga) {
        db.obtenerProductos(busqueda = busqueda, filtro = categoria)
    }
    val categorias = listOf("Todos", "Snacks", "Bebidas", "Abarrotes", "Limpieza")
    val total = carrito.sumOf { it.subtotal }

    fun sumarProducto(p: Producto) {
        if (p.stock <= 0) return
        val idx = carrito.indexOfFirst { it.producto.id == p.id }
        if (idx >= 0) {
            if (carrito[idx].cantidad < p.stock) {
                carrito[idx] = carrito[idx].copy(cantidad = carrito[idx].cantidad + 1)
            }
        } else {
            carrito.add(ItemCarrito(p, 1))
        }
        aviso = null
    }

    fun restarProducto(p: Producto) {
        val idx = carrito.indexOfFirst { it.producto.id == p.id }
        if (idx >= 0) {
            val actual = carrito[idx]
            if (actual.cantidad > 1) carrito[idx] = actual.copy(cantidad = actual.cantidad - 1)
            else carrito.removeAt(idx)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(PanalPalette.Bg).padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_flecha_atras), "Volver", tint = PanalPalette.TextPrimary)
            }
            Text("Punto de Venta", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
            Icon(painterResource(R.drawable.ic_carrito), null, tint = PanalPalette.Gold)
        }

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            placeholder = { Text("Buscar producto...") },
            leadingIcon = { Icon(painterResource(R.drawable.ic_buscar), null, tint = PanalPalette.TextSecondary) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categorias) { cat ->
                FilterChip(
                    selected = categoria == cat,
                    onClick = { categoria = cat },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PanalPalette.Gold,
                        selectedLabelColor = Color.Black
                    )
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(productos) { prod ->
                Card(colors = CardDefaults.cardColors(containerColor = PanalPalette.Card), shape = RoundedCornerShape(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(prod.nombre, fontWeight = FontWeight.SemiBold, color = PanalPalette.TextPrimary)
                            Text(
                                "$${"%.2f".format(prod.precio)}  •  Stock: ${prod.stock}",
                                fontSize = 13.sp,
                                color = if (prod.stock < prod.stockMinimo) PanalPalette.Red else PanalPalette.Gold
                            )
                        }
                        FilledIconButton(
                            onClick = { sumarProducto(prod) },
                            enabled = prod.stock > 0,
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = PanalPalette.Gold)
                        ) {
                            Icon(painterResource(R.drawable.ic_agregar), "Agregar", tint = Color.Black)
                        }
                    }
                }
            }
        }

        // Panel inferior: Carrito y Cobrar
        Card(
            colors = CardDefaults.cardColors(containerColor = PanalPalette.CardAlt),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Carrito (${carrito.sumOf { it.cantidad }})", fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
                    if (carrito.isNotEmpty()) {
                        TextButton(onClick = { carrito.clear() }, contentPadding = PaddingValues(0.dp)) {
                            Text("Limpiar", color = PanalPalette.Gold, fontSize = 12.sp)
                        }
                    }
                }

                carrito.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.producto.nombre, color = PanalPalette.TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text("$${"%.2f".format(item.subtotal)}", color = PanalPalette.Gold, fontSize = 13.sp)
                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick = { restarProducto(item.producto) }, modifier = Modifier.size(26.dp)) {
                            Icon(painterResource(R.drawable.ic_quitar), "Quitar", tint = PanalPalette.TextPrimary)
                        }
                        Text("${item.cantidad}", color = PanalPalette.TextPrimary, modifier = Modifier.padding(horizontal = 4.dp))
                        IconButton(onClick = { sumarProducto(item.producto) }, modifier = Modifier.size(26.dp)) {
                            Icon(painterResource(R.drawable.ic_agregar), "Más", tint = PanalPalette.Gold)
                        }
                    }
                }

                Box(Modifier.fillMaxWidth().padding(vertical = 8.dp).height(1.dp).background(PanalPalette.Card))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total:", fontSize = 12.sp, color = PanalPalette.TextSecondary)
                        Text("$${"%.2f".format(total)}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
                    }
                    Button(
                        onClick = {
                            val uid = ControlUnit.usuarioActual?.id ?: 1
                            if (db.registrarVenta(uid, carrito.toList())) {
                                carrito.clear()
                                recarga++
                                aviso = "Venta cobrada e inventario descontado"
                            }
                        },
                        enabled = carrito.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = PanalPalette.Gold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(painterResource(R.drawable.ic_cobrar), null, tint = Color.Black)
                        Spacer(Modifier.width(8.dp))
                        Text("Cobrar", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
                if (aviso != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(aviso!!, color = PanalPalette.Green, fontSize = 12.sp)
                }
            }
        }
    }
}