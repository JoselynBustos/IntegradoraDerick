package mx.edu.utez.focusflip.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import mx.edu.utez.focusflip.R
import mx.edu.utez.focusflip.ui.theme.AccentGreen
import mx.edu.utez.focusflip.ui.theme.PureOledBlack
import mx.edu.utez.focusflip.ui.theme.TextSecondary
import mx.edu.utez.focusflip.ui.viewmodels.FocusViewModel
import mx.edu.utez.focusflip.ui.viewmodels.SensorViewModel

@Composable
fun OledFocusScreen(
    focusViewModel: FocusViewModel,
    sensorViewModel: SensorViewModel,
    onNavigateToCreateSession: () -> Unit
) {
    val context = LocalContext.current
    val focusState by focusViewModel.uiState.collectAsStateWithLifecycle()
    val sensorData by sensorViewModel.sensorData.collectAsStateWithLifecycle()

    var hasStartedOnce by remember { mutableStateOf(sensorData.isFaceDownHardware) }

    DisposableEffect(Unit) {
        sensorViewModel.startListening(context)
        onDispose { }
    }

    LaunchedEffect(focusState.isTimerRunning) {
        while (focusState.isTimerRunning) {
            delay(1000L)
            focusViewModel.tickOneSecond()
        }
    }

    // Control automático por sensores reales
    LaunchedEffect(sensorData.isFaceDownHardware) {
        if (sensorData.isFaceDownHardware) {
            hasStartedOnce = true
            focusViewModel.startFocusTimer()
            sensorViewModel.playSound(context, R.raw.noche)
        } else {
            focusViewModel.pauseFocusTimer()
            if (hasStartedOnce) {
                sensorViewModel.playSound(context, R.raw.manana)
            }
        }
    }

    val statusTitle = when {
        focusState.isTimerRunning -> "Enfoque activo"
        hasStartedOnce && focusState.elapsedSeconds > 0 -> "Sesión pausada"
        else -> "En espera"
    }

    val statusSubtitle = when {
        focusState.isTimerRunning -> "Teléfono boca abajo"
        hasStartedOnce && focusState.elapsedSeconds > 0 ->
            "Vuelve a colocar tu teléfono boca abajo para continuar"
        else -> "Coloca tu teléfono boca abajo para iniciar"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureOledBlack)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = statusTitle,
                color = if (focusState.isTimerRunning) AccentGreen else TextSecondary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = focusState.formattedTimer,
                color = Color.White,
                fontSize = 56.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = focusState.selectedSubject,
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )

            Text(
                text = statusSubtitle,
                color = TextSecondary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        Button(
            onClick = {
                focusViewModel.finishFocusTimerAndPrepareCreate()
                onNavigateToCreateSession()
            },
            enabled = focusState.elapsedSeconds > 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Finalizar y guardar")
        }
    }
}
