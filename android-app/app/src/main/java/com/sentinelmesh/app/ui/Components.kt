package com.sentinelmesh.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sentinelmesh.app.data.IncidentSummary
import com.sentinelmesh.app.ui.theme.CardColor
import com.sentinelmesh.app.ui.theme.Ok
import com.sentinelmesh.app.ui.theme.Outline
import com.sentinelmesh.app.ui.theme.SevHigh
import com.sentinelmesh.app.ui.theme.SevLow
import com.sentinelmesh.app.ui.theme.SevMedium
import com.sentinelmesh.app.ui.theme.Teal
import com.sentinelmesh.app.ui.theme.TextMuted

fun severityColor(severity: String): Color = when (severity) {
    "HIGH" -> SevHigh
    "MEDIUM" -> SevMedium
    else -> SevLow
}

fun statusColor(status: String): Color = when (status) {
    "OPEN" -> SevMedium
    "INVESTIGATING" -> Teal
    "RESOLVED", "ONLINE" -> Ok
    "STALE" -> SevMedium
    "OFFLINE", "DISABLED" -> SevHigh
    else -> TextMuted
}

@Composable
fun Badge(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.6f)),
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun SeverityBadge(severity: String) = Badge(severity, severityColor(severity))

@Composable
fun StatusBadge(status: String) = Badge(prettyStatus(status).uppercase(), statusColor(status))

@Composable
fun SimulatedBadge() = Badge("SIMULATED", TextMuted)

@Composable
fun SectionCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardColor),
        border = BorderStroke(1.dp, Outline),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) { content() }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
fun LoadingView() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Teal)
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Something went wrong", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text(message, color = TextMuted, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text("Try again") }
    }
}

@Composable
fun EmptyView(text: String) {
    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(text, color = TextMuted, textAlign = TextAlign.Center)
    }
}

@Composable
fun IncidentCard(incident: IncidentSummary, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = CardColor),
        border = BorderStroke(1.dp, Outline),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SeverityBadge(incident.severity)
                Spacer(Modifier.width(6.dp))
                StatusBadge(incident.status)
                if (incident.isSimulated) {
                    Spacer(Modifier.width(6.dp))
                    SimulatedBadge()
                }
                Spacer(Modifier.weight(1f))
                Text(incident.ruleId, color = TextMuted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                incident.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(incident.summary, color = TextMuted, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp))
            Text(
                "${incident.deviceName} · ${incident.evidenceCount} evidence · ${timeAgo(incident.createdAt)}",
                color = TextMuted,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
fun LabelValue(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, color = TextMuted, fontSize = 13.sp, modifier = Modifier.width(120.dp))
        Text(value, fontSize = 13.sp, modifier = Modifier.weight(1f))
    }
}
