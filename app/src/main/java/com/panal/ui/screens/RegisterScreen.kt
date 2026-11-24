package com.panal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panal.R
import com.panal.data.PanalDatabase
import com.panal.ui.theme.PanalPalette

@Composable
fun RegisterScreen(db: PanalDatabase, titulo: String = "Agregar Usuario", onBack: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("Empleado") }
    var listo by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    if (listo) {
        Column(
            modifier = Modifier.fillMaxSize().background(PanalPalette.Bg).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(84.dp).border(3.dp, PanalPalette.Gold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", fontSize = 42.sp, color = PanalPalette.Gold, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            Text("¡Listo!", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
            Text("El usuario se ha registrado correctamente.", color = PanalPalette.TextSecondary)
            Spacer(Modifier.height(28.dp))
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = PanalPalette.Gold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Aceptar", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(PanalPalette.Bg).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_flecha_atras), "Volver", tint = PanalPalette.TextPrimary)
            }
            Text(titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
        }
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre completo") },
            leadingIcon = { Icon(painterResource(R.drawable.ic_usuario), null, tint = PanalPalette.Gold) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it; error = null },
            label = { Text("Usuario") },
            leadingIcon = { Icon(painterResource(R.drawable.ic_perfil), null, tint = PanalPalette.Gold) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            leadingIcon = { Icon(painterResource(R.drawable.ic_candado), null, tint = PanalPalette.Gold) },
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        Text("Rol:", color = PanalPalette.TextSecondary, fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Empleado", "Administrador").forEach { r ->
                FilterChip(
                    selected = rol == r,
                    onClick = { rol = r },
                    label = { Text(r) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PanalPalette.Gold,
                        selectedLabelColor = Color.Black
                    )
                )
            }
        }
        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(error!!, color = PanalPalette.Red, fontSize = 13.sp)
        }

        Spacer(Modifier.weight(1f))
        Button(
            onClick = {
                if (nombre.isNotBlank() && username.isNotBlank() && password.isNotBlank()) {
                    if (db.registrarUsuario(nombre, username, password, rol)) listo = true
                    else error = "Ese nombre de usuario ya existe"
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = PanalPalette.Gold),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Guardar", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}