package mx.edu.utez.focusflip.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.edu.utez.focusflip.ui.theme.AccentGreen
import mx.edu.utez.focusflip.ui.theme.TextSecondary
import mx.edu.utez.focusflip.ui.viewmodels.FocusViewModel
import mx.edu.utez.focusflip.ui.viewmodels.SensorViewModel

@Composable
fun CreateSessionScreen(
    focusViewModel: FocusViewModel,
    sensorViewModel: SensorViewModel,
    onCancel: () -> Unit,
    onSavedSuccess: () -> Unit
) {
    val focusState by focusViewModel.uiState.collectAsStateWithLifecycle()
    val sensorData by sensorViewModel.sensorData.collectAsStateWithLifecycle()

    val asignatura = focusState.selectedSubject
    val duracionMedida = focusState.lastMeasuredMinutes
    var notas by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Guardar sesión",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Asignatura", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text(asignatura, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Tiempo registrado", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text(
                    text = "$duracionMedida minutos",
                    color = AccentGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        OutlinedTextField(
            value = notas,
            onValueChange = { notas = it },
            label = { Text("Notas de la sesión") },
            placeholder = { Text("¿Qué estudiaste?") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Cancelar")
            }

            Button(
                onClick = {
                    focusViewModel.createSession(
                        asignatura = asignatura,
                        duracionMinutos = duracionMedida,
                        notas = notas.ifBlank { "Sesión de estudio completada." },
                        currentLux = sensorData.lux,
                        onComplete = onSavedSuccess
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Guardar")
            }
        }
    }
}
