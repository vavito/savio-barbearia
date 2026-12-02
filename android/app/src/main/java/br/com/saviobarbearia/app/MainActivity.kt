package br.com.saviobarbearia.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import br.com.saviobarbearia.agenda.ui.AgendaPrototype
import br.com.saviobarbearia.announcements.ui.VoiceTestScreen
import br.com.saviobarbearia.core.ui.theme.BarbeariaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BarbeariaTheme {
                var diagnostics by rememberSaveable { mutableStateOf(false) }
                BackHandler(diagnostics) { diagnostics = false }
                if (diagnostics) VoiceTestScreen()
                else AgendaPrototype { diagnostics = true }
            }
        }
    }
}
