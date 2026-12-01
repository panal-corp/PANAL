package com.panal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.panal.data.PanalDatabase
import com.panal.domain.AccessRoles
import com.panal.model.Usuario
import com.panal.security.ControlUnit
import com.panal.ui.screens.AddProductScreen
import com.panal.ui.screens.ComingSoonScreen
import com.panal.ui.screens.InventoryScreen
import com.panal.ui.screens.LoginScreen
import com.panal.ui.screens.MainScreen
import com.panal.ui.screens.PosScreen
import com.panal.ui.screens.QrDownloadScreen
import com.panal.ui.screens.QrUploadScreen
import com.panal.ui.screens.RegisterScreen
import com.panal.ui.screens.ReportsScreen
import com.panal.ui.screens.SettingsScreen
import com.panal.ui.screens.UsersScreen
import com.panal.ui.viewmodel.AuthViewModel
import com.panal.ui.viewmodel.QrWorkViewModel

/* ============================================================
   0.AppNavigation.kt — NAVEGACIÓN UNIFICADA (PANAL-main + QR7L)
   Vincula todas las páginas. Equivale a la pila NavigationPage
   de MAUI: cada pantalla se registra una vez con su ruta y los
   botones solo llaman a navigate(ruta).

   Fusión:
   - Base QR7L (NavHost + AuthViewModel + QrWorkViewModel):
     LOGIN / REGISTER / MAIN / WORK (Carga QR7L) / QR_DOWNLOAD.
   - Ventanas clásicas de PANAL-main preservadas con PanalDatabase:
     RECORDS -> Inventario, REPORTS -> Reportes, USERS -> Usuarios,
     PROFILE -> Configuración, POS -> Punto de Venta.
   - La sobrecarga histórica AppNavigation(db) (AppNavigation.kt)
     se conserva sin cambios para referencia.

   Reglas que ya replica de .NET:
   - Al entrar, Login se borra de la pila: Atrás no regresa.
   - Al salir, se regresa al Login con el usuario ya escrito.
   - Al registrarse, vuelve al Login con el aviso.
   - Sin sesión no se puede estar en el panel.
   ============================================================ */
object AppRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val MAIN = "main"
    const val GENERAL = "general"
    const val PROFILE = "profile"
    const val WORK = "work"
    const val QR_DOWNLOAD = "qr_download"
    const val RECORDS = "records"
    const val REPORTS = "reports"
    const val USERS = "users"
    const val POS = "pos"
    const val INVENTORY = "inventory"
    const val ADD_PRODUCT = "add_product"
    const val ADD_USER = "add_user"
}

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    qrWorkViewModel: QrWorkViewModel,
    posDb: PanalDatabase
) {
    val navController = rememberNavController()
    val session by authViewModel.session.collectAsState()

    /* Datos que el Login recibe al volver de otra pantalla. */
    var loginUsername by remember { mutableStateOf("") }
    var loginNotice by remember { mutableStateOf<String?>(null) }

    /* Puente ControlUnit (POS clásico) <-> SessionState (Room/QR7L):
       las pantallas POS/Inventario/Usuarios/Configuración leen
       ControlUnit.usuarioActual. Al iniciar sesión en Room se
       publica un Usuario equivalente para que esas ventanas
       reconozcan al usuario y a su rol. El id se limita a uno
       existente en panal_pos.db para no romper la FK de ventas;
       si no coincide, se usa 1 (usuario semilla). */
    LaunchedEffect(session) {
        val s = session
        if (s != null) {
            val existingIds = try {
                posDb.obtenerUsuarios().map { it.id }
            } catch (_: Exception) {
                listOf(1)
            }
            val posId = if (s.userId in existingIds) s.userId else 1
            ControlUnit.iniciarSesion(
                Usuario(
                    id = posId,
                    nombreCompleto = s.username,
                    username = s.username,
                    passwordHash = "",
                    rol = s.role
                )
            )
        } else {
            ControlUnit.cerrarSesion()
        }
    }

    NavHost(navController = navController, startDestination = AppRoutes.LOGIN) {

        composable(AppRoutes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                initialUsername = loginUsername,
                successMessage = loginNotice,
                onNavigateToRegister = {
                    loginNotice = null
                    navController.navigate(AppRoutes.REGISTER)
                },
                onLoginSuccess = {
                    loginNotice = null
                    /* Login sale de la pila: Atrás no vuelve aquí. */
                    navController.navigate(AppRoutes.MAIN) {
                        popUpTo(AppRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onRegisterSuccess = { username ->
                    loginUsername = username
                    loginNotice = "Cuenta creada. Escribe tu contraseña para iniciar sesión."
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.MAIN) {
            val currentSession = session
            if (currentSession == null) {
                /* Sin sesión no hay panel: de vuelta al acceso. */
                LaunchedEffect(Unit) {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.MAIN) { inclusive = true }
                    }
                }
            } else {
                MainScreen(
                    session = currentSession,
                    onOpenGeneral = { navController.navigate(AppRoutes.GENERAL) },
                    onOpenProfile = { navController.navigate(AppRoutes.PROFILE) },
                    onOpenWork = { navController.navigate(AppRoutes.WORK) },
                    onOpenRecords = { navController.navigate(AppRoutes.RECORDS) },
                    onOpenReports = { navController.navigate(AppRoutes.REPORTS) },
                    onOpenUsers = { navController.navigate(AppRoutes.USERS) },
                    onOpenPos = { navController.navigate(AppRoutes.POS) },
                    onLogout = {
                        /* Como en .NET: el Login conserva el usuario
                           escrito, pero no la contraseña. */
                        loginUsername = currentSession.username
                        loginNotice = null
                        authViewModel.logout()
                        navController.navigate(AppRoutes.LOGIN) {
                            popUpTo(AppRoutes.MAIN) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(AppRoutes.WORK) {
            val currentSession = session
            if (currentSession == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.WORK) { inclusive = true }
                    }
                }
            } else if (AccessRoles.canGenerateQr(currentSession.role)) {
                QrUploadScreen(
                    session = currentSession,
                    viewModel = qrWorkViewModel,
                    onOpenDownloadTest = if (AccessRoles.canDownloadQr(currentSession.role)) {
                        { navController.navigate(AppRoutes.QR_DOWNLOAD) }
                    } else null,
                    onBack = { navController.popBackStack() }
                )
            } else {
                QrDownloadScreen(
                    session = currentSession,
                    viewModel = qrWorkViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(AppRoutes.QR_DOWNLOAD) {
            val currentSession = session
            if (currentSession == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.QR_DOWNLOAD) { inclusive = true }
                    }
                }
            } else {
                QrDownloadScreen(
                    session = currentSession,
                    viewModel = qrWorkViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(AppRoutes.GENERAL) {
            ComingSoonScreen(
                title = "Comprobantes y efectos",
                description = "Aquí va GeneralPage de .NET: comprobantes con su " +
                    "efecto en almacén y cuentas. Solo administración.",
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.PROFILE) {
            val currentSession = session
            if (currentSession == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.PROFILE) { inclusive = true }
                    }
                }
            } else {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onGoUsers = { navController.navigate(AppRoutes.USERS) },
                    onLogout = {
                        loginUsername = currentSession.username
                        loginNotice = null
                        authViewModel.logout()
                        navController.navigate(AppRoutes.LOGIN) {
                            popUpTo(AppRoutes.MAIN) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(AppRoutes.RECORDS) {
            val currentSession = session
            if (currentSession == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.RECORDS) { inclusive = true }
                    }
                }
            } else {
                InventoryScreen(
                    db = posDb,
                    onBack = { navController.popBackStack() },
                    onAddProductClick = { navController.navigate(AppRoutes.ADD_PRODUCT) }
                )
            }
        }

        composable(AppRoutes.INVENTORY) {
            val currentSession = session
            if (currentSession == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.INVENTORY) { inclusive = true }
                    }
                }
            } else {
                InventoryScreen(
                    db = posDb,
                    onBack = { navController.popBackStack() },
                    onAddProductClick = { navController.navigate(AppRoutes.ADD_PRODUCT) }
                )
            }
        }

        composable(AppRoutes.ADD_PRODUCT) {
            val currentSession = session
            if (currentSession == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.ADD_PRODUCT) { inclusive = true }
                    }
                }
            } else {
                AddProductScreen(
                    db = posDb,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(AppRoutes.REPORTS) {
            val currentSession = session
            if (currentSession == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.REPORTS) { inclusive = true }
                    }
                }
            } else {
                ReportsScreen(
                    db = posDb,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(AppRoutes.USERS) {
            val currentSession = session
            if (currentSession == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.USERS) { inclusive = true }
                    }
                }
            } else {
                UsersScreen(
                    db = posDb,
                    onBack = { navController.popBackStack() },
                    onAddUserClick = { navController.navigate(AppRoutes.ADD_USER) }
                )
            }
        }

        composable(AppRoutes.ADD_USER) {
            val currentSession = session
            if (currentSession == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.ADD_USER) { inclusive = true }
                    }
                }
            } else {
                RegisterScreen(
                    db = posDb,
                    titulo = "Agregar Usuario",
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(AppRoutes.POS) {
            val currentSession = session
            if (currentSession == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.POS) { inclusive = true }
                    }
                }
            } else {
                PosScreen(
                    db = posDb,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
