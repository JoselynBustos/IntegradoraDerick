package mx.edu.utez.focusflip.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.edu.utez.focusflip.ui.theme.AccentGreen
import mx.edu.utez.focusflip.ui.theme.DangerRed
import mx.edu.utez.focusflip.ui.theme.TextSecondary
import mx.edu.utez.focusflip.ui.viewmodels.AuthViewModel
import mx.edu.utez.focusflip.ui.viewmodels.FocusViewModel

@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    focusViewModel: FocusViewModel,
    onLoggedOut: () -> Unit
) {
    val prefs by focusViewModel.userPrefs.collectAsStateWithLifecycle()
    val totalMinutes by focusViewModel.totalMinutesFlow.collectAsStateWithLifecycle()
    val sessions by focusViewModel.sessions.collectAsStateWithLifecycle()

    val hours = totalMinutes / 60
    val remMins = totalMinutes % 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Perfil",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = prefs.nombreCompleto.ifBlank { "Estudiante" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    ProfileRow("Correo", prefs.correo)
                    ProfileRow("Matrícula", prefs.matricula)
                    ProfileRow("Total enfoque", "$hours hrs $remMins min", highlight = true)
                    ProfileRow("Meta diaria", "${prefs.dailyGoalMinutes} min")
                    ProfileRow("Sesiones", "${sessions.size}")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = {
                authViewModel.logout()
                onLoggedOut()
            },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Cerrar sesión")
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = value,
            color = if (highlight) AccentGreen else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
