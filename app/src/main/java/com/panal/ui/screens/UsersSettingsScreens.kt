package com.panal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.panal.security.ControlUnit
import com.panal.ui.theme.PanalPalette

@Composable
fun UsersScreen(db: PanalDatabase, onBack: () -> Unit, onAddUserClick: () -> Unit) {
    var recarga by remember { mutableIntStateOf(0) }
    val usuarios = remember(recarga) { db.obtenerUsuarios() }

    Column(modifier = Modifier.fillMaxSize().background(PanalPalette.Bg).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_flecha_atras), "Volver", tint = PanalPalette.TextPrimary)
            }
            Text("Usuarios", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
        }
        Spacer(Modifier.height(10.dp))

        if (ControlUnit.esAdministrador()) {
            Button(
                onClick = onAddUserClick,
                colors = ButtonDefaults.buttonColors(containerColor = PanalPalette.Gold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Agregar usuario", color = Color.Black, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(usuarios) { u ->
                val esAdmin = u.rol.equals("Administrador", ignoreCase = true)
                Card(colors = CardDefaults.cardColors(containerColor = PanalPalette.Card), shape = RoundedCornerShape(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painterResource(if (esAdmin) R.drawable.ic_corona else R.drawable.ic_casco_rol),
                                contentDescription = null,
                                tint = PanalPalette.Gold,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(u.nombreCompleto, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
                                Text("${u.rol} (@${u.username})", fontSize = 12.sp, color = PanalPalette.TextSecondary)
                            }
                        }
                        if (ControlUnit.esAdministrador() && u.id != ControlUnit.usuarioActual?.id) {
                            IconButton(onClick = { db.eliminarUsuario(u.id); recarga++ }) {
                                Icon(painterResource(R.drawable.ic_borrar), "Eliminar", tint = PanalPalette.Red)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit, onGoUsers: () -> Unit, onLogout: () -> Unit) {
    val u = ControlUnit.usuarioActual
    var notificaciones by remember { mutableStateOf(true) }
    var temaOscuro by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize().background(PanalPalette.Bg).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_flecha_atras), "Volver", tint = PanalPalette.TextPrimary)
            }
            Text("Configuración", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
        }
        Spacer(Modifier.height(14.dp))

        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(painterResource(R.drawable.ic_perfil), null, tint = PanalPalette.Gold, modifier = Modifier.size(64.dp))
            Text(u?.nombreCompleto ?: "Regina Puertas", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
            Text(u?.rol ?: "Administrador", fontSize = 13.sp, color = PanalPalette.TextSecondary)
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = { ControlUnit.cerrarSesion(); onLogout() }, shape = RoundedCornerShape(10.dp)) {
                Text("Cerrar sesión", color = PanalPalette.TextPrimary)
            }
        }
        Spacer(Modifier.height(18.dp))

        Card(colors = CardDefaults.cardColors(containerColor = PanalPalette.Card), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(onClick = onGoUsers, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.ic_usuarios), null, tint = PanalPalette.Gold)
                        Spacer(Modifier.width(12.dp))
                        Text("Usuarios", color = PanalPalette.TextPrimary, modifier = Modifier.weight(1f))
                        Icon(painterResource(R.drawable.ic_chevron), null, tint = PanalPalette.TextSecondary)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.ic_notificaciones), null, tint = PanalPalette.Gold)
                        Spacer(Modifier.width(12.dp))
                        Text("Notificaciones", color = PanalPalette.TextPrimary)
                    }
                    Switch(checked = notificaciones, onCheckedChange = { notificaciones = it })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.ic_luna), null, tint = PanalPalette.Gold)
                        Spacer(Modifier.width(12.dp))
                        Text("Tema oscuro", color = PanalPalette.TextPrimary)
                    }
                    Switch(checked = temaOscuro, onCheckedChange = { temaOscuro = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Icon(painterResource(R.drawable.ic_informacion), null, tint = PanalPalette.Gold)
                    Spacer(Modifier.width(12.dp))
                    Text("Acerca de Panal v1.0", color = PanalPalette.TextPrimary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Icon(painterResource(R.drawable.ic_soporte), null, tint = PanalPalette.Gold)
                    Spacer(Modifier.width(12.dp))
                    Text("Ayuda y soporte", color = PanalPalette.TextPrimary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Icon(painterResource(R.drawable.ic_escudo), null, tint = PanalPalette.Gold)
                    Spacer(Modifier.width(12.dp))
                    Text("Términos y privacidad", color = PanalPalette.TextPrimary)
                }
            }
        }
    }
}