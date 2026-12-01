package com.panal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.panal.data.PanalDatabase
import com.panal.data.local.AppDatabase
import com.panal.data.repository.OperationRepository
import com.panal.ui.theme.PanalTheme
import com.panal.ui.viewmodel.QrWorkViewModel

/**
 * Actividad principal con el formato visual de PANAL-main
 * ([AppNavigation] en `AppNavigation.kt`) e integración del motor
 * QR7L ([AppDatabase] + [QrWorkViewModel]).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getInstance(applicationContext)
        val operationRepository = OperationRepository(database)
        val posDb = PanalDatabase(applicationContext)

        val qrWorkViewModel = ViewModelProvider(
            this,
            QrWorkViewModel.Factory(operationRepository)
        )[QrWorkViewModel::class.java]

        setContent {
            PanalTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(
                        db = posDb,
                        qrWorkViewModel = qrWorkViewModel
                    )
                }
            }
        }
    }
}
