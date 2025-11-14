package com.zapata.zapata_actividad05

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.zapata.zapata_actividad05.ui.navigation.AppNavHost
import com.zapata.zapata_actividad05.ui.theme.ZapataActividad05Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ZapataActividad05Theme {
                AppNavHost()
            }
        }
    }
}
