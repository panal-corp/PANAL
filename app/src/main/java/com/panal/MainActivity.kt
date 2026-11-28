package com.panal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.panal.data.PanalDatabase
import com.panal.ui.theme.PanalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = PanalDatabase(applicationContext)
        setContent {
            PanalTheme {
                AppNavigation(db = db)
            }
        }
    }
}