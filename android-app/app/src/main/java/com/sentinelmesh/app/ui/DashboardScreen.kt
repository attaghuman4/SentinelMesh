package com.sentinelmesh.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sentinelmesh.app.data.Dashboard
import com.sentinelmesh.app.data.Repository
import com.sentinelmesh.app.ui.theme.CardColor
import com.sentinelmesh.app.ui.theme.Ok
import com.sentinelmesh.app.ui.theme.Outline
import com.sentinelmesh.app.ui.theme.SevHigh
import com.sentinelmesh.app.ui.theme.SevLow
import com.sentinelmesh.app.ui.theme.SevMedium
import com.sentinelmesh.app.ui.theme.Teal
import com.sentinelmesh.app.ui.theme.TextMuted

@Composable
fun DashboardScreen(repository: Repository, onOpenIncident: (String) -> Unit) {
    val vm: DashboardViewModel = viewModel(factory = factoryOf { DashboardViewModel(repository) })
    val state by vm.state.collectAsState()
    val refreshing by vm.refreshing.collectAsState()
    PollWhileVisible { vm.refresh() }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Dashboard", refreshing = refreshing, onRefresh = vm::refresh)
        when (val s = state) {
            is UiState.Loading -> LoadingView()
            is UiState.Error -> ErrorView(s.message, vm::refresh)
            is UiState.Success -> DashboardContent(s.data, onOpenIncident)
        }
    }
}

@Composable
private fun DashboardContent(d: Dashboard, onOpenIncident: (String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("Open incidents", d.openIncidents.toString(), Teal, Modifier.weight(1f))
                StatTile(
                    "Devices online",
                    "${d.devicesOnline}/${d.devicesTotal}",
                    if (d.devicesTotal > 0 && d.devicesOnline == d.devicesTotal) Ok else SevMedium,
                    Modifier.weight(1f),
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("HIGH", (d.openBySeverity["HIGH"] ?: 0).toString(), SevHigh, Modifier.weight(1f))
                StatTile("MEDIUM", (d.openBySeverity["MEDIUM"] ?: 0).toString(), SevMedium, Modifier.weight(1f))
                StatTile("LOW", (d.openBySeverity["LOW"] ?: 0).toString(), SevLow, Modifier.weight(1f))
            }
        }
        item {
            SectionCard {
                SectionTitle("Overview")
                LabelValue("Stale devices", d.devicesStale.toString())
                LabelValue("Offline devices", d.devicesOffline.toString())
                LabelValue("Investigating", (d.incidentsByStatus["INVESTIGATING"] ?: 0).toString())
                LabelValue("Resolved", (d.incidentsByStatus["RESOLVED"] ?: 0).toString())
                LabelValue("Events (24 h)", d.eventsLast24h.toString())
                Spacer(Modifier.height(4.dp))
                Text("Severity counts include open and investigating incidents.", color = TextMuted, fontSize = 12.sp)
            }
        }
        item { SectionTitle("Recent incidents") }
        if (d.recentIncidents.isEmpty()) {
            item { EmptyView("No incidents yet. Start the agent and open Notepad to see the demo rule fire.") }
        } else {
            items(d.recentIncidents, key = { it.id }) { incident ->
                IncidentCard(incident) { onOpenIncident(incident.id) }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CardColor),
        border = BorderStroke(1.dp, Outline),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(value, color = accent, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(label, color = TextMuted, fontSize = 12.sp)
        }
    }
}
