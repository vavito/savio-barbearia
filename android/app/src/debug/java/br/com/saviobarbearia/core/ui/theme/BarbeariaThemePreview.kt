package br.com.saviobarbearia.core.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "Escala padrão", widthDp = 360)
@Preview(name = "Fonte ampliada", widthDp = 360, fontScale = 1.5f)
@Composable
private fun BarbeariaThemePreview() {
    BarbeariaTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(BarbeariaSpacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(BarbeariaSpacing.section),
            ) {
                Text("Hoje", style = MaterialTheme.typography.headlineMedium)
                Surface(shape = MaterialTheme.shapes.medium) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(BarbeariaSpacing.section),
                        verticalArrangement = Arrangement.spacedBy(BarbeariaSpacing.compact),
                    ) {
                        Text("Próximo atendimento", style = MaterialTheme.typography.titleMedium)
                        Text("Pedro · Corte · 14:30", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Button(onClick = {}) { Text("Ouvir teste") }
            }
        }
    }
}
