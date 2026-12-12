package dev.example.rotation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.SharedFlow

class MainActivity : ComponentActivity() {
    private val model by viewModels<StreamModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { RotationLab(model) } }
    }
}

@Composable
private fun localHistory(ticks: SharedFlow<Reading>): List<Reading> {
    var rows by remember { mutableStateOf(emptyList<Reading>()) }
    LaunchedEffect(ticks) {
        ticks.collect { next -> rows = rows.append(next) }
    }
    return rows
}

@Composable
private fun RotationLab(model: StreamModel) {
    var fixed by rememberSaveable { mutableStateOf(false) }
    val local = localHistory(model.ticks)
    val retained by model.readings.collectAsStateWithLifecycle()
    val running by model.running.collectAsStateWithLifecycle()
    val rows = if (fixed) retained else local

    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Rotation lab", style = MaterialTheme.typography.headlineMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(!fixed, { fixed = false }, { Text("Broken") })
                FilterChip(fixed, { fixed = true }, { Text("Fixed") })
                Button(onClick = model::toggle) { Text(if (running) "Pause" else "Resume") }
            }
            Text(if (fixed) "ViewModel" else "remember", style = MaterialTheme.typography.titleLarge)
            Text("Synthetic samples · newest first · last 60")
            Column(Modifier.testTag("history"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (rows.isEmpty()) Text("No samples yet")
                for (row in rows.asReversed()) {
                    Text("#${row.id}    ${row.value} units", fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}
