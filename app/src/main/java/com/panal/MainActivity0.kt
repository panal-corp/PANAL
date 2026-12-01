package com.panal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.panal.data.PanalDatabase
import com.panal.data.local.AppDatabase
import com.panal.data.repository.AuthRepository
import com.panal.data.repository.OperationRepository
import com.panal.ui.theme.PANALTheme
import com.panal.ui.viewmodel.AuthViewModel
import com.panal.ui.viewmodel.QrWorkViewModel

/**
 * Actividad secundaria conservada de PANAL-main (no declarada en el
 * AndroidManifest; la actividad de lanzamiento es [MainActivity]).
 *
 * Antes usaba `InMemoryUserDao` (cuarentena). Tras la fusión QR7L usa
 * Room (`panal.db`) igual que [MainActivity], para no depender de la
 * cuarentena preservada en `quarantine_backup/`.
 */
class MainActivity0 : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val authRepository = AuthRepository(database.userDao())
        val operationRepository = OperationRepository(database)
        val posDb = PanalDatabase(applicationContext)

        val authViewModel = ViewModelProvider(
            this,
            AuthViewModel.Factory(authRepository)
        )[AuthViewModel::class.java]

        val qrWorkViewModel = ViewModelProvider(
            this,
            QrWorkViewModel.Factory(operationRepository)
        )[QrWorkViewModel::class.java]

        setContent {
            PANALTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(
                        authViewModel = authViewModel,
                        qrWorkViewModel = qrWorkViewModel,
                        posDb = posDb
                    )
                }
            }
        }
    }
}
