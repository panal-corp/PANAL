package com.panal.ui.screens
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panal.R
import com.panal.data.PanalDatabase
import com.panal.security.ControlUnit
import com.panal.ui.theme.PanalPalette
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinish: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1100)
        onFinish()
    }
    Box(modifier = Modifier.fillMaxSize().background(PanalPalette.Bg)) {
        Image(
            painter = painterResource(R.drawable.fondo_hexagonos_esquinas),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_panal_simbolo),
                    contentDescription = "Logo Panal",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text("Panal", fontSize = 38.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
            }
            Spacer(Modifier.height(8.dp))
            Text("Tu negocio, en orden", fontSize = 14.sp, color = PanalPalette.TextSecondary)
        }
    }
}

@Composable
fun LoginScreen(
    db: PanalDatabase,
    onLoginSuccess: () -> Unit,
    onGoQuickSelect: () -> Unit,
    onGoRegister: () -> Unit
) {
    var username by remember { mutableStateOf("regina") }
    var password by remember { mutableStateOf("1234") }
    var verPass by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(PanalPalette.Bg)) {
        Image(
            painter = painterResource(R.drawable.fondo_hexagonos_esquinas),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_panal_simbolo),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text("Panal", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
            }
            Spacer(Modifier.height(20.dp))
            Text("Bienvenido/a", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
            Text("Inicia sesión para continuar", fontSize = 14.sp, color = PanalPalette.TextSecondary)
            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it; error = null },
                label = { Text("Usuario") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_usuario), null, tint = PanalPalette.Gold) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; error = null },
                label = { Text("Contraseña") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_candado), null, tint = PanalPalette.Gold) },
                trailingIcon = {
                    IconButton(onClick = { verPass = !verPass }) {
                        Icon(painterResource(R.drawable.ic_ojo_oculto), null, tint = PanalPalette.TextSecondary)
                    }
                },
                visualTransformation = if (verPass) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text(error!!, color = PanalPalette.Red, fontSize = 13.sp)
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    val user = db.autenticar(username, password)
                    if (user != null) {
                        ControlUnit.iniciarSesion(user)
                        onLoginSuccess()
                    } else {
                        error = "Usuario o contraseña incorrectos"
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PanalPalette.Gold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Iniciar sesión", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onGoRegister,
                border = BorderStroke(1.dp, PanalPalette.Gold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Crear cuenta", color = PanalPalette.TextPrimary)
            }

            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onGoQuickSelect) {
                Text("Acceso rápido por perfil (TESTPURPOUSES)>", color = PanalPalette.Gold, fontSize = 13.sp)
            }
        }
    }
}


@Composable
fun ProfileSelectorScreen(
    db: PanalDatabase,
    onSelectUser: () -> Unit,
    onBack: () -> Unit
) {
    val usuarios = remember { db.obtenerUsuarios() }

    Column(
        modifier = Modifier.fillMaxSize().background(PanalPalette.Bg).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_flecha_atras), "Volver", tint = PanalPalette.TextPrimary)
        }
        Spacer(Modifier.height(8.dp))
        Text("Selecciona un usuario", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PanalPalette.TextPrimary)
        Spacer(Modifier.height(20.dp))

        usuarios.forEach { u ->
            val esAdmin = u.rol.equals("Administrador", ignoreCase = true)
            Card(
                colors = CardDefaults.cardColors(containerColor = PanalPalette.Card),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable {
                        ControlUnit.iniciarSesion(u)
                        onSelectUser()
                    }
            ) {
                Row(
                    modifier = Modifier.padding(18.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(if (esAdmin) R.drawable.ic_corona else R.drawable.ic_casco_rol),
                            contentDescription = null,
                            tint = PanalPalette.Gold,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(u.rol, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = PanalPalette.TextPrimary)
                            Text(
                                "${u.nombreCompleto} • ${if (esAdmin) "Acceso completo" else "Modo de ventas"}",
                                fontSize = 13.sp,
                                color = PanalPalette.TextSecondary
                            )
                        }
                    }
                    Icon(painterResource(R.drawable.ic_chevron), null, tint = PanalPalette.Gold)
                }
            }
        }
    }
}