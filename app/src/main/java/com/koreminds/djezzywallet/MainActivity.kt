package com.koreminds.djezzywallet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.koreminds.djezzywallet.ui.navigation.DjezzyNavHost
import com.koreminds.djezzywallet.ui.theme.DjezzyWalletTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            DjezzyWalletTheme {
                DjezzyNavHost()
            }
        }
    }
}