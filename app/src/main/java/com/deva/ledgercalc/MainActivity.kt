package com.deva.ledgercalc

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.deva.ledgercalc.ui.LedgerApp
import com.deva.ledgercalc.ui.TapeViewModel
import com.deva.ledgercalc.ui.theme.LedgerCalcTheme

class MainActivity : ComponentActivity() {
    private val viewModel: TapeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LedgerCalcTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LedgerApp(viewModel = viewModel)
                }
            }
        }
    }
}
