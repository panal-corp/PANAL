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
import com.panal.ui.theme.PanalPalette

@Composable
fun InventoryScreen(
    db: PanalDatabase,
    soloPocoStockInicial: Boolean = false,
    onBack: () -> Unit,
    onAddProductClick: () -> Unit
) {
    var busqueda by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf(if (soloPocoStockInicial) "Poco stock" else "Todos") }
    val filtros = listOf("Todos", "Con stock", "Poco stock", "Abarrotes", "Bebidas", "Limpieza")

    val productos = remember(busqueda, filtro) {
        db.obtenerProductos(busqueda = busqueda, filtro = filtro)
    }

    Column(modifier = Modifier.fillMaxSize().background(PanalPalette.Bg).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_flecha_atras), "Volver", tint = PanalPalette.TextPrimary)
            }
            Text("Inventario", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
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
            items(filtros) { f ->
                FilterChip(
                    selected = filtro == f,
                    onClick = { filtro = f },
                    label = { Text(f) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PanalPalette.Gold,
                        selectedLabelColor = Color.Black
                    )
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(productos) { p ->
                val bajo = p.stock < p.stockMinimo
                Card(colors = CardDefaults.cardColors(containerColor = PanalPalette.Card), shape = RoundedCornerShape(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(p.nombre, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
                            Text(
                                "● Stock: ${p.stock}  •  ${p.categoria}",
                                fontSize = 13.sp,
                                color = if (bajo) PanalPalette.Red else PanalPalette.Green
                            )
                        }
                        Text("$${"%.2f".format(p.precio)}", fontWeight = FontWeight.Bold, color = PanalPalette.Gold)
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Button(
            onClick = onAddProductClick,
            colors = ButtonDefaults.buttonColors(containerColor = PanalPalette.Gold),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Icon(painterResource(R.drawable.ic_agregar), null, tint = Color.Black)
            Spacer(Modifier.width(8.dp))
            Text("Agregar producto", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AddProductScreen(db: PanalDatabase, onBack: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Abarrotes") }
    var precio by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    val categorias = listOf("Abarrotes", "Snacks", "Bebidas", "Limpieza")

    Column(modifier = Modifier.fillMaxSize().background(PanalPalette.Bg).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_flecha_atras), "Volver", tint = PanalPalette.TextPrimary)
            }
            Text("Agregar Producto", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
        }
        Spacer(Modifier.height(14.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = PanalPalette.Card),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(110.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(painterResource(R.drawable.ic_camara), null, tint = PanalPalette.Gold, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(6.dp))
                Text("Agregar imagen", color = PanalPalette.TextSecondary, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre del producto (Ej. Sabritas 45 g)") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        Text("Categoría", fontSize = 13.sp, color = PanalPalette.TextSecondary)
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
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = precio,
                onValueChange = { precio = it },
                label = { Text("Precio ($)") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = stock,
                onValueChange = { stock = it },
                label = { Text("Stock") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.weight(1f))
        Button(
            onClick = {
                val pVal = precio.toDoubleOrNull() ?: 0.0
                val sVal = stock.toIntOrNull() ?: 0
                if (nombre.isNotBlank() && db.agregarProducto(nombre, categoria, pVal, sVal)) {
                    onBack()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = PanalPalette.Gold),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Guardar producto", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}