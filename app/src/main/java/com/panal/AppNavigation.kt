package com.panal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.panal.data.PanalDatabase
import com.panal.domain.AccessRoles
import com.panal.domain.SessionState
import com.panal.security.ControlUnit
import com.panal.ui.screens.*
import com.panal.ui.theme.PanalPalette
import com.panal.ui.viewmodel.QrWorkViewModel
import kotlinx.coroutines.launch

@Composable
fun AppNavigation(
    db: PanalDatabase,
    qrWorkViewModel: QrWorkViewModel? = null
) {
    var ruta by remember { mutableStateOf("splash") }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val rutasConBottomBar = setOf("inicio", "inventario", "reportes", "configuracion")

    when (ruta) {
        "splash" -> SplashScreen(onFinish = { ruta = "login" })
        "login" -> LoginScreen(
            db = db,
            onLoginSuccess = { ruta = "inicio" },
            onGoQuickSelect = { ruta = "selector" },
            onGoRegister = { ruta = "crear_cuenta" }
        )
        "selector" -> ProfileSelectorScreen(
            db = db,
            onSelectUser = { ruta = "inicio" },
            onBack = { ruta = "login" }
        )
        "crear_cuenta" -> RegisterScreen(db = db, titulo = "Crear cuenta", onBack = { ruta = "login" })
        else -> {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(drawerContainerColor = PanalPalette.Card) {
                        Column(Modifier.padding(20.dp)) {
                            Text(
                                ControlUnit.usuarioActual?.nombreCompleto ?: "Regina Puertas",
                                fontWeight = FontWeight.Bold,
                                color = PanalPalette.TextPrimary
                            )
                            Text(ControlUnit.usuarioActual?.rol ?: "Administrador", color = PanalPalette.TextSecondary)
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(PanalPalette.CardAlt))
                        val menu = buildList {
                            add(Triple("Inicio", R.drawable.ic_inicio, "inicio"))
                            add(Triple("Punto de Venta", R.drawable.ic_carrito, "pos"))
                            add(Triple("Inventario", R.drawable.ic_inventario, "inventario"))
                            add(Triple("Reportes", R.drawable.ic_reportes, "reportes"))
                            if (qrWorkViewModel != null) {
                                add(Triple("Carga QR7L", R.drawable.ic_cobrar, "qr_upload"))
                                add(Triple("Descarga QR7L", R.drawable.ic_camara, "qr_download"))
                            }
                            add(Triple("Configuración", R.drawable.ic_perfil, "configuracion"))
                        }
                        menu.forEach { (label, iconRes, dest) ->
                            NavigationDrawerItem(
                                label = { Text(label) },
                                selected = ruta == dest,
                                icon = { Icon(painterResource(iconRes), null) },
                                onClick = {
                                    ruta = dest
                                    scope.launch { drawerState.close() }
                                }
                            )
                        }
                        NavigationDrawerItem(
                            label = { Text("Cerrar sesión", color = PanalPalette.Red) },
                            selected = false,
                            icon = { Icon(painterResource(R.drawable.ic_salir), null, tint = PanalPalette.Red) },
                            onClick = {
                                ControlUnit.cerrarSesion()
                                ruta = "login"
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                }
            ) {
                Scaffold(
                    containerColor = PanalPalette.Bg,
                    bottomBar = {
                        if (ruta in rutasConBottomBar) {
                            NavigationBar(containerColor = PanalPalette.Card) {
                                NavigationBarItem(
                                    selected = ruta == "inicio",
                                    onClick = { ruta = "inicio" },
                                    icon = { Icon(painterResource(R.drawable.ic_inicio), null) },
                                    label = { Text("Inicio") }
                                )
                                NavigationBarItem(
                                    selected = ruta == "inventario",
                                    onClick = { ruta = "inventario" },
                                    icon = { Icon(painterResource(R.drawable.ic_inventario), null) },
                                    label = { Text("Inventario") }
                                )
                                NavigationBarItem(
                                    selected = ruta == "reportes",
                                    onClick = { ruta = "reportes" },
                                    icon = { Icon(painterResource(R.drawable.ic_reportes), null) },
                                    label = { Text("Reportes") }
                                )
                                NavigationBarItem(
                                    selected = ruta == "configuracion",
                                    onClick = { ruta = "configuracion" },
                                    icon = { Icon(painterResource(R.drawable.ic_perfil), null) },
                                    label = { Text("Perfil") }
                                )
                            }
                        }
                    }
                ) { padding ->
                    Box(Modifier.padding(padding)) {
                        when (ruta) {
                            "inicio" -> MainScreen(
                                db = db,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onNavigate = { ruta = it }
                            )
                            "pos" -> PosScreen(db = db, onBack = { ruta = "inicio" })
                            "inventario" -> InventoryScreen(
                                db = db,
                                onBack = { ruta = "inicio" },
                                onAddProductClick = { ruta = "agregar_producto" }
                            )
                            "inventario_bajo" -> InventoryScreen(
                                db = db,
                                soloPocoStockInicial = true,
                                onBack = { ruta = "inicio" },
                                onAddProductClick = { ruta = "agregar_producto" }
                            )
                            "agregar_producto" -> AddProductScreen(db = db, onBack = { ruta = "inventario" })
                            "reportes" -> ReportsScreen(db = db, onBack = { ruta = "inicio" })
                            "usuarios" -> UsersScreen(
                                db = db,
                                onBack = { ruta = "inicio" },
                                onAddUserClick = { ruta = "agregar_usuario" }
                            )
                            "agregar_usuario" -> RegisterScreen(db = db, titulo = "Agregar Usuario", onBack = { ruta = "usuarios" })
                            "configuracion" -> SettingsScreen(
                                onBack = { ruta = "inicio" },
                                onGoUsers = { ruta = "usuarios" },
                                onLogout = { ruta = "login" }
                            )
                            "qr_upload" -> {
                                if (qrWorkViewModel != null) {
                                    val u = ControlUnit.usuarioActual
                                    val currentSession = SessionState(
                                        userId = u?.id ?: 1,
                                        username = u?.username ?: "regina",
                                        role = AccessRoles.normalize(u?.rol)
                                    )
                                    QrUploadScreen(
                                        session = currentSession,
                                        viewModel = qrWorkViewModel,
                                        onOpenDownloadTest = { ruta = "qr_download" },
                                        onBack = { ruta = "inicio" }
                                    )
                                }
                            }
                            "qr_download" -> {
                                if (qrWorkViewModel != null) {
                                    val u = ControlUnit.usuarioActual
                                    val currentSession = SessionState(
                                        userId = u?.id ?: 1,
                                        username = u?.username ?: "regina",
                                        role = AccessRoles.normalize(u?.rol)
                                    )
                                    QrDownloadScreen(
                                        session = currentSession,
                                        viewModel = qrWorkViewModel,
                                        onBack = { ruta = "inicio" }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}